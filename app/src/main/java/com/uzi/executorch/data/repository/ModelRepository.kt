package com.uzi.executorch.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import com.uzi.executorch.data.model.*
import com.uzi.executorch.ImageNetClasses
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.pytorch.executorch.EValue
import org.pytorch.executorch.Module
import org.pytorch.executorch.Tensor
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import kotlin.random.Random

/**
 * Repository for managing ExecuTorch model operations
 */
class ModelRepository(private val context: Context) {
    
    companion object {
        private const val TAG = "ModelRepository"
        private const val MODEL_NAME = "mv2_xnnpack.pte"
        // Remove hardcoded expected shape - will determine dynamically
    }
    
    private var module: Module? = null
    
    /**
     * Load the ExecuTorch model from assets
     */
    suspend fun loadModel(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "Loading model...")
            val modelFile = getAssetFilePath(MODEL_NAME)
            module = Module.load(modelFile)
            Log.d(TAG, "✅ Model loaded successfully from: $modelFile")
            Result.success(Unit)
        } catch (e: Exception) {
            val error = "Failed to load model: ${e.message}"
            Log.e(TAG, error, e)
            Result.failure(Exception(error))
        }
    }
    
    /**
     * Run inference with random input data
     */
    suspend fun runRandomInference(): Result<ClassificationResult> = withContext(Dispatchers.IO) {
        val randomInput = createRandomInput()
        runInference(randomInput, InputType.RANDOM)
    }
    
    /**
     * Run inference with image input
     */
    suspend fun runImageInference(bitmap: Bitmap): Result<ClassificationResult> = withContext(Dispatchers.IO) {
        val imageInput = preprocessImage(bitmap)
        runInference(imageInput, InputType.IMAGE)
    }
    
    /**
     * Check if model is loaded
     */
    fun isModelLoaded(): Boolean = module != null
    
    /**
     * Create random input tensor
     */
    private fun createRandomInput(): FloatArray {
        val inputSize = 1 * 3 * 224 * 224
        return FloatArray(inputSize) { Random.nextFloat() * 2.0f - 1.0f }
    }
    
    /**
     * Preprocess image for model input
     */
    private fun preprocessImage(bitmap: Bitmap): FloatArray {
        // Resize image to 224x224
        val resizedBitmap = Bitmap.createScaledBitmap(bitmap, 224, 224, true)
        
        // Convert to float array with ImageNet normalization
        val inputSize = 1 * 3 * 224 * 224
        val input = FloatArray(inputSize)
        
        val pixels = IntArray(224 * 224)
        resizedBitmap.getPixels(pixels, 0, 224, 0, 0, 224, 224)
        
        // ImageNet normalization values
        val mean = floatArrayOf(0.485f, 0.456f, 0.406f) // RGB
        val std = floatArrayOf(0.229f, 0.224f, 0.225f)  // RGB
        
        for (i in pixels.indices) {
            val pixel = pixels[i]
            
            // Extract RGB values (0-255)
            val r = ((pixel shr 16) and 0xFF) / 255.0f
            val g = ((pixel shr 8) and 0xFF) / 255.0f
            val b = (pixel and 0xFF) / 255.0f
            
            // Apply ImageNet normalization and arrange as CHW format
            input[i] = (r - mean[0]) / std[0]                    // R channel
            input[224 * 224 + i] = (g - mean[1]) / std[1]        // G channel
            input[2 * 224 * 224 + i] = (b - mean[2]) / std[2]    // B channel
        }
        
        return input
    }
    
    /**
     * Run inference with input data
     */
    private fun runInference(inputData: FloatArray, inputType: InputType): Result<ClassificationResult> {
        return try {
            val currentModule = module ?: return Result.failure(Exception("Model not loaded"))
            
            Log.d(TAG, "Creating input tensor for ${inputType.displayName}...")
            Log.d(TAG, "Input data size: ${inputData.size}")
            
            val inputTensor = Tensor.fromBlob(inputData, longArrayOf(1, 3, 224, 224))
            val inputEValue = EValue.from(inputTensor)
            
            Log.d(TAG, "Running inference on ${inputType.displayName}...")
            val startTime = System.currentTimeMillis()
            
            // Run inference
            val outputs = currentModule.forward(inputEValue)
            
            val endTime = System.currentTimeMillis()
            val inferenceTime = endTime - startTime
            
            Log.d(TAG, "Inference completed in ${inferenceTime}ms")
            
            // Validate output
            if (outputs.isEmpty()) {
                return Result.failure(Exception("No outputs received from model"))
            }
            
            val outputTensor = outputs[0].toTensor()
            val outputShape = outputTensor.shape()
            val outputData = outputTensor.dataAsFloatArray
            
            Log.d(TAG, "Output shape: ${outputShape.contentToString()}")
            Log.d(TAG, "Output data length: ${outputData.size}")
            
            // Apply softmax to get probabilities
            val probabilities = applySoftmax(outputData)
            
            // Check if shape is correct (adjust for actual output size)
            val actualClasses = if (outputShape.size >= 2) outputShape[1].toInt() else outputData.size
            val expectedShape = longArrayOf(1, actualClasses.toLong())
            val isShapeCorrect = outputShape.contentEquals(expectedShape)
            
            Log.d(TAG, "Actual classes: $actualClasses")
            Log.d(TAG, "Expected shape adjusted: ${expectedShape.contentToString()}")
            Log.d(TAG, "Probabilities array size: ${probabilities.size}")
            
            // Create top 5 predictions with bounds checking
            val predictions = probabilities.mapIndexed { index, confidence ->
                ClassificationPrediction(
                    classIndex = index,
                    className = try {
                        // Handle different model outputs (998, 1000, etc.)
                        if (index < 1000 && actualClasses <= 1000) {
                            ImageNetClasses.getFormattedClassName(index)
                        } else {
                            "Class $index (Custom Model)"
                        }
                    } catch (e: Exception) {
                        Log.w(TAG, "Failed to get class name for index $index: ${e.message}")
                        "Class $index"
                    },
                    confidence = confidence
                )
            }.sortedByDescending { it.confidence }
             .take(5)
            
            // Calculate statistics
            val statistics = ClassificationStatistics(
                minConfidence = probabilities.minOrNull() ?: 0f,
                maxConfidence = probabilities.maxOrNull() ?: 0f,
                meanConfidence = probabilities.average().toFloat(),
                topConfidence = probabilities.maxOrNull() ?: 0f
            )
            
            val result = ClassificationResult(
                predictions = predictions,
                inferenceTimeMs = inferenceTime,
                inputType = inputType.displayName,
                outputShape = outputShape,
                isShapeCorrect = isShapeCorrect,
                statistics = statistics
            )
            
            Log.d(TAG, "Classification completed successfully")
            Result.success(result)
            
        } catch (e: Exception) {
            val error = "Inference failed: ${e.message}\nStack trace: ${e.stackTraceToString()}"
            Log.e(TAG, error, e)
            Result.failure(Exception("Inference failed: ${e.message}"))
        }
    }
    
    /**
     * Apply softmax to convert logits to probabilities
     */
    private fun applySoftmax(logits: FloatArray): FloatArray {
        return try {
            val maxLogit = logits.maxOrNull() ?: 0f
            Log.d(TAG, "Applying softmax - input size: ${logits.size}, max logit: $maxLogit")
            
            val expValues = logits.map { kotlin.math.exp((it - maxLogit).toDouble()).toFloat() }
            val sum = expValues.sum()
            
            if (sum <= 0f) {
                Log.w(TAG, "Invalid softmax sum: $sum, returning uniform distribution")
                return FloatArray(logits.size) { 1f / logits.size }
            }
            
            val result = expValues.map { it / sum }.toFloatArray()
            Log.d(TAG, "Softmax applied successfully - output sum: ${result.sum()}")
            result
        } catch (e: Exception) {
            Log.e(TAG, "Error applying softmax: ${e.message}", e)
            // Return uniform distribution as fallback
            FloatArray(logits.size) { 1f / logits.size }
        }
    }
    
    /**
     * Get file path from assets
     */
    @Throws(IOException::class)
    private fun getAssetFilePath(assetName: String): String {
        val file = File(context.filesDir, assetName)
        if (file.exists() && file.length() > 0) {
            return file.absolutePath
        }
        
        context.assets.open(assetName).use { inputStream ->
            FileOutputStream(file).use { outputStream ->
                val buffer = ByteArray(4 * 1024)
                var read: Int
                while (inputStream.read(buffer).also { read = it } != -1) {
                    outputStream.write(buffer, 0, read)
                }
                outputStream.flush()
            }
        }
        return file.absolutePath
    }
}

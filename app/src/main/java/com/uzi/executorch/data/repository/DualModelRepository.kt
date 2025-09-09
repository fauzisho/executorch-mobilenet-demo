package com.uzi.executorch.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import com.uzi.executorch.data.model.*
import com.uzi.executorch.ImageNetClasses
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.withContext
import org.pytorch.executorch.EValue
import org.pytorch.executorch.Module
import org.pytorch.executorch.Tensor
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import kotlin.random.Random

/**
 * Repository for managing dual ExecuTorch models (MobileNetV2 + ViT-B/16)
 */
class DualModelRepository(private val context: Context) {
    
    companion object {
        private const val TAG = "DualModelRepository"
        private const val MOBILENET_MODEL = "mv2_xnnpack.pte"
        private const val VIT_MODEL = "vit_b16.pte"
    }
    
    private var mobileNetModule: Module? = null
    private var vitModule: Module? = null
    
    /**
     * Load both models
     */
    suspend fun loadModels(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "Loading both models...")
            
            // Load models in parallel for better performance
            val mobileNetDeferred = async { loadSingleModel(MOBILENET_MODEL) }
            val vitDeferred = async { loadSingleModel(VIT_MODEL) }
            
            val mobileNetResult = mobileNetDeferred.await()
            val vitResult = vitDeferred.await()
            
            mobileNetModule = mobileNetResult.getOrThrow()
            vitModule = vitResult.getOrThrow()
            
            Log.d(TAG, "✅ Both models loaded successfully!")
            Result.success(Unit)
        } catch (e: Exception) {
            val error = "Failed to load models: ${e.message}"
            Log.e(TAG, error, e)
            Result.failure(Exception(error))
        }
    }
    
    /**
     * Load a single model from assets
     */
    private suspend fun loadSingleModel(modelName: String): Result<Module> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "Loading $modelName...")
            val modelFile = getAssetFilePath(modelName)
            val module = Module.load(modelFile)
            Log.d(TAG, "✅ $modelName loaded successfully")
            Result.success(module)
        } catch (e: Exception) {
            val error = "Failed to load $modelName: ${e.message}"
            Log.e(TAG, error, e)
            Result.failure(Exception(error))
        }
    }
    
    /**
     * Run inference on both models with random input
     */
    suspend fun runDualRandomInference(): Result<DualClassificationResult> = withContext(Dispatchers.IO) {
        val randomInput = createRandomInput()
        runDualInference(randomInput, InputType.RANDOM)
    }
    
    /**
     * Run inference on both models with image input
     */
    suspend fun runDualImageInference(bitmap: Bitmap): Result<DualClassificationResult> = withContext(Dispatchers.IO) {
        val imageInput = preprocessImage(bitmap)
        runDualInference(imageInput, InputType.IMAGE)
    }
    
    /**
     * Run inference on both models in parallel
     */
    private suspend fun runDualInference(inputData: FloatArray, inputType: InputType): Result<DualClassificationResult> = withContext(Dispatchers.IO) {
        try {
            val currentMobileNet = mobileNetModule ?: return@withContext Result.failure(Exception("MobileNet model not loaded"))
            val currentVit = vitModule ?: return@withContext Result.failure(Exception("ViT model not loaded"))
            
            Log.d(TAG, "Running dual inference for ${inputType.displayName}...")
            
            // Run both inferences in parallel for better performance
            val mobileNetDeferred = async { 
                runSingleInference(currentMobileNet, inputData, inputType, "MobileNetV2") 
            }
            val vitDeferred = async { 
                runSingleInference(currentVit, inputData, inputType, "ViT-B/16") 
            }
            
            val mobileNetResult = mobileNetDeferred.await().getOrThrow()
            val vitResult = vitDeferred.await().getOrThrow()
            
            val dualResult = DualClassificationResult(
                mobileNetResult = mobileNetResult,
                vitResult = vitResult,
                totalInferenceTimeMs = maxOf(mobileNetResult.inferenceTimeMs, vitResult.inferenceTimeMs),
                inputType = inputType.displayName
            )
            
            Log.d(TAG, "✅ Dual inference completed successfully!")
            Result.success(dualResult)
            
        } catch (e: Exception) {
            val error = "Dual inference failed: ${e.message}"
            Log.e(TAG, error, e)
            Result.failure(Exception(error))
        }
    }
    
    /**
     * Run inference on a single model
     */
    private fun runSingleInference(
        module: Module, 
        inputData: FloatArray, 
        inputType: InputType, 
        modelName: String
    ): Result<ClassificationResult> {
        return try {
            Log.d(TAG, "Running inference on $modelName...")
            
            val inputTensor = Tensor.fromBlob(inputData, longArrayOf(1, 3, 224, 224))
            val inputEValue = EValue.from(inputTensor)
            
            val startTime = System.currentTimeMillis()
            val outputs = module.forward(inputEValue)
            val endTime = System.currentTimeMillis()
            
            val inferenceTime = endTime - startTime
            Log.d(TAG, "$modelName inference completed in ${inferenceTime}ms")
            
            if (outputs.isEmpty()) {
                return Result.failure(Exception("No outputs received from $modelName"))
            }
            
            val outputTensor = outputs[0].toTensor()
            val outputShape = outputTensor.shape()
            val outputData = outputTensor.dataAsFloatArray
            
            Log.d(TAG, "$modelName output shape: ${outputShape.contentToString()}")
            
            // Apply softmax to get probabilities
            val probabilities = applySoftmax(outputData)
            
            // Check if shape is correct
            val actualClasses = if (outputShape.size >= 2) outputShape[1].toInt() else outputData.size
            val expectedShape = longArrayOf(1, actualClasses.toLong())
            val isShapeCorrect = outputShape.contentEquals(expectedShape)
            
            // Create top 5 predictions
            val predictions = probabilities.mapIndexed { index, confidence ->
                ClassificationPrediction(
                    classIndex = index,
                    className = try {
                        if (index < 1000 && actualClasses <= 1000) {
                            ImageNetClasses.getFormattedClassName(index)
                        } else {
                            "Class $index (Custom Model)"
                        }
                    } catch (e: Exception) {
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
                statistics = statistics,
                modelName = modelName
            )
            
            Result.success(result)
            
        } catch (e: Exception) {
            val error = "$modelName inference failed: ${e.message}"
            Log.e(TAG, error, e)
            Result.failure(Exception(error))
        }
    }
    
    /**
     * Check if both models are loaded
     */
    fun areModelsLoaded(): Boolean = mobileNetModule != null && vitModule != null
    
    /**
     * Check if MobileNet is loaded
     */
    fun isMobileNetLoaded(): Boolean = mobileNetModule != null
    
    /**
     * Check if ViT is loaded
     */
    fun isVitLoaded(): Boolean = vitModule != null
    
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
     * Apply softmax to convert logits to probabilities
     */
    private fun applySoftmax(logits: FloatArray): FloatArray {
        return try {
            val maxLogit = logits.maxOrNull() ?: 0f
            
            val expValues = logits.map { kotlin.math.exp((it - maxLogit).toDouble()).toFloat() }
            val sum = expValues.sum()
            
            if (sum <= 0f) {
                return FloatArray(logits.size) { 1f / logits.size }
            }
            
            expValues.map { it / sum }.toFloatArray()
        } catch (e: Exception) {
            Log.e(TAG, "Error applying softmax: ${e.message}", e)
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

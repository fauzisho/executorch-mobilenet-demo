package com.uzi.executorch

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.facebook.soloader.SoLoader
import com.uzi.executorch.ui.theme.ExecutorchTheme
import org.pytorch.executorch.EValue
import org.pytorch.executorch.Module
import org.pytorch.executorch.Tensor
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import kotlin.random.Random

class MainActivity : ComponentActivity() {
    companion object {
        private const val TAG = "MainActivity"
        private const val MODEL_NAME = "mv2_xnnpack.pte"
    }
    
    private var module: Module? = null
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize SoLoader for native libraries
        SoLoader.init(this, false)
        
        enableEdgeToEdge()
        setContent {
            ExecutorchTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    MobileNetTestScreen(
                        modifier = Modifier.padding(innerPadding),
                        onLoadModel = { loadModel() },
                        onTestInference = { testInference() }
                    )
                }
            }
        }
    }
    
    private fun loadModel(): String {
        return try {
            val modelFile = assetFilePath(MODEL_NAME)
            module = Module.load(modelFile)
            Log.d(TAG, "✅ Model loaded successfully from: $modelFile")
            "✅ Model loaded successfully!"
        } catch (e: Exception) {
            val error = "❌ Failed to load model: ${e.message}"
            Log.e(TAG, error, e)
            error
        }
    }
    
    private fun testInference(): String {
        return try {
            val currentModule = module ?: return "❌ Model not loaded yet. Please load model first."
            
            Log.d(TAG, "Creating test input tensor...")
            
            // Create random input data simulating a 224x224 RGB image
            // Shape: [1, 3, 224, 224] (batch_size, channels, height, width)
            val inputSize = 1 * 3 * 224 * 224
            val inputData = FloatArray(inputSize) { Random.nextFloat() * 2.0f - 1.0f } // Random values between -1 and 1
            
            val inputTensor = Tensor.fromBlob(inputData, longArrayOf(1, 3, 224, 224))
            val inputEValue = EValue.from(inputTensor)
            
            Log.d(TAG, "Running inference...")
            val startTime = System.currentTimeMillis()
            
            // Run inference
            val outputs = currentModule.forward(inputEValue)
            
            val endTime = System.currentTimeMillis()
            val inferenceTime = endTime - startTime
            
            Log.d(TAG, "Inference completed in ${inferenceTime}ms")
            
            // Validate output
            if (outputs.isEmpty()) {
                return "❌ No outputs received from model"
            }
            
            val outputTensor = outputs[0].toTensor()
            val outputShape = outputTensor.shape()
            val outputData = outputTensor.dataAsFloatArray
            
            Log.d(TAG, "Output shape: ${outputShape.contentToString()}")
            Log.d(TAG, "Output data length: ${outputData.size}")
            
            // For MobileNetV2, we expect output shape [1, 1000] for ImageNet classification
            val expectedShape = longArrayOf(1, 1000)
            val shapeMatches = outputShape.contentEquals(expectedShape)
            
            val result = StringBuilder()
            result.append("✅ Inference completed successfully!\n\n")
            result.append("⏱️ Inference time: ${inferenceTime}ms\n\n")
            result.append("📊 Output Details:\n")
            result.append("Shape: ${outputShape.contentToString()}\n")
            result.append("Expected: ${expectedShape.contentToString()}\n")
            result.append("Shape correct: ${if (shapeMatches) "✅ Yes" else "❌ No"}\n")
            result.append("Data points: ${outputData.size}\n\n")
            
            // Find top 5 predictions (highest values)
            val indexedValues = outputData.mapIndexed { index, value -> index to value }
                .sortedByDescending { it.second }
                .take(5)
            
            result.append("🏆 Top 5 predictions:\n")
            indexedValues.forEachIndexed { rank, (classIndex, confidence) ->
                result.append("${rank + 1}. Class $classIndex: ${"%.4f".format(confidence)}\n")
            }
            
            result.append("\n📈 Output statistics:\n")
            result.append("Min: ${"%.4f".format(outputData.minOrNull() ?: 0f)}\n")
            result.append("Max: ${"%.4f".format(outputData.maxOrNull() ?: 0f)}\n")
            result.append("Mean: ${"%.4f".format(outputData.average())}\n")
            
            Log.d(TAG, result.toString())
            result.toString()
            
        } catch (e: Exception) {
            val error = "❌ Inference failed: ${e.message}"
            Log.e(TAG, error, e)
            error
        }
    }
    
    @Throws(IOException::class)
    private fun assetFilePath(assetName: String): String {
        val file = File(filesDir, assetName)
        if (file.exists() && file.length() > 0) {
            return file.absolutePath
        }
        
        assets.open(assetName).use { inputStream ->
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

@Composable
fun MobileNetTestScreen(
    modifier: Modifier = Modifier,
    onLoadModel: () -> String,
    onTestInference: () -> String
) {
    var loadResult by remember { mutableStateOf("Model not loaded yet") }
    var inferenceResult by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "🤖 MobileNetV2 ExecuTorch Test",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )
        
        Text(
            text = "This app tests your MobileNetV2 model exported with ExecuTorch and XNNPACK backend.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        
        Button(
            onClick = {
                isLoading = true
                loadResult = onLoadModel()
                isLoading = false
            },
            enabled = !isLoading
        ) {
            Text("📥 Load Model")
        }
        
        Text(
            text = loadResult,
            style = MaterialTheme.typography.bodyMedium,
            color = if (loadResult.startsWith("✅")) Color(0xFF4CAF50) else Color(0xFFF44336)
        )
        
        Button(
            onClick = {
                isLoading = true
                inferenceResult = onTestInference()
                isLoading = false
            },
            enabled = !isLoading && loadResult.startsWith("✅")
        ) {
            Text("🧠 Test Inference")
        }
        
        if (isLoading) {
            Text(
                text = "⏳ Processing...",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        
        if (inferenceResult.isNotEmpty()) {
            Text(
                text = inferenceResult,
                style = MaterialTheme.typography.bodySmall,
                fontFamily = FontFamily.Monospace,
                color = if (inferenceResult.startsWith("✅")) Color(0xFF4CAF50) else Color(0xFFF44336)
            )
        }
    }
}
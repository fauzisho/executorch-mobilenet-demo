package com.uzi.executorch

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.facebook.soloader.SoLoader
import com.uzi.executorch.ui.theme.ExecutorchTheme
import com.zi.lemon.Lemon
import com.zi.lemon.core.BackendType
import com.zi.lemon.reporter.ReportGenerator
import com.zi.lemon.util.DataLoader
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

class LemonDemoActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize SoLoader for native libraries
        SoLoader.init(this, false)
        
        setContent {
            ExecutorchTheme {
                LemonDemoScreen()
            }
        }
    }
    
    @Composable
    fun LemonDemoScreen() {
        var isEvaluating by remember { mutableStateOf(false) }
        var evaluationResult by remember { mutableStateOf<String?>(null) }
        var comparisonResult by remember { mutableStateOf<String?>(null) }
        var completeResult by remember { mutableStateOf<String?>(null) }
        
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header
                Text(
                    text = "🍋 Lemon Evaluation Demo",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color(0xFFCDDC39),
                    fontWeight = FontWeight.Bold
                )
                
                Text(
                    text = "Performance Evaluation for ExecuTorch Models",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Quick evaluation button (default metrics)
                Button(
                    onClick = {
                        lifecycleScope.launch {
                            isEvaluating = true
                            evaluationResult = null
                            try {
                                val result = runQuickEvaluation()
                                evaluationResult = result
                            } catch (e: Exception) {
                                evaluationResult = "Error: ${e.message}\n\n${e.stackTraceToString()}"
                            } finally {
                                isEvaluating = false
                            }
                        }
                    },
                    enabled = !isEvaluating,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (isEvaluating) "⏳ Evaluating..." else "🔬 Quick Evaluation (Default Metrics)")
                }
                
                // Complete evaluation button (all metrics)
                Button(
                    onClick = {
                        lifecycleScope.launch {
                            isEvaluating = true
                            completeResult = null
                            try {
                                val result = runCompleteEvaluation()
                                completeResult = result
                            } catch (e: Exception) {
                                completeResult = "Error: ${e.message}\n\n${e.stackTraceToString()}"
                            } finally {
                                isEvaluating = false
                            }
                        }
                    },
                    enabled = !isEvaluating,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF4CAF50)
                    )
                ) {
                    Text(if (isEvaluating) "⏳ Evaluating..." else "🌟 Complete Evaluation (All Metrics)")
                }
                
                // Full comparison button (FP32 vs INT8)
                Button(
                    onClick = {
                        lifecycleScope.launch {
                            isEvaluating = true
                            comparisonResult = null
                            try {
                                val result = runFullComparison()
                                comparisonResult = result
                            } catch (e: Exception) {
                                comparisonResult = "Error: ${e.message}\n\n${e.stackTraceToString()}"
                            } finally {
                                isEvaluating = false
                            }
                        }
                    },
                    enabled = !isEvaluating,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFCDDC39)
                    )
                ) {
                    Text(if (isEvaluating) "⏳ Comparing..." else "⚡ Full Comparison (FP32 vs INT8)")
                }
                
                // Loading indicator
                if (isEvaluating) {
                    CircularProgressIndicator()
                    Text(
                        text = "This may take 30-60 seconds...",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
                
                // Quick evaluation result
                evaluationResult?.let { result ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFCDDC39).copy(alpha = 0.1f)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = "📊 Quick Evaluation Result",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFCDDC39)
                            )
                            
                            Text(
                                text = "(Latency + Throughput + Memory)",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFCDDC39).copy(alpha = 0.7f)
                            )
                            
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            Text(
                                text = result,
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = FontFamily.Monospace,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
                
                // Complete evaluation result
                completeResult?.let { result ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFF4CAF50).copy(alpha = 0.1f)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = "🌟 Complete Evaluation Result",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF4CAF50)
                            )
                            
                            Text(
                                text = "(All 5 Metrics: Latency + Throughput + Memory + Energy + Size)",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF4CAF50).copy(alpha = 0.7f)
                            )
                            
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            Text(
                                text = result,
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = FontFamily.Monospace,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
                
                // Comparison result
                comparisonResult?.let { result ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFFF9800).copy(alpha = 0.1f)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = "⚡ Model Comparison Report",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFF9800)
                            )
                            
                            Text(
                                text = "(FP32 vs INT8 Quantization)",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFFF9800).copy(alpha = 0.7f)
                            )
                            
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            Text(
                                text = result,
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = FontFamily.Monospace,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
                
                // Info card
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "ℹ️ About Lemon",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Text(
                            text = """
                                Lemon evaluates ExecuTorch models with:
                                
                                ⚡ Latency - Mean, median, P95, P99
                                💾 Memory - Native heap, PSS, RSS
                                🚀 Throughput - Samples per second
                                🔋 Energy - Battery consumption (NEW!)
                                📦 Model Size - File size tracking (NEW!)
                                
                                Results exported to:
                                ${filesDir}/lemon_reports/
                            """.trimIndent(),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
    
    /**
     * Helper function to get file path from assets
     * Copies the model from assets to internal storage if needed
     */
    @Throws(IOException::class)
    private fun getAssetFilePath(assetName: String): String {
        val file = File(filesDir, assetName)
        
        // Check if file already exists and is valid
        if (file.exists() && file.length() > 0) {
            return file.absolutePath
        }
        
        // Copy from assets to internal storage
        assets.open(assetName).use { inputStream ->
            FileOutputStream(file).use { outputStream ->
                val buffer = ByteArray(8 * 1024)
                var read: Int
                while (inputStream.read(buffer).also { read = it } != -1) {
                    outputStream.write(buffer, 0, read)
                }
                outputStream.flush()
            }
        }
        
        return file.absolutePath
    }
    
    /**
     * Quick evaluation with default metrics (Latency + Throughput + Memory)
     */
    private suspend fun runQuickEvaluation(): String {
        // Get model path from assets
        val modelPath = getAssetFilePath("mv2_xnnpack_fp32.pte")
        
        // Create evaluator with default metrics
        val evaluator = Lemon.createDefault(this)
        
        // Use DataLoader utility to generate inputs
        val dataLoader = DataLoader(this)
        val inputs = dataLoader.generateRandomInputs(
            count = 50,
            shape = longArrayOf(1, 3, 224, 224), // MobileNet shape
            normalization = DataLoader.NormalizationType.IMAGENET
        )
        
        // Evaluate FP32 model
        val result = evaluator.evaluate(
            modelPath = modelPath,
            inputs = inputs
        )
        
        // Export to JSON
        val reportsDir = File(filesDir, "lemon_reports")
        reportsDir.mkdirs()
        result.exportToJson("${reportsDir.absolutePath}/quick_eval.json")
        
        // Format result
        return buildString {
            appendLine("Model: mv2_xnnpack_fp32.pte")
            appendLine("Backend: ${result.backend}")
            appendLine("Iterations: 50 (Quick)")
            appendLine()
            
            result.latency?.let {
                appendLine("⚡ Latency:")
                appendLine("  Mean: ${"%.2f".format(it.mean)} ms")
                appendLine("  Median: ${"%.2f".format(it.median)} ms")
                appendLine("  P95: ${"%.2f".format(it.p95)} ms")
                appendLine("  P99: ${"%.2f".format(it.p99)} ms")
                appendLine("  StdDev: ${"%.2f".format(it.stdDev)} ms")
                appendLine()
            }
            
            result.throughput?.let {
                appendLine("🚀 Throughput:")
                appendLine("  ${"%.1f".format(it.samplesPerSecond)} samples/sec")
                appendLine("  Total Time: ${"%.0f".format(it.totalTimeMs)} ms")
                appendLine()
            }
            
            result.memory?.let {
                val mb = it.toMB()
                appendLine("💾 Memory:")
                appendLine("  Peak PSS: ${mb.peakPss} MB")
                appendLine("  Native Heap: ${mb.nativeHeap} MB")
                appendLine("  Java Heap: ${mb.javaHeap} MB")
                appendLine()
            }
            
            appendLine("📄 Exported to: lemon_reports/quick_eval.json")
        }
    }
    
    /**
     * Complete evaluation with ALL metrics including new ones
     */
    private suspend fun runCompleteEvaluation(): String {
        // Get model path from assets
        val modelPath = getAssetFilePath("mv2_xnnpack_fp32.pte")
        
        // Create evaluator with ALL metrics
        val evaluator = Lemon.createComplete(this)
        
        // Use DataLoader utility
        val dataLoader = DataLoader(this)
        val inputs = dataLoader.generateRandomInputs(
            count = 100,
            shape = longArrayOf(1, 3, 224, 224), // MobileNet shape
            normalization = DataLoader.NormalizationType.IMAGENET
        )
        
        // Evaluate model
        val result = evaluator.evaluate(
            modelPath = modelPath,
            inputs = inputs
        )
        
        // Export results in multiple formats
        val reportsDir = File(filesDir, "lemon_reports")
        reportsDir.mkdirs()
        
        val reporter = ReportGenerator()
        reporter.exportToJson(result, "${reportsDir.absolutePath}/complete_eval.json")
        reporter.exportToCsv(result, "${reportsDir.absolutePath}/complete_eval.csv")
        reporter.exportToHtml(result, "${reportsDir.absolutePath}/complete_eval.html")
        
        // Format result
        return buildString {
            appendLine("Model: mv2_xnnpack_fp32.pte")
            appendLine("Backend: ${result.backend}")
            appendLine("Iterations: 100")
            appendLine()
            
            result.latency?.let {
                appendLine("⚡ Latency:")
                appendLine("  Mean: ${"%.2f".format(it.mean)} ms")
                appendLine("  Median: ${"%.2f".format(it.median)} ms")
                appendLine("  P95: ${"%.2f".format(it.p95)} ms")
                appendLine("  P99: ${"%.2f".format(it.p99)} ms")
                appendLine()
            }
            
            result.throughput?.let {
                appendLine("🚀 Throughput:")
                appendLine("  ${"%.1f".format(it.samplesPerSecond)} samples/sec")
                appendLine()
            }
            
            result.memory?.let {
                val mb = it.toMB()
                appendLine("💾 Memory:")
                appendLine("  Peak PSS: ${mb.peakPss} MB")
                appendLine("  Native Heap: ${mb.nativeHeap} MB")
                appendLine()
            }
            
            result.energy?.let {
                appendLine("🔋 Energy (NEW!):")
                appendLine("  Consumed: ${"%.2f".format(it.energyConsumedMah)} mAh")
                appendLine("  Avg Power: ${"%.2f".format(it.averagePowerMw)} mW")
                appendLine("  Battery: ${it.initialBatteryLevel}% → ${it.finalBatteryLevel}%")
                appendLine()
            }
            
            result.modelSize?.let {
                appendLine("📦 Model Size (NEW!):")
                appendLine("  ${it / 1024 / 1024} MB")
                appendLine()
            }
            
            appendLine("📄 Exported to:")
            appendLine("  - complete_eval.json")
            appendLine("  - complete_eval.csv")
            appendLine("  - complete_eval.html")
        }
    }
    
    /**
     * Full comparison between FP32 and INT8 models
     */
    private suspend fun runFullComparison(): String {
        // Get model paths from assets
        val fp32Path = getAssetFilePath("mv2_xnnpack_fp32.pte")
        val int8Path = getAssetFilePath("mv2_xnnpack_int8_pt2e.pte")
        
        // Create evaluator with key metrics
        val evaluator = Lemon.create(this)
            .latency()
            .memory()
            .throughput()
            .modelSize()
            .iterations(100)
            .warmup(10)
            .backend(BackendType.XNNPACK)
            .build()
        
        // Use DataLoader
        val dataLoader = DataLoader(this)
        val inputs = dataLoader.generateRandomInputs(
            count = 100,
            normalization = DataLoader.NormalizationType.IMAGENET
        )
        
        // Evaluate FP32 model
        val fp32Result = evaluator.evaluate(
            modelPath = fp32Path,
            inputs = inputs
        )
        
        // Evaluate INT8 quantized model
        val int8Result = evaluator.evaluate(
            modelPath = int8Path,
            inputs = inputs
        )
        
        // Compare results
        val comparison = evaluator.compare(fp32Result, int8Result)
        
        // Export comparison
        val reportsDir = File(filesDir, "lemon_reports")
        reportsDir.mkdirs()
        
        comparison.exportToMarkdown("${reportsDir.absolutePath}/comparison.md")
        
        val reporter = ReportGenerator()
        val latexTable = reporter.generateLatexTable(comparison)
        File("${reportsDir.absolutePath}/comparison_table.tex").writeText(latexTable)
        
        // Format comparison
        return buildString {
            appendLine("🍋 Model Comparison")
            appendLine("=" .repeat(45))
            appendLine()
            appendLine("Baseline:  mv2_xnnpack_fp32.pte")
            appendLine("Optimized: mv2_xnnpack_int8_pt2e.pte")
            appendLine()
            
            comparison.latencySpeedup?.let {
                appendLine("⚡ Latency Speedup: ${"%.2f".format(it)}x faster")
            }
            
            comparison.throughputImprovement?.let {
                appendLine("🚀 Throughput: ${"%+.1f".format(it)}% improvement")
            }
            
            comparison.memorySavings?.let {
                appendLine("💾 Memory Savings: ${"%.1f".format(it)}% reduction")
            }
            
            comparison.modelSizeReduction?.let {
                appendLine("📦 Model Size: ${"%.1f".format(it)}% smaller")
            }
            
            appendLine()
            appendLine("-" .repeat(45))
            appendLine()
            
            appendLine("Detailed Metrics:")
            appendLine()
            appendLine("FP32 Model:")
            fp32Result.latency?.let {
                appendLine("  Latency: ${"%.2f".format(it.mean)} ms")
            }
            fp32Result.memory?.let {
                appendLine("  Memory: ${it.peakPss / 1024} MB")
            }
            fp32Result.modelSize?.let {
                appendLine("  Size: ${it / 1024 / 1024} MB")
            }
            
            appendLine()
            appendLine("INT8 Model:")
            int8Result.latency?.let {
                appendLine("  Latency: ${"%.2f".format(it.mean)} ms")
            }
            int8Result.memory?.let {
                appendLine("  Memory: ${it.peakPss / 1024} MB")
            }
            int8Result.modelSize?.let {
                appendLine("  Size: ${it / 1024 / 1024} MB")
            }
            
            appendLine()
            appendLine("📄 Exported to:")
            appendLine("  - comparison.md")
            appendLine("  - comparison_table.tex (for papers)")
        }
    }
}

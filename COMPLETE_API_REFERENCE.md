# 🍋 Lemon Complete API Reference

## Table of Contents

1. [Core Classes](#core-classes)
2. [Metrics](#metrics)
3. [Utilities](#utilities)
4. [Reporters](#reporters)
5. [Examples](#examples)

---

## Core Classes

### Lemon

Main entry point for the library.

```kotlin
object Lemon {
    const val VERSION = "0.1.0"
    
    // Factory methods
    fun create(context: Context): LemonBuilder
    fun createDefault(context: Context): ModelEvaluator
    fun createComplete(context: Context): ModelEvaluator
}
```

**Methods:**
- `create()` - Returns fluent builder
- `createDefault()` - Latency + Throughput + Memory
- `createComplete()` - All 5 metrics enabled

**Example:**
```kotlin
val evaluator = Lemon.create(context)
    .latency()
    .memory()
    .energy()
    .build()
```

---

### LemonBuilder

Fluent API builder.

```kotlin
class LemonBuilder(context: Context) {
    fun latency(): LemonBuilder
    fun memory(): LemonBuilder
    fun throughput(): LemonBuilder
    fun energy(): LemonBuilder
    fun modelSize(): LemonBuilder
    
    fun iterations(n: Int): LemonBuilder
    fun warmup(n: Int): LemonBuilder
    fun backend(type: BackendType): LemonBuilder
    fun profiling(enabled: Boolean): LemonBuilder
    
    fun build(): ModelEvaluator
}
```

---

### ModelEvaluator

Orchestrates model evaluation.

```kotlin
class ModelEvaluator(context: Context, config: PerformanceConfig) {
    suspend fun evaluate(
        modelPath: String,
        inputs: List<Array<EValue>>
    ): EvaluationResult
    
    fun compare(
        baseline: EvaluationResult,
        optimized: EvaluationResult
    ): ComparisonReport
}
```

---

### PerformanceConfig

Configuration for evaluation.

```kotlin
data class PerformanceConfig(
    val metrics: List<MetricType>,
    val iterations: Int = 100,
    val warmupIterations: Int = 10,
    val backend: BackendType = BackendType.CPU,
    val enableProfiling: Boolean = false
) {
    class Builder {
        fun addMetric(metric: MetricType): Builder
        fun addMetrics(vararg metrics: MetricType): Builder
        fun iterations(n: Int): Builder
        fun warmup(n: Int): Builder
        fun backend(type: BackendType): Builder
        fun profiling(enabled: Boolean): Builder
        fun build(): PerformanceConfig
    }
    
    companion object {
        fun builder(): Builder
    }
}
```

---

### EvaluationResult

Result of single evaluation.

```kotlin
@Serializable
data class EvaluationResult(
    val modelPath: String,
    val backend: String,
    val latency: LatencyResult? = null,
    val throughput: ThroughputResult? = null,
    val memory: MemoryResult? = null,
    val energy: EnergyResult? = null,
    val modelSize: Long? = null,
    val timestamp: Long = System.currentTimeMillis()
) {
    fun exportToJson(outputPath: String)
    fun printReport()
    fun getSummary(): String
}
```

---

### ComparisonReport

Comparison between two evaluations.

```kotlin
data class ComparisonReport(
    val baseline: EvaluationResult,
    val optimized: EvaluationResult
) {
    val latencySpeedup: Double?
    val memorySavings: Double?
    val modelSizeReduction: Double?
    val throughputImprovement: Double?
    
    fun printSummary()
    fun exportToMarkdown(outputPath: String)
}
```

---

### MetricType

Enum of available metrics.

```kotlin
enum class MetricType {
    LATENCY,
    THROUGHPUT,
    MEMORY,
    ENERGY,
    MODEL_SIZE
}
```

---

### BackendType

Enum of supported backends.

```kotlin
enum class BackendType {
    CPU,
    XNNPACK,
    QUALCOMM_HTP,
    MEDIATEK_NPU,
    VULKAN
}
```

---

## Metrics

### LatencyMetric

```kotlin
class LatencyMetric(
    private val iterations: Int = 100,
    private val warmupIterations: Int = 10
) {
    suspend fun measure(
        module: EvaluableModule,
        inputs: List<Array<EValue>>
    ): LatencyResult
}

@Serializable
data class LatencyResult(
    val mean: Double,
    val median: Double,
    val p50: Double,
    val p95: Double,
    val p99: Double,
    val min: Double,
    val max: Double,
    val stdDev: Double,
    val unit: String = "ms"
) : Metric
```

---

### ThroughputMetric

```kotlin
class ThroughputMetric(
    private val iterations: Int = 100
) {
    suspend fun measure(
        module: EvaluableModule,
        inputs: List<Array<EValue>>
    ): ThroughputResult
}

@Serializable
data class ThroughputResult(
    val samplesPerSecond: Double,
    val totalSamples: Int,
    val totalTimeMs: Double,
    val unit: String = "samples/sec"
) : Metric
```

---

### MemoryMetric

```kotlin
class MemoryMetric(context: Context) {
    suspend fun measure(
        module: EvaluableModule,
        inputs: List<Array<EValue>>
    ): MemoryResult
}

@Serializable
data class MemoryResult(
    val peakPss: Long,
    val peakRss: Long,
    val nativeHeap: Long,
    val javaHeap: Long,
    val modelSize: Long,
    val unit: String = "MB"
) : Metric {
    fun toMB(): MemoryResult
}
```

---

### EnergyMetric

```kotlin
class EnergyMetric(context: Context) {
    suspend fun measure(
        module: EvaluableModule,
        inputs: List<Array<EValue>>
    ): EnergyResult
}

@Serializable
data class EnergyResult(
    val energyConsumedMah: Double,
    val durationMs: Long,
    val averagePowerMw: Double,
    val initialBatteryLevel: Int,
    val finalBatteryLevel: Int,
    val unit: String = "mAh"
) : Metric
```

---

### ModelSizeMetric

```kotlin
class ModelSizeMetric {
    suspend fun measure(
        module: EvaluableModule,
        inputs: List<Array<EValue>>
    ): ModelSizeResult
    
    suspend fun measureFromPath(filePath: String): ModelSizeResult
    
    companion object {
        fun calculateCompressionRatio(
            original: ModelSizeResult,
            compressed: ModelSizeResult
        ): Double
        
        fun calculateSizeReduction(
            original: ModelSizeResult,
            compressed: ModelSizeResult
        ): Double
    }
}

@Serializable
data class ModelSizeResult(
    val sizeBytes: Long,
    val sizeMB: Double,
    val sizeKB: Double,
    val filePath: String,
    val isValid: Boolean,
    val unit: String = "MB"
) : Metric {
    fun getReadableSize(): String
}
```

---

## Utilities

### DataLoader

```kotlin
class DataLoader(context: Context) {
    // Generate random inputs
    fun generateRandomInputs(
        count: Int,
        shape: LongArray = longArrayOf(1, 3, 224, 224),
        normalization: NormalizationType = NormalizationType.STANDARD
    ): List<Array<EValue>>
    
    // Generate fixed inputs
    fun generateFixedInputs(
        count: Int,
        shape: LongArray = longArrayOf(1, 3, 224, 224),
        value: Float = 0.5f
    ): List<Array<EValue>>
    
    // Convert bitmap to tensor
    fun bitmapToTensor(
        bitmap: Bitmap,
        targetSize: Int = 224
    ): Array<EValue>
    
    // Repeat single input
    fun repeatInput(
        singleInput: Array<EValue>,
        batchSize: Int
    ): List<Array<EValue>>
    
    // Progressive difficulty
    fun generateProgressiveInputs(
        count: Int,
        shape: LongArray = longArrayOf(1, 3, 224, 224)
    ): List<Array<EValue>>
    
    enum class NormalizationType {
        STANDARD,    // [-1, 1]
        ZERO_ONE,    // [0, 1]
        IMAGENET     // ImageNet normalization
    }
    
    object CommonShapes {
        val MOBILENET = longArrayOf(1, 3, 224, 224)
        val RESNET = longArrayOf(1, 3, 224, 224)
        val EFFICIENTNET = longArrayOf(1, 3, 224, 224)
        val SQUEEZENET = longArrayOf(1, 3, 227, 227)
    }
}
```

---

### TensorUtils

```kotlin
object TensorUtils {
    // Statistics
    fun calculateStatistics(data: FloatArray): TensorStatistics
    fun calculateStatistics(tensor: Tensor): TensorStatistics
    
    // Validation
    fun validateShape(tensor: Tensor, expectedShape: LongArray): Boolean
    fun hasInvalidValues(tensor: Tensor): Boolean
    fun hasInvalidValues(data: FloatArray): Boolean
    
    // String conversion
    fun shapeToString(tensor: Tensor): String
    fun shapeToString(shape: LongArray): String
    
    // Calculations
    fun calculateTotalElements(shape: LongArray): Long
    fun calculateMSE(tensor1: Tensor, tensor2: Tensor): Double
    
    // Normalization
    fun normalizeToZeroOne(data: FloatArray): FloatArray
    fun normalizeToMinusOneOne(data: FloatArray): FloatArray
    fun softmax(logits: FloatArray): FloatArray
    
    // Analysis
    fun topK(data: FloatArray, k: Int): List<Pair<Int, Float>>
    fun areEqual(tensor1: Tensor, tensor2: Tensor, tolerance: Float = 1e-5f): Boolean
    
    // Creation
    fun zeros(shape: LongArray): Tensor
    fun ones(shape: LongArray): Tensor
    fun full(shape: LongArray, value: Float): Tensor
    
    // Conversion
    fun toTensor(eValue: EValue): Tensor?
    
    data class TensorStatistics(
        val min: Double,
        val max: Double,
        val mean: Double,
        val median: Double,
        val stdDev: Double,
        val variance: Double,
        val count: Int
    )
}
```

---

## Reporters

### ReportGenerator

```kotlin
class ReportGenerator {
    // JSON export
    fun exportToJson(result: EvaluationResult, outputPath: String)
    fun exportMultipleToJson(results: List<EvaluationResult>, outputPath: String)
    
    // CSV export
    fun exportToCsv(result: EvaluationResult, outputPath: String, includeHeader: Boolean = true)
    fun exportMultipleToCsv(results: List<EvaluationResult>, outputPath: String)
    
    // HTML export
    fun exportToHtml(result: EvaluationResult, outputPath: String)
    
    // Text export
    fun generateTextSummary(result: EvaluationResult): String
    
    // LaTeX export
    fun generateLatexTable(comparison: ComparisonReport): String
}
```

---

## Complete Usage Examples

### Example 1: Quick Evaluation

```kotlin
// Simple evaluation with default metrics
val evaluator = Lemon.createDefault(context)
val inputs = DataLoader(context).generateRandomInputs(100)
val result = evaluator.evaluate(modelPath, inputs)
result.printReport()
```

### Example 2: Complete Evaluation

```kotlin
// All metrics
val evaluator = Lemon.createComplete(context)
val dataLoader = DataLoader(context)
val inputs = dataLoader.generateRandomInputs(
    count = 100,
    normalization = DataLoader.NormalizationType.IMAGENET
)

val result = evaluator.evaluate(modelPath, inputs)

// Export in multiple formats
val reporter = ReportGenerator()
reporter.exportToJson(result, "${filesDir}/result.json")
reporter.exportToCsv(result, "${filesDir}/result.csv")
reporter.exportToHtml(result, "${filesDir}/report.html")
```

### Example 3: Model Comparison

```kotlin
// Create evaluator
val evaluator = Lemon.create(context)
    .latency()
    .memory()
    .modelSize()
    .energy()
    .iterations(200)
    .warmup(20)
    .backend(BackendType.XNNPACK)
    .build()

// Generate inputs
val dataLoader = DataLoader(context)
val inputs = dataLoader.generateRandomInputs(200)

// Evaluate both models
val fp32Result = evaluator.evaluate(fp32Path, inputs)
val int8Result = evaluator.evaluate(int8Path, inputs)

// Compare
val comparison = evaluator.compare(fp32Result, int8Result)
comparison.printSummary()
comparison.exportToMarkdown("${filesDir}/comparison.md")

// Generate LaTeX table for paper
val reporter = ReportGenerator()
val latexTable = reporter.generateLatexTable(comparison)
println(latexTable)
```

### Example 4: Tensor Analysis

```kotlin
// Generate inputs
val dataLoader = DataLoader(context)
val inputs = dataLoader.generateRandomInputs(1)

// Get tensor from input
val tensor = TensorUtils.toTensor(inputs[0][0])

// Analyze tensor
tensor?.let {
    val stats = TensorUtils.calculateStatistics(it)
    println(stats)
    
    val isValid = TensorUtils.validateShape(
        it,
        longArrayOf(1, 3, 224, 224)
    )
    println("Valid shape: $isValid")
    
    val hasNaN = TensorUtils.hasInvalidValues(it)
    println("Has NaN: $hasNaN")
}
```

### Example 5: Custom Inputs from Image

```kotlin
// Load bitmap
val bitmap = BitmapFactory.decodeResource(resources, R.drawable.test_image)

// Convert to tensor
val dataLoader = DataLoader(context)
val tensorInput = dataLoader.bitmapToTensor(bitmap, targetSize = 224)

// Evaluate with real image
val evaluator = Lemon.createDefault(context)
val result = evaluator.evaluate(modelPath, listOf(tensorInput))
result.printReport()
```

### Example 6: Batch Evaluation

```kotlin
val models = listOf(
    "mv2_portable_fp32.pte" to BackendType.CPU,
    "mv2_xnnpack_fp32.pte" to BackendType.XNNPACK,
    "mv2_xnnpack_int8.pte" to BackendType.XNNPACK,
    "mv2_vulkan_fp16.pte" to BackendType.VULKAN
)

val dataLoader = DataLoader(context)
val inputs = dataLoader.generateRandomInputs(100)

val results = models.map { (modelName, backend) ->
    val evaluator = Lemon.create(context)
        .latency()
        .memory()
        .modelSize()
        .backend(backend)
        .build()
    
    evaluator.evaluate(getAssetFilePath(modelName), inputs)
}

// Export all results
val reporter = ReportGenerator()
reporter.exportMultipleToCsv(results, "${filesDir}/batch_results.csv")
```

---

## Best Practices

### 1. Choose Right Metrics

```kotlin
// For latency-critical apps
Lemon.create(context).latency().memory().build()

// For battery-critical apps
Lemon.create(context).energy().latency().build()

// For research/papers
Lemon.createComplete(context)
```

### 2. Use Appropriate Iterations

```kotlin
// Quick test
.iterations(50).warmup(5)

// Production benchmark
.iterations(200).warmup(20)

// Research/publication
.iterations(500).warmup(50)
```

### 3. Generate Realistic Inputs

```kotlin
val dataLoader = DataLoader(context)

// ImageNet normalization for image models
val inputs = dataLoader.generateRandomInputs(
    count = 100,
    normalization = DataLoader.NormalizationType.IMAGENET
)
```

### 4. Export for Analysis

```kotlin
val reporter = ReportGenerator()

// For programmatic analysis
reporter.exportToJson(result, "${filesDir}/result.json")

// For spreadsheet analysis
reporter.exportMultipleToCsv(results, "${filesDir}/results.csv")

// For presentation/reports
reporter.exportToHtml(result, "${filesDir}/report.html")

// For academic papers
val latex = reporter.generateLatexTable(comparison)
```

---

## API Quick Reference

| Class | Purpose | Key Methods |
|-------|---------|-------------|
| **Lemon** | Entry point | `create()`, `createDefault()`, `createComplete()` |
| **ModelEvaluator** | Evaluation | `evaluate()`, `compare()` |
| **DataLoader** | Input generation | `generateRandomInputs()`, `bitmapToTensor()` |
| **TensorUtils** | Tensor ops | `calculateStatistics()`, `softmax()`, `topK()` |
| **ReportGenerator** | Export | `exportToJson()`, `exportToHtml()`, `generateLatexTable()` |

---

Made with 🍋 - Complete API for comprehensive evaluation

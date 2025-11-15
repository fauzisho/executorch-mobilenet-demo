# 🍋 Lemon Library Integration Guide

## Overview

**Lemon** (Lightweight Evaluation and Monitoring) is a performance evaluation framework for ExecuTorch models on Android. This guide shows you how to use the Lemon library in your project.

## Project Structure

```
executorch-mobilenet-demo/
├── app/                          # Demo application
│   └── src/main/
│       ├── java/com/uzi/executorch/
│       │   ├── MainActivity.kt
│       │   └── LemonDemoActivity.kt   # 🍋 Lemon demo
│       └── assets/
│           ├── mv2_xnnpack_fp32.pte   # FP32 model
│           └── mv2_xnnpack_int8_pt2e.pte  # INT8 quantized model
│
└── lemon/                        # 🍋 Lemon library module
    └── src/main/java/com/zi/lemon/
        ├── Lemon.kt             # Main entry point
        ├── core/
        │   ├── ModelEvaluator.kt
        │   ├── PerformanceConfig.kt
        │   ├── EvaluationResult.kt
        │   ├── ComparisonReport.kt
        │   ├── EvaluableModule.kt
        │   ├── BackendType.kt
        │   └── Metric.kt
        └── metrics/
            ├── LatencyMetric.kt
            ├── MemoryMetric.kt
            └── ThroughputMetric.kt
```

## Dependencies

### Add Lemon to your app's build.gradle.kts

```kotlin
dependencies {
    implementation(project(":lemon"))
}
```

### Lemon's dependencies (already configured)

```kotlin
// lemon/build.gradle.kts
dependencies {
    api("org.pytorch:executorch-android:1.0.0")
    implementation("com.facebook.soloader:soloader:0.10.5")
    implementation("com.facebook.fbjni:fbjni:0.5.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.0")
}
```

## Quick Start

### 1. Simple Evaluation

```kotlin
import com.zi.lemon.Lemon
import org.pytorch.executorch.Tensor
import org.pytorch.executorch.EValue

// Create evaluator with default metrics
val evaluator = Lemon.createDefault(context)

// Prepare test inputs
val inputs = List(100) {
    val tensor = Tensor.fromBlob(
        FloatArray(1 * 3 * 224 * 224) { Math.random().toFloat() },
        longArrayOf(1, 3, 224, 224)
    )
    arrayOf(EValue.from(tensor))
}

// Evaluate model
lifecycleScope.launch {
    val result = evaluator.evaluate(
        modelPath = "mv2_xnnpack_fp32.pte",
        inputs = inputs
    )
    
    result.printReport()
}
```

### 2. Custom Configuration

```kotlin
val evaluator = Lemon.create(context)
    .latency()          // Add latency measurement
    .memory()           // Add memory tracking
    .throughput()       // Add throughput calculation
    .modelSize()        // Add model size tracking
    .iterations(100)    // Number of iterations
    .warmup(10)         // Warmup iterations
    .backend(BackendType.XNNPACK)
    .build()
```

### 3. Compare Models (FP32 vs INT8)

```kotlin
// Evaluate baseline FP32 model
val fp32Result = evaluator.evaluate(
    modelPath = "mv2_xnnpack_fp32.pte",
    inputs = inputs
)

// Evaluate quantized INT8 model
val int8Result = evaluator.evaluate(
    modelPath = "mv2_xnnpack_int8_pt2e.pte",
    inputs = inputs
)

// Generate comparison report
val comparison = evaluator.compare(fp32Result, int8Result)
comparison.printSummary()

// Export to files
fp32Result.exportToJson("${filesDir}/fp32_results.json")
int8Result.exportToJson("${filesDir}/int8_results.json")
comparison.exportToMarkdown("${filesDir}/comparison.md")
```

## Available Metrics

### 1. **Latency Metric** ⚡

Measures inference time with detailed statistics:
- Mean latency
- Median latency
- P50, P95, P99 percentiles
- Min/Max latency
- Standard deviation

```kotlin
.latency()
.iterations(100)
.warmup(10)
```

### 2. **Memory Metric** 💾

Tracks memory usage:
- Peak PSS (Proportional Set Size)
- Peak RSS (Resident Set Size)
- Native heap allocation
- Java heap allocation
- Model file size

```kotlin
.memory()
```

### 3. **Throughput Metric** 🚀

Calculates samples processed per second:
- Samples per second
- Total samples processed
- Total time taken

```kotlin
.throughput()
.iterations(100)
```

### 4. **Model Size Metric** 📦

Reports model file size in bytes:

```kotlin
.modelSize()
```

## Output Examples

### Console Output

```
====================================
🍋 Lemon Evaluation Report
====================================
Model: mv2_xnnpack_int8_pt2e.pte
Backend: XNNPACK
Timestamp: 2025-01-15 10:30:45
------------------------------------
📊 Latency Statistics:
  Mean: 12.45 ms
  Median: 12.30 ms
  P95: 13.20 ms
  P99: 14.10 ms
  Min: 11.80 ms
  Max: 15.50 ms
  StdDev: 0.65 ms

⚡ Throughput Statistics:
  Throughput: 80.32 samples/sec
  Total Samples: 100
  Total Time: 1245.00 ms

💾 Memory Statistics:
  Peak PSS: 245 MB
  Native Heap: 180 MB
  Model Size: 14 MB
====================================
```

### Comparison Output

```
====================================
🍋 Lemon Comparison Report
====================================
Baseline:  mv2_xnnpack_fp32.pte (XNNPACK)
Optimized: mv2_xnnpack_int8_pt2e.pte (XNNPACK)
------------------------------------

📈 Performance Improvements:
  ⚡ Latency: 3.25x faster
  🚀 Throughput: +225.0% improvement
  💾 Memory: 65.3% reduction
  📦 Model Size: 75.0% smaller

------------------------------------

📊 Detailed Metrics:

Baseline:
  Latency: 40.50 ms
  Memory: 710 MB
  Model Size: 56 MB

Optimized:
  Latency: 12.45 ms
  Memory: 245 MB
  Model Size: 14 MB

====================================
```

### JSON Export

```json
{
  "modelPath": "mv2_xnnpack_int8_pt2e.pte",
  "backend": "XNNPACK",
  "latency": {
    "mean": 12.45,
    "median": 12.30,
    "p50": 12.30,
    "p95": 13.20,
    "p99": 14.10,
    "min": 11.80,
    "max": 15.50,
    "stdDev": 0.65,
    "unit": "ms",
    "name": "Latency"
  },
  "throughput": {
    "samplesPerSecond": 80.32,
    "totalSamples": 100,
    "totalTimeMs": 1245.0,
    "unit": "samples/sec",
    "name": "Throughput"
  },
  "memory": {
    "peakPss": 245,
    "peakRss": 512,
    "nativeHeap": 180,
    "javaHeap": 65,
    "modelSize": 14,
    "unit": "MB",
    "name": "Memory"
  },
  "timestamp": 1705315845000
}
```

## Demo Application

The project includes `LemonDemoActivity` that demonstrates:

1. **Quick Evaluation** - Fast evaluation of a single model
2. **Full Comparison** - Side-by-side comparison of FP32 vs INT8 models
3. **Interactive UI** - Compose-based interface with real-time results

### Running the Demo

1. Build and run the app
2. Tap "🍋 Lemon Evaluation Demo" button
3. Choose "🔬 Quick Evaluation" or "⚡ Full Comparison"
4. View results in the app

## API Reference

### Core Classes

#### **Lemon**
Main entry point with factory methods.

```kotlin
Lemon.create(context)         // Create builder
Lemon.createDefault(context)  // Create with default config
```

#### **ModelEvaluator**
Orchestrates model evaluation.

```kotlin
suspend fun evaluate(modelPath: String, inputs: List<Array<EValue>>): EvaluationResult
fun compare(baseline: EvaluationResult, optimized: EvaluationResult): ComparisonReport
```

#### **PerformanceConfig**
Configuration for evaluation.

```kotlin
PerformanceConfig.builder()
    .addMetric(MetricType.LATENCY)
    .iterations(100)
    .build()
```

#### **EvaluationResult**
Results from evaluation.

```kotlin
fun printReport()
fun exportToJson(outputPath: String)
fun getSummary(): String
```

#### **ComparisonReport**
Comparison between two evaluations.

```kotlin
fun printSummary()
fun exportToMarkdown(outputPath: String)
```

## Backend Support

Lemon supports all ExecuTorch backends:

```kotlin
enum class BackendType {
    CPU,
    XNNPACK,
    QUALCOMM_HTP,
    MEDIATEK_NPU,
    VULKAN
}
```

## Requirements

- **Android API 24+**
- **ExecuTorch 1.0.0+**
- **Kotlin 1.9+**
- **Kotlin Coroutines**

## Best Practices

### 1. Use Appropriate Iteration Counts

```kotlin
// Quick testing
.iterations(50).warmup(5)

// Production benchmarking
.iterations(200).warmup(20)
```

### 2. Test on Real Devices

```kotlin
// Always test on target devices, not just emulators
// Results vary significantly across devices
```

### 3. Handle Errors

```kotlin
try {
    val result = evaluator.evaluate(modelPath, inputs)
    result.printReport()
} catch (e: Exception) {
    Log.e("Lemon", "Evaluation failed: ${e.message}")
}
```

### 4. Export Results for Analysis

```kotlin
// Export to JSON for programmatic analysis
result.exportToJson("${filesDir}/results.json")

// Export comparison to Markdown for reports
comparison.exportToMarkdown("${filesDir}/comparison.md")
```

## Troubleshooting

### Issue: Model not found

```kotlin
// Make sure model is in assets folder
// or provide absolute path
val modelPath = "mv2_xnnpack_fp32.pte"  // assets
// or
val modelPath = "${filesDir}/model.pte"  // internal storage
```

### Issue: Out of memory

```kotlin
// Reduce iterations
.iterations(50)

// Or reduce input batch size
val inputs = List(50) { ... }  // instead of 100
```

### Issue: Slow evaluation

```kotlin
// Check if warmup is sufficient
.warmup(20)  // increase warmup iterations

// Or reduce measurement iterations
.iterations(50)
```

## Future Roadmap

- [ ] Energy consumption metric
- [ ] Per-layer profiling
- [ ] Real-time monitoring dashboard
- [ ] CI/CD integration
- [ ] iOS support
- [ ] Web-based visualization

## Contributing

Contributions to Lemon are welcome! Please open issues or pull requests on GitHub.

## License

Apache 2.0

---

Made with 🍋 for the ExecuTorch community

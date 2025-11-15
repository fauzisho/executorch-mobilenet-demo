# 🍋 Lemon

**Lightweight Evaluation and Monitoring for ExecuTorch on Android**

Lemon is a performance evaluation framework for ExecuTorch models on Android. It provides easy-to-use APIs for measuring latency, memory usage, throughput, and more.

## Features

- ⚡ **Latency Measurement** - Precise inference time with percentiles (P50, P95, P99)
- 💾 **Memory Tracking** - Native heap, Java heap, and PSS monitoring
- 🚀 **Throughput Analysis** - Samples per second calculation
- 📦 **Model Size Tracking** - File size measurement
- 🔄 **Comparison Reports** - Side-by-side model comparison
- 📊 **Export Options** - JSON and Markdown report generation

## Installation

Add to your `build.gradle.kts`:

```kotlin
dependencies {
    implementation(project(":lemon"))
}
```

Or if published to Maven:

```kotlin
dependencies {
    implementation("com.zi:lemon:0.1.0")
}
```

## Quick Start

### Simple Evaluation

```kotlin
import com.zi.lemon.Lemon
import com.zi.lemon.core.MetricType
import org.pytorch.executorch.Tensor
import org.pytorch.executorch.EValue

// Create evaluator with default config (latency, throughput, memory)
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
        modelPath = "models/mobilenet.pte",
        inputs = inputs
    )
    
    // Print results
    result.printReport()
    
    // Export to JSON
    result.exportToJson("${filesDir}/results.json")
}
```

### Custom Configuration

```kotlin
// Build custom evaluator
val evaluator = Lemon.create(context)
    .latency()
    .memory()
    .throughput()
    .modelSize()
    .iterations(200)
    .warmup(20)
    .backend(BackendType.XNNPACK)
    .build()
```

### Compare Models

```kotlin
// Evaluate baseline model
val baselineResult = evaluator.evaluate(
    modelPath = "models/mobilenet_fp32.pte",
    inputs = inputs
)

// Evaluate quantized model
val quantizedResult = evaluator.evaluate(
    modelPath = "models/mobilenet_int8.pte",
    inputs = inputs
)

// Compare results
val comparison = evaluator.compare(baselineResult, quantizedResult)
comparison.printSummary()
comparison.exportToMarkdown("${filesDir}/comparison.md")
```

## Output Examples

### Console Output

```
====================================
🍋 Lemon Evaluation Report
====================================
Model: models/mobilenet_int8.pte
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
  Peak RSS: 512 MB
  Native Heap: 180 MB
  Java Heap: 65 MB
  Model Size: 14 MB

====================================
```

### Comparison Report

```
====================================
🍋 Lemon Comparison Report
====================================
Baseline:  models/mobilenet_fp32.pte (CPU)
Optimized: models/mobilenet_int8.pte (XNNPACK)
------------------------------------

📈 Performance Improvements:
  ⚡ Latency: 3.25x faster
  🚀 Throughput: +225.0% improvement
  💾 Memory: 65.3% reduction
  📦 Model Size: 75.0% smaller

------------------------------------
====================================
```

## API Reference

### Core Classes

- **`Lemon`** - Main entry point with factory methods
- **`ModelEvaluator`** - Orchestrates evaluation of models
- **`PerformanceConfig`** - Configuration for evaluation
- **`EvaluationResult`** - Results of single evaluation
- **`ComparisonReport`** - Comparison between two evaluations

### Metrics

- **`LatencyMetric`** - Measures inference latency
- **`MemoryMetric`** - Tracks memory usage
- **`ThroughputMetric`** - Calculates throughput
- **`ModelSizeMetric`** - Reports model file size

### Configuration Options

```kotlin
PerformanceConfig.builder()
    .addMetric(MetricType.LATENCY)      // Add latency measurement
    .addMetric(MetricType.MEMORY)       // Add memory tracking
    .addMetric(MetricType.THROUGHPUT)   // Add throughput calculation
    .addMetric(MetricType.MODEL_SIZE)   // Add model size tracking
    .iterations(100)                    // Number of iterations
    .warmup(10)                         // Warmup iterations
    .backend(BackendType.XNNPACK)       // Backend selection
    .profiling(true)                    // Enable profiling
    .build()
```

## Requirements

- Android API 24+
- ExecuTorch 0.7.0+
- Kotlin 1.9+
- Kotlin Coroutines

## License

Apache 2.0

## Contributing

Contributions welcome! Please open an issue or PR.

## Roadmap

- [ ] Energy consumption metric
- [ ] Per-layer profiling
- [ ] Real-time monitoring
- [ ] CI/CD integration
- [ ] iOS support
- [ ] Web dashboard

---

Made with 🍋 by the ExecuTorch community

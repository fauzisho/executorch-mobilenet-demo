# 🍋 Lemon Metrics Guide

## Complete Metrics Reference

### Overview

Lemon provides 5 comprehensive metrics for evaluating ExecuTorch models:

1. **LatencyMetric** ⚡ - Inference time measurement
2. **ThroughputMetric** 🚀 - Samples per second
3. **MemoryMetric** 💾 - Memory usage tracking
4. **EnergyMetric** 🔋 - Power consumption (NEW!)
5. **ModelSizeMetric** 📦 - Model file size (NEW!)

---

## 1. LatencyMetric ⚡

### What It Measures
- Mean, median latency
- P50, P95, P99 percentiles
- Min/max latency
- Standard deviation

### Usage
```kotlin
val evaluator = Lemon.create(context)
    .latency()
    .iterations(100)
    .warmup(10)
    .build()
```

### Output Example
```
⚡ Latency Statistics:
  Mean: 12.45 ms
  Median: 12.30 ms
  P95: 13.20 ms
  P99: 14.10 ms
  Min: 11.80 ms
  Max: 15.50 ms
  StdDev: 0.65 ms
```

### When to Use
- Comparing model performance
- Optimizing inference speed
- SLA/latency requirements

---

## 2. ThroughputMetric 🚀

### What It Measures
- Samples processed per second
- Total processing time
- Average throughput

### Usage
```kotlin
val evaluator = Lemon.create(context)
    .throughput()
    .iterations(100)
    .build()
```

### Output Example
```
🚀 Throughput Statistics:
  Throughput: 80.32 samples/sec
  Total Samples: 100
  Total Time: 1245.00 ms
```

### When to Use
- Batch processing scenarios
- Server/edge deployment planning
- Capacity estimation

---

## 3. MemoryMetric 💾

### What It Measures
- Peak PSS (Proportional Set Size)
- Peak RSS (Resident Set Size)
- Native heap allocation
- Java heap allocation
- Model file size

### Usage
```kotlin
val evaluator = Lemon.create(context)
    .memory()
    .build()
```

### Output Example
```
💾 Memory Statistics:
  Peak PSS: 245 MB
  Peak RSS: 512 MB
  Native Heap: 180 MB
  Java Heap: 65 MB
  Model Size: 14 MB
```

### When to Use
- Memory-constrained devices
- OOM debugging
- Comparing quantization impact

---

## 4. EnergyMetric 🔋 (NEW!)

### What It Measures
- Energy consumed (mAh)
- Average power consumption (mW)
- Battery level change
- Duration of measurement

### Usage
```kotlin
val evaluator = Lemon.create(context)
    .energy()
    .iterations(100)
    .build()
```

### Output Example
```
🔋 Energy Statistics:
  Energy Consumed: 15.50 mAh
  Duration: 5000ms
  Average Power: 11480.00 mW
  Battery Level: 85% → 84%
```

### Requirements
- Android API 21+ (Lollipop)
- Physical device (not emulator)
- Battery not charging

### Limitations
- Less accurate on some devices
- Affected by background processes
- Battery level changes may be minimal for short tests

### When to Use
- Battery life optimization
- Comparing power efficiency
- Sustainable AI research

---

## 5. ModelSizeMetric 📦 (NEW!)

### What It Measures
- Model file size in bytes
- Size in KB, MB
- File path validation
- Compression ratio (when comparing)

### Usage
```kotlin
val evaluator = Lemon.create(context)
    .modelSize()
    .build()
```

### Output Example
```
📦 Model Size Statistics:
  Size: 14.25 MB (14942208 bytes)
  File: /data/local/tmp/model.pte
  Valid: ✅ Yes
```

### Utility Functions
```kotlin
// Calculate compression ratio
val ratio = ModelSizeMetric.calculateCompressionRatio(
    original = fp32SizeResult,
    compressed = int8SizeResult
)
// Returns: 4.0 (4x smaller)

// Calculate size reduction percentage
val reduction = ModelSizeMetric.calculateSizeReduction(
    original = fp32SizeResult,
    compressed = int8SizeResult
)
// Returns: 75.0 (75% smaller)
```

### When to Use
- App download size optimization
- Storage capacity planning
- Quantization compression analysis

---

## Combining Metrics

### Default Configuration
```kotlin
val evaluator = Lemon.createDefault(context)
// Includes: latency, throughput, memory
```

### Complete Configuration
```kotlin
val evaluator = Lemon.createComplete(context)
// Includes: ALL metrics
```

### Custom Configuration
```kotlin
val evaluator = Lemon.create(context)
    .latency()
    .memory()
    .energy()
    .modelSize()
    .iterations(200)
    .warmup(20)
    .backend(BackendType.XNNPACK)
    .build()
```

---

## Metric Comparison

| Metric | Speed | Accuracy | Resource | Use Case |
|--------|-------|----------|----------|----------|
| **Latency** | ⭐⭐⭐ | ⭐⭐⭐⭐⭐ | Low | Real-time apps |
| **Throughput** | ⭐⭐⭐ | ⭐⭐⭐⭐ | Low | Batch processing |
| **Memory** | ⭐⭐ | ⭐⭐⭐⭐ | Medium | OOM prevention |
| **Energy** | ⭐ | ⭐⭐⭐ | High | Battery optimization |
| **Model Size** | ⭐⭐⭐⭐⭐ | ⭐⭐⭐⭐⭐ | Very Low | Storage planning |

---

## Utility Classes

### DataLoader

Generates test inputs for evaluation:

```kotlin
val dataLoader = DataLoader(context)

// Random normalized inputs
val inputs = dataLoader.generateRandomInputs(
    count = 100,
    shape = longArrayOf(1, 3, 224, 224),
    normalization = DataLoader.NormalizationType.IMAGENET
)

// Fixed inputs (deterministic)
val fixedInputs = dataLoader.generateFixedInputs(
    count = 100,
    value = 0.5f
)

// Convert bitmap to tensor
val bitmap = loadBitmap()
val tensorInput = dataLoader.bitmapToTensor(bitmap)
```

### TensorUtils

Tensor analysis and manipulation:

```kotlin
// Calculate statistics
val stats = TensorUtils.calculateStatistics(tensor)
println(stats) // min, max, mean, median, stdDev

// Validate shape
val isValid = TensorUtils.validateShape(
    tensor, 
    longArrayOf(1, 3, 224, 224)
)

// Apply softmax
val logits = floatArrayOf(2.0f, 1.0f, 0.1f)
val probabilities = TensorUtils.softmax(logits)

// Get top K predictions
val topK = TensorUtils.topK(probabilities, k = 5)

// Check for invalid values
val hasNaN = TensorUtils.hasInvalidValues(tensor)
```

---

## Report Generation

### JSON Export
```kotlin
result.exportToJson("${filesDir}/result.json")
```

### CSV Export
```kotlin
val reporter = ReportGenerator()
reporter.exportToCsv(result, "${filesDir}/result.csv")

// Multiple results
reporter.exportMultipleToCsv(
    listOf(result1, result2, result3),
    "${filesDir}/results.csv"
)
```

### HTML Report
```kotlin
val reporter = ReportGenerator()
reporter.exportToHtml(result, "${filesDir}/report.html")
```

### LaTeX Table (for papers)
```kotlin
val reporter = ReportGenerator()
val latexTable = reporter.generateLatexTable(comparison)
println(latexTable)
```

---

## Best Practices

### 1. Choose Appropriate Metrics

**For Real-Time Apps:**
```kotlin
Lemon.create(context)
    .latency()
    .memory()
    .build()
```

**For Batch Processing:**
```kotlin
Lemon.create(context)
    .throughput()
    .memory()
    .build()
```

**For Battery-Constrained Devices:**
```kotlin
Lemon.create(context)
    .energy()
    .latency()
    .build()
```

**For Research/Papers:**
```kotlin
Lemon.createComplete(context) // All metrics
```

### 2. Iteration Guidelines

| Scenario | Iterations | Warmup |
|----------|-----------|--------|
| Quick test | 20-50 | 5 |
| Development | 50-100 | 10 |
| Benchmarking | 100-200 | 20 |
| Publication | 200-500 | 50 |

### 3. Energy Measurement Tips

- Ensure device is not charging
- Close background apps
- Wait for device to cool down
- Use airplane mode
- Multiple runs for accuracy

### 4. Combining with DataLoader

```kotlin
val dataLoader = DataLoader(context)
val evaluator = Lemon.createComplete(context)

// ImageNet-normalized random inputs
val inputs = dataLoader.generateRandomInputs(
    count = 100,
    normalization = DataLoader.NormalizationType.IMAGENET
)

val result = evaluator.evaluate(modelPath, inputs)
```

---

## Advanced Usage

### Custom Metric Analysis

```kotlin
val result = evaluator.evaluate(modelPath, inputs)

// Analyze latency distribution
result.latency?.let { latency ->
    println("Latency range: ${latency.max - latency.min} ms")
    println("Consistency: ${latency.stdDev / latency.mean * 100}%")
}

// Memory efficiency
result.memory?.let { memory ->
    val efficiency = memory.modelSize.toDouble() / memory.peakPss
    println("Memory efficiency: $efficiency")
}
```

### Batch Evaluation

```kotlin
val models = listOf("fp32.pte", "int8.pte", "fp16.pte")
val results = models.map { model ->
    evaluator.evaluate(getAssetFilePath(model), inputs)
}

// Export all results
val reporter = ReportGenerator()
reporter.exportMultipleToCsv(results, "${filesDir}/batch_results.csv")
```

---

## Troubleshooting

### Energy Metric Returns Zero

**Cause:** Device doesn't support energy counter or battery not draining

**Solution:**
- Use longer test duration
- Increase iterations
- Check device compatibility

### Model Size Returns -1

**Cause:** Invalid model path

**Solution:**
```kotlin
val modelPath = getAssetFilePath("model.pte")
val file = File(modelPath)
println("File exists: ${file.exists()}")
```

### Memory Measurements Inconsistent

**Cause:** Background processes or GC interference

**Solution:**
- Increase warmup iterations
- Close background apps
- Run multiple times and average

---

Made with 🍋 for comprehensive evaluation

# 🍋 Lemon Quick Start Guide

## 5-Minute Setup

### Step 1: Add Dependency (if using as library)

```kotlin
// app/build.gradle.kts
dependencies {
    implementation(project(":lemon"))
}
```

### Step 2: Copy Model from Assets

```kotlin
private fun getAssetFilePath(assetName: String): String {
    val file = File(filesDir, assetName)
    if (file.exists()) return file.absolutePath
    
    assets.open(assetName).use { input ->
        FileOutputStream(file).use { output ->
            input.copyTo(output)
        }
    }
    return file.absolutePath
}
```

### Step 3: Prepare Test Inputs

```kotlin
private fun prepareTestInputs(count: Int = 100): List<Array<EValue>> {
    return List(count) {
        val tensor = Tensor.fromBlob(
            FloatArray(1 * 3 * 224 * 224) { (Math.random() * 2 - 1).toFloat() },
            longArrayOf(1, 3, 224, 224)
        )
        arrayOf(EValue.from(tensor))
    }
}
```

### Step 4: Run Evaluation

```kotlin
lifecycleScope.launch {
    // Get model path
    val modelPath = getAssetFilePath("model.pte")
    
    // Create evaluator
    val evaluator = Lemon.createDefault(context)
    
    // Prepare inputs
    val inputs = prepareTestInputs(100)
    
    // Evaluate
    val result = evaluator.evaluate(modelPath, inputs)
    
    // Print results
    result.printReport()
}
```

### Step 5: Compare Models (Optional)

```kotlin
// Evaluate baseline
val fp32 = evaluator.evaluate(
    getAssetFilePath("fp32.pte"), 
    inputs
)

// Evaluate optimized
val int8 = evaluator.evaluate(
    getAssetFilePath("int8.pte"), 
    inputs
)

// Compare
val comparison = evaluator.compare(fp32, int8)
comparison.printSummary()
```

---

## Configuration Options

### Default Configuration

```kotlin
Lemon.createDefault(context)
// Includes: latency, throughput, memory
// Iterations: 100, Warmup: 10
```

### Custom Configuration

```kotlin
Lemon.create(context)
    .latency()              // Add latency metric
    .memory()               // Add memory metric  
    .throughput()           // Add throughput metric
    .modelSize()            // Add model size metric
    .iterations(100)        // Number of iterations
    .warmup(10)             // Warmup iterations
    .backend(BackendType.XNNPACK)  // Backend selection
    .build()
```

---

## Available Metrics

| Metric | Info | Enable With |
|--------|------|-------------|
| **Latency** | Mean, median, P95, P99 | `.latency()` |
| **Memory** | PSS, RSS, heap usage | `.memory()` |
| **Throughput** | Samples per second | `.throughput()` |
| **Model Size** | File size in bytes | `.modelSize()` |

---

## Export Results

### JSON Export

```kotlin
result.exportToJson("${filesDir}/results.json")
```

### Markdown Export (for comparisons)

```kotlin
comparison.exportToMarkdown("${filesDir}/report.md")
```

### Console Output

```kotlin
result.printReport()         // Pretty console output
println(result.getSummary()) // One-line summary
```

---

## Common Patterns

### Pattern 1: Quick Test

```kotlin
val evaluator = Lemon.createDefault(context)
val result = evaluator.evaluate(modelPath, inputs)
result.printReport()
```

### Pattern 2: Detailed Benchmark

```kotlin
val evaluator = Lemon.create(context)
    .latency()
    .memory()
    .throughput()
    .modelSize()
    .iterations(200)
    .warmup(20)
    .build()

val result = evaluator.evaluate(modelPath, inputs)
result.exportToJson("${filesDir}/benchmark.json")
```

### Pattern 3: Model Comparison

```kotlin
val evaluator = Lemon.createDefault(context)

val fp32 = evaluator.evaluate(fp32Path, inputs)
val int8 = evaluator.evaluate(int8Path, inputs)

val comparison = evaluator.compare(fp32, int8)
comparison.exportToMarkdown("${filesDir}/comparison.md")
```

---

## Expected Output

### Console Output Example

```
====================================
🍋 Lemon Evaluation Report
====================================
Model: mv2_xnnpack_int8_pt2e.pte
Backend: XNNPACK
------------------------------------
📊 Latency Statistics:
  Mean: 12.45 ms
  Median: 12.30 ms
  P95: 13.20 ms
  P99: 14.10 ms

⚡ Throughput Statistics:
  Throughput: 80.32 samples/sec

💾 Memory Statistics:
  Peak PSS: 245 MB
  Native Heap: 180 MB
====================================
```

### Comparison Output Example

```
====================================
🍋 Lemon Comparison Report
====================================
Baseline:  mv2_xnnpack_fp32.pte
Optimized: mv2_xnnpack_int8_pt2e.pte
------------------------------------

📈 Performance Improvements:
  ⚡ Latency: 3.25x faster
  🚀 Throughput: +225.0% improvement
  💾 Memory: 65.3% reduction
  📦 Model Size: 75.0% smaller
====================================
```

---

## Tips

1. **Use real device** - Not emulator
2. **Close other apps** - For accurate results
3. **Run multiple times** - Results may vary
4. **Cool down device** - Between heavy tests
5. **Use warmup** - First few runs are slower

---

## Next Steps

- ✅ Read full guide: `LEMON_GUIDE.md`
- 🐛 Troubleshooting: `TROUBLESHOOTING.md`
- 📚 API docs: Check KDoc comments
- 📝 Write paper: Use results for publication

---

Made with 🍋 for ExecuTorch

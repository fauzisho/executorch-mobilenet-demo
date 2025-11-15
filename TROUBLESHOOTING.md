# 🍋 Lemon Troubleshooting Guide

## Common Issues and Solutions

### 1. "Failed to load model from [model].pte"

**Cause:** Model file path is incorrect or model not copied from assets.

**Solution:**
```kotlin
// ❌ Wrong - passing asset name directly
val result = evaluator.evaluate(
    modelPath = "model.pte",  // This won't work!
    inputs = inputs
)

// ✅ Correct - get absolute path first
private fun getAssetFilePath(assetName: String): String {
    val file = File(filesDir, assetName)
    
    if (file.exists() && file.length() > 0) {
        return file.absolutePath
    }
    
    // Copy from assets
    assets.open(assetName).use { inputStream ->
        FileOutputStream(file).use { outputStream ->
            inputStream.copyTo(outputStream)
        }
    }
    
    return file.absolutePath
}

// Use it
val modelPath = getAssetFilePath("model.pte")
val result = evaluator.evaluate(modelPath, inputs)
```

---

### 2. Out of Memory Error

**Cause:** Too many iterations or large batch size.

**Solution:**
```kotlin
// Reduce iterations
val evaluator = Lemon.create(context)
    .latency()
    .memory()
    .iterations(50)  // Instead of 100+
    .warmup(5)       // Instead of 10+
    .build()

// Reduce input batch size
val inputs = prepareTestInputs(count = 50)  // Instead of 100+
```

---

### 3. "Module not loaded. Call load() first"

**Cause:** Model wasn't loaded before evaluation.

**Solution:**
This shouldn't happen with `ModelEvaluator` as it loads automatically.  
If using `EvaluableModule` directly:
```kotlin
val module = EvaluableModule(context, modelPath)
module.load()  // Must call load()
module.forward(*inputs)
```

---

### 4. Slow Evaluation

**Cause:** Running on emulator or debug build.

**Solution:**
1. **Use real device** - Emulators are much slower
2. **Use release build:**
   ```gradle
   buildTypes {
       release {
           isMinifyEnabled = true
           proguardFiles(...)
       }
   }
   ```
3. **Check backend:**
   ```kotlin
   .backend(BackendType.XNNPACK)  // Faster than CPU
   ```

---

### 5. Incorrect Memory Measurements

**Cause:** Background processes or garbage collection interference.

**Solution:**
```kotlin
// Add more warmup iterations
.warmup(20)  // More warmup helps stabilize

// Force GC before measurement (already done in MemoryMetric)
System.gc()
Thread.sleep(100)
```

---

### 6. Model Size Returns -1

**Cause:** Invalid model path or file doesn't exist.

**Solution:**
```kotlin
// Check if file exists
val modelPath = getAssetFilePath("model.pte")
val file = File(modelPath)
println("Model exists: ${file.exists()}")
println("Model size: ${file.length()} bytes")
```

---

### 7. Comparison Shows No Improvements

**Possible Causes:**
1. Using same model for both evaluations
2. Backend optimization not enabled
3. Model already optimized

**Solution:**
```kotlin
// Verify you're comparing different models
val fp32Result = evaluator.evaluate("mv2_xnnpack_fp32.pte", inputs)
val int8Result = evaluator.evaluate("mv2_xnnpack_int8_pt2e.pte", inputs)

// Check file sizes to confirm they're different
println("FP32: ${fp32Result.modelSize} bytes")
println("INT8: ${int8Result.modelSize} bytes")
```

---

### 8. App Crashes on Start

**Cause:** SoLoader not initialized or ExecuTorch library missing.

**Solution:**
```kotlin
// In Activity onCreate()
SoLoader.init(this, false)

// In build.gradle.kts
dependencies {
    implementation("org.pytorch:executorch-android:1.0.0")
    implementation("com.facebook.soloader:soloader:0.10.5")
    implementation("com.facebook.fbjni:fbjni:0.5.1")
}
```

---

### 9. Serialization Error on Export

**Cause:** Kotlin serialization plugin not applied.

**Solution:**
```kotlin
// In lemon/build.gradle.kts
plugins {
    id("org.jetbrains.kotlin.plugin.serialization") version "2.0.21"
}

dependencies {
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.0")
}
```

---

### 10. Results Inconsistent Between Runs

**Cause:** Thermal throttling or CPU frequency scaling on device.

**Solution:**
1. **Cool down device** between runs
2. **Use more iterations** for averaging
3. **Check device temperature:**
   ```kotlin
   val thermal = getSystemService(Context.THERMAL_SERVICE) as ThermalManager
   val status = thermal.currentThermalStatus
   println("Thermal status: $status")
   ```

---

## Debugging Tips

### Enable Verbose Logging

```kotlin
// In ModelEvaluator or metrics
android.util.Log.d("Lemon", "Starting evaluation...")
android.util.Log.d("Lemon", "Model loaded: ${module.isLoaded}")
android.util.Log.d("Lemon", "Iterations: $iterations")
```

### Verify Model Files

```kotlin
// Check models in assets
val assetManager = context.assets
val files = assetManager.list("")
files?.forEach { file ->
    if (file.endsWith(".pte")) {
        println("Found model: $file")
    }
}
```

### Test with Minimal Config

```kotlin
// Start with just latency
val evaluator = Lemon.create(context)
    .latency()
    .iterations(10)  // Very small
    .warmup(2)
    .build()
```

---

## Device-Specific Issues

### Samsung Devices

- May have aggressive battery optimization
- Disable battery optimization for your app
- Settings → Apps → Your App → Battery → Unrestricted

### Xiaomi/MIUI Devices

- MIUI may kill background processes
- Enable "Autostart" permission
- Disable "Battery Saver"

### Huawei Devices

- May restrict memory access
- Grant all permissions
- Disable "App Launch" management

---

## Performance Expectations

### Typical Latency (MobileNetV2 on mid-range phone)

| Model | Backend | Expected Latency |
|-------|---------|------------------|
| FP32 | CPU | 40-60 ms |
| FP32 | XNNPACK | 15-25 ms |
| INT8 | XNNPACK | 5-12 ms |
| FP16 | Vulkan | 8-15 ms |

### Memory Usage

| Model | Expected Memory |
|-------|----------------|
| FP32 | 400-600 MB |
| INT8 | 150-300 MB |
| FP16 | 200-400 MB |

**If your results are drastically different, something may be wrong!**

---

## Getting Help

1. **Check logs:** Use `adb logcat` to see detailed errors
2. **File issue:** Report bugs with:
   - Device model and Android version
   - Full error message and stack trace
   - Steps to reproduce
   - Expected vs actual behavior

3. **Community:** Ask on ExecuTorch discussions or forums

---

## Advanced Debugging

### Use Android Profiler

1. Open Android Studio Profiler
2. Select your app
3. Monitor CPU, Memory, Network during evaluation
4. Look for spikes or anomalies

### Enable ExecuTorch Logging

```kotlin
// Set log level (if ExecuTorch supports it)
System.setProperty("executorch.log.level", "DEBUG")
```

### Verify Model Format

```bash
# Check model file
file model.pte

# Should output something like:
# model.pte: data
```

---

Made with 🍋 by the Lemon team

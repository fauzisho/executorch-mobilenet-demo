# 🍋 Lemon Demo Activity - Updated!

## Summary of Changes

The `LemonDemoActivity` has been completely updated to showcase ALL new features including the 2 new metrics and utility classes!

---

## ✅ What's New in the Demo

### 1. Three Evaluation Modes

#### **Quick Evaluation** 🔬
- Uses `Lemon.createDefault()`
- Metrics: Latency + Throughput + Memory
- 50 iterations (fast)
- Perfect for quick testing

#### **Complete Evaluation** 🌟 (NEW!)
- Uses `Lemon.createComplete()`
- Metrics: ALL 5 (Latency + Throughput + Memory + Energy + Model Size)
- 100 iterations
- Showcases all new features
- Exports to JSON, CSV, and HTML

#### **Full Comparison** ⚡
- Compares FP32 vs INT8 models
- Uses custom configuration
- Exports to Markdown and LaTeX
- Perfect for research/papers

---

### 2. New Features Demonstrated

#### **DataLoader Utility** 📊
```kotlin
val dataLoader = DataLoader(this)
val inputs = dataLoader.generateRandomInputs(
    count = 100,
    shape = DataLoader.CommonShapes.MOBILENET,
    normalization = DataLoader.NormalizationType.IMAGENET
)
```

#### **ReportGenerator Utility** 📄
```kotlin
val reporter = ReportGenerator()
reporter.exportToJson(result, "${reportsDir}/complete_eval.json")
reporter.exportToCsv(result, "${reportsDir}/complete_eval.csv")
reporter.exportToHtml(result, "${reportsDir}/complete_eval.html")
reporter.generateLatexTable(comparison) // For papers!
```

#### **New Metrics Displayed** 🎯
- **Energy Metric** 🔋:
  ```
  🔋 Energy (NEW!):
    Consumed: 15.50 mAh
    Avg Power: 11480.00 mW
    Battery: 85% → 84%
  ```

- **Model Size Metric** 📦:
  ```
  📦 Model Size (NEW!):
    14 MB
  ```

---

## 📱 UI Updates

### Three Evaluation Buttons

1. **"🔬 Quick Evaluation (Default Metrics)"**
   - Blue button
   - Fast evaluation with core metrics
   - Good for development

2. **"🌟 Complete Evaluation (All Metrics)"** (NEW!)
   - Green button
   - Shows ALL features including Energy and Model Size
   - Exports to multiple formats

3. **"⚡ Full Comparison (FP32 vs INT8)"**
   - Yellow/Lime button
   - Side-by-side model comparison
   - Exports Markdown and LaTeX

### Result Cards

Each evaluation type has its own colored card:
- **Quick**: Yellow/Lime card
- **Complete**: Green card (NEW!)
- **Comparison**: Orange card

---

## 📂 File Exports

All results are now exported to:
```
/data/data/com.uzi.executorch/files/lemon_reports/
├── quick_eval.json
├── complete_eval.json
├── complete_eval.csv
├── complete_eval.html
├── comparison.md
└── comparison_table.tex
```

### Access Exported Files

```bash
# View JSON
adb shell "run-as com.uzi.executorch cat /data/data/com.uzi.executorch/files/lemon_reports/complete_eval.json"

# Pull HTML report
adb pull /data/data/com.uzi.executorch/files/lemon_reports/complete_eval.html

# View markdown comparison
adb shell "run-as com.uzi.executorch cat /data/data/com.uzi.executorch/files/lemon_reports/comparison.md"

# Get LaTeX table for papers
adb shell "run-as com.uzi.executorch cat /data/data/com.uzi.executorch/files/lemon_reports/comparison_table.tex"
```

---

## 🎯 Demo Flow

### Flow 1: Quick Test
1. Launch app
2. Tap "🍋 Lemon Evaluation Demo"
3. Tap "🔬 Quick Evaluation"
4. Wait ~30 seconds
5. See results with Latency, Throughput, Memory

### Flow 2: Complete Evaluation (Showcase New Features)
1. Launch app
2. Tap "🍋 Lemon Evaluation Demo"
3. Tap "🌟 Complete Evaluation (All Metrics)"
4. Wait ~60 seconds
5. See ALL 5 metrics including:
   - ⚡ Latency
   - 🚀 Throughput
   - 💾 Memory
   - 🔋 **Energy (NEW!)**
   - 📦 **Model Size (NEW!)**
6. Files exported to JSON, CSV, HTML

### Flow 3: Model Comparison
1. Launch app
2. Tap "🍋 Lemon Evaluation Demo"
3. Tap "⚡ Full Comparison (FP32 vs INT8)"
4. Wait ~90 seconds
5. See comparison with speedup ratios
6. Files exported to Markdown and LaTeX

---

## 📊 Expected Output Examples

### Quick Evaluation Output
```
Model: mv2_xnnpack_fp32.pte
Backend: XNNPACK
Iterations: 50 (Quick)

⚡ Latency:
  Mean: 20.45 ms
  Median: 20.30 ms
  P95: 22.20 ms
  P99: 24.10 ms
  StdDev: 1.15 ms

🚀 Throughput:
  48.32 samples/sec
  Total Time: 1035 ms

💾 Memory:
  Peak PSS: 512 MB
  Native Heap: 384 MB
  Java Heap: 128 MB

📄 Exported to: lemon_reports/quick_eval.json
```

### Complete Evaluation Output
```
Model: mv2_xnnpack_fp32.pte
Backend: XNNPACK
Iterations: 100

⚡ Latency:
  Mean: 19.85 ms
  Median: 19.70 ms
  P95: 21.50 ms
  P99: 23.20 ms

🚀 Throughput:
  50.37 samples/sec

💾 Memory:
  Peak PSS: 515 MB
  Native Heap: 387 MB

🔋 Energy (NEW!):
  Consumed: 15.50 mAh
  Avg Power: 11480.00 mW
  Battery: 85% → 84%

📦 Model Size (NEW!):
  56 MB

📄 Exported to:
  - complete_eval.json
  - complete_eval.csv
  - complete_eval.html
```

### Comparison Output
```
🍋 Model Comparison
=============================================

Baseline:  mv2_xnnpack_fp32.pte
Optimized: mv2_xnnpack_int8_pt2e.pte

⚡ Latency Speedup: 3.25x faster
🚀 Throughput: +225.0% improvement
💾 Memory Savings: 65.3% reduction
📦 Model Size: 75.0% smaller

---------------------------------------------

Detailed Metrics:

FP32 Model:
  Latency: 20.50 ms
  Memory: 515 MB
  Size: 56 MB

INT8 Model:
  Latency: 6.30 ms
  Memory: 178 MB
  Size: 14 MB

📄 Exported to:
  - comparison.md
  - comparison_table.tex (for papers)
```

---

## 🛠️ Key Code Improvements

### 1. Uses DataLoader Utility
```kotlin
// OLD: Manual tensor creation
val tensor = Tensor.fromBlob(
    FloatArray(1 * 3 * 224 * 224) { ... },
    longArrayOf(1, 3, 224, 224)
)

// NEW: DataLoader with proper normalization
val dataLoader = DataLoader(this)
val inputs = dataLoader.generateRandomInputs(
    count = 100,
    normalization = DataLoader.NormalizationType.IMAGENET
)
```

### 2. Uses ReportGenerator
```kotlin
// Multiple export formats with one utility
val reporter = ReportGenerator()
reporter.exportToJson(result, path)
reporter.exportToCsv(result, path)
reporter.exportToHtml(result, path)
reporter.generateLatexTable(comparison)
```

### 3. Three Evaluation Modes
```kotlin
// Default
Lemon.createDefault(this)

// Complete (NEW!)
Lemon.createComplete(this)

// Custom
Lemon.create(this)
    .latency()
    .memory()
    .modelSize()
    .build()
```

---

## 🧪 Testing the Updated Demo

### Prerequisites
- Device with Android API 24+
- Models in assets folder:
  - `mv2_xnnpack_fp32.pte`
  - `mv2_xnnpack_int8_pt2e.pte`

### Test Steps

1. **Build and Install**
   ```bash
   ./gradlew :app:installDebug
   ```

2. **Launch Demo**
   - Open app
   - Tap "🍋 Lemon Evaluation Demo"

3. **Test Quick Evaluation**
   - Tap "🔬 Quick Evaluation"
   - Verify result shows Latency, Throughput, Memory
   - Check file: `lemon_reports/quick_eval.json`

4. **Test Complete Evaluation** (NEW!)
   - Tap "🌟 Complete Evaluation"
   - Verify result shows ALL 5 metrics
   - Check files: JSON, CSV, HTML

5. **Test Comparison**
   - Tap "⚡ Full Comparison"
   - Verify speedup calculations
   - Check files: Markdown, LaTeX

### Verify Exports

```bash
# List all exports
adb shell "run-as com.uzi.executorch ls -lh /data/data/com.uzi.executorch/files/lemon_reports/"

# Pull HTML report to view in browser
adb pull /data/data/com.uzi.executorch/files/lemon_reports/complete_eval.html
open complete_eval.html

# View LaTeX table
adb shell "run-as com.uzi.executorch cat /data/data/com.uzi.executorch/files/lemon_reports/comparison_table.tex"
```

---

## 📸 Screenshots to Take

1. Main demo screen with 3 buttons
2. Quick evaluation result
3. **Complete evaluation result** (showing energy + model size)
4. **Comparison result** (showing speedup ratios)

---

## 🎉 What Makes This Demo Great

1. ✅ **Shows all 5 metrics** including new ones
2. ✅ **Uses DataLoader utility** for proper input generation
3. ✅ **Uses ReportGenerator** for multi-format exports
4. ✅ **Three evaluation modes** (quick, complete, comparison)
5. ✅ **Clean UI** with colored cards per mode
6. ✅ **Comprehensive outputs** with all details
7. ✅ **Export to multiple formats** (JSON, CSV, HTML, Markdown, LaTeX)
8. ✅ **Ready for research** with LaTeX table generation

---

## 🚀 Next Steps

1. **Run the demo** and test all three modes
2. **Check exported files** to verify multi-format export works
3. **Use for benchmarking** your quantized models
4. **Include in paper** using the LaTeX table export

---

Made with 🍋 - Fully featured demo showcasing ALL capabilities!

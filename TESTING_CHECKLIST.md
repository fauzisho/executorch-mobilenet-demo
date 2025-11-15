# 🧪 Lemon Testing Checklist

## Before You Test

- [ ] Project builds successfully
- [ ] No Gradle errors
- [ ] All models present in `app/src/main/assets/`
- [ ] Device connected (not emulator)
- [ ] Sufficient storage space on device

---

## Test 1: Basic App Launch ✅

**Goal:** Verify app starts correctly

1. [ ] Build and install app
2. [ ] App launches without crash
3. [ ] MainActivity displays correctly
4. [ ] "🍋 Lemon Evaluation Demo" button is visible

---

## Test 2: Navigate to Lemon Demo ✅

**Goal:** Verify navigation works

1. [ ] Tap "🍋 Lemon Evaluation Demo" button
2. [ ] LemonDemoActivity opens
3. [ ] UI displays correctly with:
   - [ ] Header "🍋 Lemon Evaluation Demo"
   - [ ] "🔬 Quick Evaluation" button
   - [ ] "⚡ Full Comparison" button
   - [ ] "About Lemon" info card

---

## Test 3: Quick Evaluation ⚡

**Goal:** Single model evaluation works

**Steps:**
1. [ ] Tap "🔬 Quick Evaluation"
2. [ ] Loading indicator appears
3. [ ] Wait for evaluation (30-60 seconds)
4. [ ] "📊 Evaluation Result" card appears

**Expected Results:**
```
Model: mv2_xnnpack_fp32.pte
Backend: XNNPACK

⚡ Latency:
  Mean: ~15-30 ms
  Median: ~15-30 ms
  P95: ~20-35 ms
  P99: ~25-40 ms

🚀 Throughput:
  ~35-65 samples/sec

💾 Memory:
  Peak PSS: ~400-600 MB
  Native Heap: ~300-500 MB

📦 Model Size:
  ~56 MB
```

**Check:**
- [ ] No errors displayed
- [ ] All metrics show reasonable values
- [ ] Latency > 0 ms
- [ ] Memory > 0 MB
- [ ] Model size = 56 MB (for FP32 model)

---

## Test 4: Full Comparison 🔥

**Goal:** Compare FP32 vs INT8 models

**Steps:**
1. [ ] Tap "⚡ Full Comparison (FP32 vs INT8)"
2. [ ] Loading indicator appears
3. [ ] Wait for comparison (60-120 seconds)
4. [ ] "⚡ Comparison Report" card appears

**Expected Results:**
```
🍋 Model Comparison
========================================

Baseline:  mv2_xnnpack_fp32.pte
Optimized: mv2_xnnpack_int8_pt2e.pte

⚡ Latency Speedup: 2.0-4.0x faster
🚀 Throughput: +100-300% improvement
💾 Memory Savings: 40-70% reduction
📦 Model Size: 70-80% smaller

----------------------------------------

Detailed Metrics:

FP32 Model:
  Latency: ~25-40 ms
  Memory: ~500-700 MB

INT8 Model:
  Latency: ~8-15 ms
  Memory: ~200-400 MB
```

**Check:**
- [ ] No errors displayed
- [ ] Speedup > 1.5x (INT8 should be faster)
- [ ] Memory reduction > 30%
- [ ] Model size reduction > 60%
- [ ] Both models complete successfully

---

## Test 5: Error Handling 🛡️

**Goal:** App handles errors gracefully

**Test 5a: Missing Model**
1. [ ] Modify code to use non-existent model
2. [ ] Run evaluation
3. [ ] Error message appears in result card
4. [ ] App doesn't crash

**Test 5b: Out of Memory**
1. [ ] Set iterations to very high number (1000+)
2. [ ] Run evaluation
3. [ ] Check if it completes or shows error
4. [ ] App doesn't crash

---

## Test 6: Multiple Runs 🔄

**Goal:** Consistent results across runs

1. [ ] Run "Quick Evaluation" 3 times
2. [ ] Note latency mean for each run
3. [ ] Verify results are similar (within 20% variation)

**Results:**
- Run 1: ______ ms
- Run 2: ______ ms
- Run 3: ______ ms
- Variation: ______ %

---

## Test 7: Different Devices 📱

**Goal:** Works on various devices

Test on:
- [ ] High-end device (Snapdragon 8xx series)
- [ ] Mid-range device (Snapdragon 7xx series)
- [ ] Budget device (Snapdragon 6xx series)

**Expected Behavior:**
- Works on all devices
- Faster devices show better performance
- No crashes on any device

---

## Test 8: Export Functionality 💾

**Goal:** Export works correctly

**Add to LemonDemoActivity:**
```kotlin
// After evaluation
result.exportToJson("${filesDir}/result.json")

// After comparison  
comparison.exportToMarkdown("${filesDir}/comparison.md")
```

**Check:**
1. [ ] JSON file created
2. [ ] JSON is valid (can be parsed)
3. [ ] Markdown file created
4. [ ] Markdown is readable

**View files:**
```bash
adb shell "run-as com.uzi.executorch cat /data/data/com.uzi.executorch/files/result.json"
adb shell "run-as com.uzi.executorch cat /data/data/com.uzi.executorch/files/comparison.md"
```

---

## Test 9: Background Performance 🔋

**Goal:** Check if other apps interfere

1. [ ] Start evaluation
2. [ ] Switch to another app mid-evaluation
3. [ ] Return to Lemon app
4. [ ] Check if evaluation completes correctly

---

## Test 10: Thermal Throttling 🌡️

**Goal:** Check device doesn't overheat

1. [ ] Run "Full Comparison" 5 times in a row
2. [ ] Monitor device temperature
3. [ ] Check if results degrade over time

**Monitor:**
- [ ] Device feels warm but not hot
- [ ] Results remain consistent
- [ ] No thermal throttling warnings

---

## Debugging Commands

### View Logcat

```bash
adb logcat | grep -E "Lemon|ExecuTorch|pytorch"
```

### View Stored Files

```bash
# List files
adb shell "run-as com.uzi.executorch ls /data/data/com.uzi.executorch/files/"

# View JSON result
adb shell "run-as com.uzi.executorch cat /data/data/com.uzi.executorch/files/result.json"
```

### Check Model Files

```bash
adb shell "run-as com.uzi.executorch ls -lh /data/data/com.uzi.executorch/files/*.pte"
```

### Monitor Memory

```bash
adb shell dumpsys meminfo com.uzi.executorch
```

---

## Performance Benchmarks

### Reference Values (Pixel 7 / Snapdragon 8xx)

| Model | Backend | Latency | Throughput | Memory |
|-------|---------|---------|------------|--------|
| FP32 | XNNPACK | 20-30ms | 35-50 samples/s | 500MB |
| INT8 | XNNPACK | 8-12ms | 80-120 samples/s | 250MB |
| FP16 | Vulkan | 10-15ms | 65-100 samples/s | 350MB |

*Your results may vary based on device!*

---

## Known Issues to Check

- [ ] First run may be slower (cold start)
- [ ] Background apps may affect results
- [ ] Battery saver may throttle performance
- [ ] Developer options > "Don't keep activities" causes issues

---

## Success Criteria ✅

**Lemon is working correctly if:**

1. ✅ Quick Evaluation completes without errors
2. ✅ Full Comparison shows INT8 is 1.5-4x faster
3. ✅ Memory measurements are non-zero
4. ✅ Model sizes match file sizes
5. ✅ App doesn't crash during any test
6. ✅ Results are consistent across multiple runs
7. ✅ Export functions create valid files

---

## If Tests Fail

1. **Check `TROUBLESHOOTING.md`** for common issues
2. **View logcat** for error messages
3. **Verify model files** are in assets
4. **Try on different device**
5. **File an issue** with details

---

## After Testing

- [ ] Document results
- [ ] Take screenshots
- [ ] Note device specifications
- [ ] Record benchmark numbers
- [ ] Prepare for paper/publication

---

## Data to Collect for Paper

When tests pass, record:

1. **Device Info:**
   - Model: ____________
   - Android version: ____________
   - Chipset: ____________

2. **FP32 Results:**
   - Latency mean: ______ ms
   - Memory peak: ______ MB
   - Model size: ______ MB

3. **INT8 Results:**
   - Latency mean: ______ ms
   - Memory peak: ______ MB  
   - Model size: ______ MB

4. **Improvements:**
   - Speedup: ______x
   - Memory savings: ______%
   - Size reduction: ______%

---

Made with 🍋 for testing excellence!

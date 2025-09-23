# Build and Test Guide

## ✅ Compilation Issues Fixed

The duplicate class declarations have been resolved:
- Removed duplicate classes from `ClassificationResult.kt`
- All data classes are now in `ModelState.kt`
- ModelRepository properly uses `modelType` parameter

## 🔧 Next Steps

### 1. Build the Project
```bash
./gradlew assembleDebug
```

### 2. Generate Android-Matched Quantized Model
```bash
python android_matched_quantization.py
```

This will create:
- `mobilenet_v2_original_executorch.pte`
- `mobilenet_v2_quantized_executorch.pte` (Android-matched calibration)

### 3. Copy Models to Android
Copy both `.pte` files to:
```
app/src/main/assets/
```

### 4. Test the Enhanced App

**Expected UI Features:**
- "Load Both Models" button
- Single model tests (Random/Image)
- Benchmark comparison buttons (if both models loaded)
- Side-by-side results display

**Expected Results After Fix:**
- Original model: 90%+ confidence
- Quantized model: 90%+ confidence (up from 4%)
- Prediction match: 95%+ agreement
- Performance: 2-3x speedup with quantized model

### 5. Validation Steps

1. **Load Models**: Tap "Load Both Models"
   - Should show "Original: ✅ | Quantized: ✅"

2. **Pick Test Image**: Use your fish image or similar

3. **Run Benchmark**: Tap "⚡ Benchmark Image"
   - Both models should show similar confidence scores
   - Quantized model should be significantly faster

## 🎯 Success Indicators

- **Build**: No compilation errors
- **Loading**: Both models load successfully
- **Confidence**: Both models show 90%+ for correct predictions
- **Speed**: Quantized model 2-3x faster
- **Accuracy**: 95%+ prediction agreement

## 🔧 If Issues Persist

1. Check logs for detailed error messages
2. Verify .pte files are in assets folder
3. Ensure exact preprocessing match between Python and Android
4. Test with multiple images to verify consistency

The enhanced app now provides comprehensive dual-model benchmarking to validate the quantization fix.

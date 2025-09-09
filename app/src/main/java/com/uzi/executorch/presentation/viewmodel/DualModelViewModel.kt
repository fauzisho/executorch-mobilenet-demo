package com.uzi.executorch.presentation.viewmodel

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.uzi.executorch.data.model.*
import com.uzi.executorch.data.repository.DualModelRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel for managing dual model (MobileNet + ViT) operations
 */
class DualModelViewModel(
    private val repository: DualModelRepository
) : ViewModel() {
    
    companion object {
        private const val TAG = "DualModelViewModel"
    }
    
    // Model loading state
    private val _modelLoadState = MutableStateFlow<ModelLoadState>(ModelLoadState.NotLoaded)
    val modelLoadState: StateFlow<ModelLoadState> = _modelLoadState.asStateFlow()
    
    // Inference state
    private val _inferenceState = MutableStateFlow<InferenceState>(InferenceState.Idle)
    val inferenceState: StateFlow<InferenceState> = _inferenceState.asStateFlow()
    
    // UI state
    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()
    
    // Selected image
    private val _selectedImageBitmap = MutableStateFlow<Bitmap?>(null)
    val selectedImageBitmap: StateFlow<Bitmap?> = _selectedImageBitmap.asStateFlow()
    
    /**
     * Load both models
     */
    fun loadModels() {
        viewModelScope.launch {
            try {
                Log.d(TAG, "Starting dual model loading...")
                _modelLoadState.value = ModelLoadState.Loading
                
                val result = repository.loadModels()
                
                if (result.isSuccess) {
                    _modelLoadState.value = ModelLoadState.Loaded
                    Log.d(TAG, "✅ Both models loaded successfully")
                } else {
                    val error = result.exceptionOrNull()?.message ?: "Unknown error"
                    _modelLoadState.value = ModelLoadState.Error(error)
                    Log.e(TAG, "❌ Failed to load models: $error")
                }
                
            } catch (e: Exception) {
                val error = "Failed to load models: ${e.message}"
                _modelLoadState.value = ModelLoadState.Error(error)
                Log.e(TAG, "❌ Exception during model loading: $error", e)
            }
        }
    }
    
    /**
     * Run dual inference with random data
     */
    fun runDualRandomInference() {
        if (!repository.areModelsLoaded()) {
            _inferenceState.value = InferenceState.Error("Models not loaded yet")
            return
        }
        
        viewModelScope.launch {
            try {
                Log.d(TAG, "Starting dual random inference...")
                _inferenceState.value = InferenceState.Processing
                
                val result = repository.runDualRandomInference()
                
                if (result.isSuccess) {
                    val dualResult = result.getOrThrow()
                    _inferenceState.value = InferenceState.DualSuccess(dualResult)
                    Log.d(TAG, "✅ Dual random inference completed successfully")
                } else {
                    val error = result.exceptionOrNull()?.message ?: "Unknown error"
                    _inferenceState.value = InferenceState.Error(error)
                    Log.e(TAG, "❌ Dual random inference failed: $error")
                }
                
            } catch (e: Exception) {
                val error = "Dual random inference failed: ${e.message}"
                _inferenceState.value = InferenceState.Error(error)
                Log.e(TAG, "❌ Exception during dual random inference: $error", e)
            }
        }
    }
    
    /**
     * Run dual inference with image data
     */
    fun runDualImageInference(bitmap: Bitmap) {
        if (!repository.areModelsLoaded()) {
            _inferenceState.value = InferenceState.Error("Models not loaded yet")
            return
        }
        
        viewModelScope.launch {
            try {
                Log.d(TAG, "Starting dual image inference...")
                _inferenceState.value = InferenceState.Processing
                
                val result = repository.runDualImageInference(bitmap)
                
                if (result.isSuccess) {
                    val dualResult = result.getOrThrow()
                    _inferenceState.value = InferenceState.DualSuccess(dualResult)
                    Log.d(TAG, "✅ Dual image inference completed successfully")
                } else {
                    val error = result.exceptionOrNull()?.message ?: "Unknown error"
                    _inferenceState.value = InferenceState.Error(error)
                    Log.e(TAG, "❌ Dual image inference failed: $error")
                }
                
            } catch (e: Exception) {
                val error = "Dual image inference failed: ${e.message}"
                _inferenceState.value = InferenceState.Error(error)
                Log.e(TAG, "❌ Exception during dual image inference: $error", e)
            }
        }
    }
    
    /**
     * Set selected image bitmap
     */
    fun setSelectedImage(bitmap: Bitmap?) {
        _selectedImageBitmap.value = bitmap
        Log.d(TAG, "Selected image set: ${bitmap != null}")
    }
    
    /**
     * Toggle model section minimized state
     */
    fun toggleModelSectionMinimized() {
        _uiState.value = _uiState.value.copy(
            isModelSectionMinimized = !_uiState.value.isModelSectionMinimized
        )
    }
    
    /**
     * Check if models are loaded
     */
    fun areModelsLoaded(): Boolean = repository.areModelsLoaded()
    
    /**
     * Check if currently processing
     */
    fun isProcessing(): Boolean = 
        _modelLoadState.value is ModelLoadState.Loading || 
        _inferenceState.value is InferenceState.Processing
    
    /**
     * Get model loading status summary
     */
    fun getModelStatus(): String {
        return when {
            repository.areModelsLoaded() -> "✅ Both models loaded"
            repository.isMobileNetLoaded() -> "⚠️ Only MobileNet loaded"
            repository.isVitLoaded() -> "⚠️ Only ViT loaded"
            else -> "❌ No models loaded"
        }
    }
}

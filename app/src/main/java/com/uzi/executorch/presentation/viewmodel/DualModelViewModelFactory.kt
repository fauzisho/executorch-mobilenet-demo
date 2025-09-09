package com.uzi.executorch.presentation.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.uzi.executorch.data.repository.DualModelRepository

/**
 * Factory for creating DualModelViewModel with dependencies
 */
class DualModelViewModelFactory(
    private val context: Context
) : ViewModelProvider.Factory {
    
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DualModelViewModel::class.java)) {
            val repository = DualModelRepository(context)
            return DualModelViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}

package com.uzi.executorch.data.model

/**
 * Data class representing results from both MobileNet and ViT models
 */
data class DualClassificationResult(
    val mobileNetResult: ClassificationResult,
    val vitResult: ClassificationResult,
    val totalInferenceTimeMs: Long,
    val inputType: String
) {
    /**
     * Get the faster model result
     */
    fun getFasterResult(): ClassificationResult {
        return if (mobileNetResult.inferenceTimeMs <= vitResult.inferenceTimeMs) {
            mobileNetResult
        } else {
            vitResult
        }
    }
    
    /**
     * Get the slower model result
     */
    fun getSlowerResult(): ClassificationResult {
        return if (mobileNetResult.inferenceTimeMs > vitResult.inferenceTimeMs) {
            mobileNetResult
        } else {
            vitResult
        }
    }
    
    /**
     * Compare top predictions between models
     */
    fun getTopPredictionComparison(): PredictionComparison {
        val mobileNetTop = mobileNetResult.predictions.firstOrNull()
        val vitTop = vitResult.predictions.firstOrNull()
        
        return PredictionComparison(
            mobileNetPrediction = mobileNetTop,
            vitPrediction = vitTop,
            areTopClassesSame = mobileNetTop?.classIndex == vitTop?.classIndex,
            confidenceDifference = if (mobileNetTop != null && vitTop != null) {
                kotlin.math.abs(mobileNetTop.confidence - vitTop.confidence)
            } else 0f
        )
    }
}

/**
 * Comparison of predictions between the two models
 */
data class PredictionComparison(
    val mobileNetPrediction: ClassificationPrediction?,
    val vitPrediction: ClassificationPrediction?,
    val areTopClassesSame: Boolean,
    val confidenceDifference: Float
)

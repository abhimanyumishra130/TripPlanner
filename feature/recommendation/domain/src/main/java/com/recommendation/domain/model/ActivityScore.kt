package com.recommendation.domain.model

enum class RecommendationConfidence {
    HIGH,
    MEDIUM,
    LOW
}

data class ActivityScore(
    val activity: ActivityType,
    val score: Int,
    val confidence: RecommendationConfidence,
    val reasons: List<String>,
    val limitations: List<String> = emptyList()
) {
    init {
        require(score in 0..100) {
            "Activity score must be between 0 and 100"
        }
    }
}

package com.recommendation.domain.scorer

import com.recommendation.domain.model.ActivityScore
import com.recommendation.domain.model.ActivityType
import com.recommendation.domain.model.RecommendationConfidence
import kotlin.math.roundToInt

internal class WeatherScoreBuilder(
    private val activity: ActivityType,
    private val expectedWeight: Int,
    private val limitations: List<String> = emptyList()
) {
    private var weightedScore = 0.0
    private var availableWeight = 0
    private val reasons = mutableListOf<String>()

    fun add(
        score: Int?,
        weight: Int,
        reason: String
    ) {
        require(weight > 0)

        if (score == null) return

        require(score in 0..100)

        weightedScore += score * weight
        availableWeight += weight
        reasons.add(reason)
    }

    fun build(): ActivityScore {
        val score = if (availableWeight == 0) {
            0
        } else {
            (weightedScore / availableWeight).roundToInt()
        }

        val coverage = availableWeight.toDouble() / expectedWeight

        val confidence = when {
            coverage >= 0.8 -> RecommendationConfidence.HIGH
            coverage >= 0.5 -> RecommendationConfidence.MEDIUM
            else -> RecommendationConfidence.LOW
        }

        val finalReasons = reasons.toMutableList()

        if (availableWeight == 0) {
            finalReasons.add("Insufficient weather data to estimate suitability.")
        } else if (coverage < 1.0) {
            finalReasons.add("Some weather information was unavailable.")
        }

        return ActivityScore(
            activity = activity,
            score = score,
            confidence = confidence,
            reasons = finalReasons,
            limitations = limitations
        )
    }
}

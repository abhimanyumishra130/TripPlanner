package com.recommendation.domain.engine

import com.recommendation.domain.model.ActivityScore
import com.recommendation.domain.model.ActivityType
import com.recommendation.domain.model.DailyRecommendation
import com.recommendation.domain.model.DailyWeather
import com.recommendation.domain.scorer.ActivityScorer
import com.recommendation.domain.scorer.IndoorSightseeingScorer
import com.recommendation.domain.scorer.OutdoorSightseeingScorer
import com.recommendation.domain.scorer.SkiingScorer
import com.recommendation.domain.scorer.SurfingScorer

class ActivityRecommendationEngine(
    private val scorers: List<ActivityScorer> = defaultScorers()
) {

    init {
        require(
            scorers.map { it.activityType }.toSet().size == scorers.size
        ) {
            "Each activity must have exactly one scorer."
        }

        require(
            scorers.map { it.activityType }.toSet() ==
                    ActivityType.entries.toSet()
        ) {
            "A scorer must be registered for every activity."
        }
    }

    fun recommend(
        forecasts: List<DailyWeather>
    ): List<DailyRecommendation> {
        return forecasts
            .sortedBy { it.date }
            .map { weather ->
                val scores = scorers
                    .map { scorer -> scorer.score(weather) }
                    .sortedWith(
                        compareByDescending<ActivityScore> { it.score }
                            .thenBy { activityPriority(it.activity) }
                    )

                DailyRecommendation(
                    date = weather.date,
                    weather = weather,
                    activities = scores
                )
            }
    }

    private fun activityPriority(activity: ActivityType): Int {
        return when (activity) {
            ActivityType.OUTDOOR_SIGHTSEEING -> 0
            ActivityType.INDOOR_SIGHTSEEING -> 1
            ActivityType.SKIING -> 2
            ActivityType.SURFING -> 3
        }
    }

    private companion object {
        fun defaultScorers(): List<ActivityScorer> = listOf(
            SkiingScorer(),
            SurfingScorer(),
            OutdoorSightseeingScorer(),
            IndoorSightseeingScorer()
        )
    }
}

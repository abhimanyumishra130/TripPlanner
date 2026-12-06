package com.recommendation.domain.scorer

import com.recommendation.domain.model.ActivityScore
import com.recommendation.domain.model.ActivityType
import com.recommendation.domain.model.DailyWeather

class SurfingScorer : ActivityScorer {

    override val activityType = ActivityType.SURFING

    override fun score(weather: DailyWeather): ActivityScore {
        val builder = WeatherScoreBuilder(
            activity = activityType,
            expectedWeight = 100,
            limitations = listOf(
                "This is a weather-based estimate, not a surf forecast. " +
                        "Wave height, swell period, swell direction and " +
                        "local wind direction are unavailable."
            )
        )

        val windScore = weather.maxWindSpeed?.let {
            when {
                it <= 5 -> 65
                it <= 25 -> 80
                it <= 35 -> 45
                else -> 20
            }
        }

        builder.add(
            windScore,
            weight = 40,
            reason = "Wind speed is considered as a general weather indicator."
        )

        val precipitationScore = weather.precipitation?.let {
            when {
                it <= 1 -> 100
                it <= 5 -> 80
                it <= 15 -> 50
                else -> 20
            }
        }

        builder.add(
            precipitationScore,
            weight = 25,
            reason = "Forecast precipitation has been considered."
        )

        builder.add(
            score = weather.weatherCode?.let(::weatherConditionScore),
            weight = 35,
            reason = "General weather conditions have been considered."
        )

        return builder.build()
    }

    private fun weatherConditionScore(code: Int): Int {
        return when (code) {
            0, 1, 2 -> 100
            3 -> 80
            45, 48 -> 65
            in 51..67 -> 45
            in 71..77 -> 25
            in 80..82 -> 35
            in 85..86 -> 25
            in 95..99 -> 10
            else -> 50
        }
    }
}

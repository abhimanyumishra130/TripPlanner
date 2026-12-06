package com.recommendation.domain.scorer

import com.recommendation.domain.model.ActivityScore
import com.recommendation.domain.model.ActivityType
import com.recommendation.domain.model.DailyWeather

class IndoorSightseeingScorer : ActivityScorer {

    override val activityType = ActivityType.INDOOR_SIGHTSEEING

    override fun score(weather: DailyWeather): ActivityScore {
        val builder = WeatherScoreBuilder(
            activity = activityType,
            expectedWeight = 100
        )

        val precipitationScore = weather.precipitation?.let {
            when {
                it <= 0.5 -> 20
                it <= 2 -> 40
                it <= 5 -> 70
                it <= 10 -> 90
                else -> 100
            }
        }

        builder.add(
            precipitationScore,
            35,
            "Rainfall conditions have been considered."
        )

        builder.add(
            weather.weatherCode?.let(::weatherConditionScore),
            35,
            "General weather conditions have been considered."
        )

        val temperatureScore = if (
            weather.minTemperature != null &&
            weather.maxTemperature != null
        ) {
            when {
                weather.maxTemperature > 35 ||
                        weather.minTemperature < 5 -> 90

                weather.maxTemperature > 30 ||
                        weather.minTemperature < 10 -> 70

                else -> 45
            }
        } else {
            null
        }

        builder.add(
            temperatureScore,
            30,
            "Temperature comfort has been considered."
        )

        return builder.build()
    }

    private fun weatherConditionScore(code: Int): Int {
        return when (code) {
            0 -> 25
            1, 2 -> 35
            3 -> 50
            45, 48 -> 65
            in 51..67 -> 90
            in 71..77 -> 85
            in 80..82 -> 90
            in 85..86 -> 85
            in 95..99 -> 100
            else -> 50
        }
    }
}

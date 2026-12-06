package com.recommendation.domain.scorer

import com.recommendation.domain.model.ActivityScore
import com.recommendation.domain.model.ActivityType
import com.recommendation.domain.model.DailyWeather

class OutdoorSightseeingScorer : ActivityScorer {

    override val activityType = ActivityType.OUTDOOR_SIGHTSEEING

    override fun score(weather: DailyWeather): ActivityScore {
        val builder = WeatherScoreBuilder(
            activity = activityType,
            expectedWeight = 100
        )

        val temperatureScore = weather.maxTemperature?.let {
            when {
                it in 18.0..27.0 -> 100
                it in 12.0..32.0 -> 80
                it in 5.0..38.0 -> 55
                else -> 25
            }
        }

        builder.add(
            temperatureScore,
            25,
            "Daytime temperature has been considered."
        )

        val precipitationScore = weather.precipitation?.let {
            when {
                it <= 0.5 -> 100
                it <= 2 -> 85
                it <= 5 -> 60
                it <= 10 -> 35
                else -> 10
            }
        }

        builder.add(
            precipitationScore,
            25,
            "Expected rainfall has been considered."
        )

        val probabilityScore = weather.precipitationProbability?.let {
            when {
                it <= 10 -> 100
                it <= 30 -> 85
                it <= 50 -> 60
                it <= 70 -> 35
                else -> 15
            }
        }

        builder.add(
            probabilityScore,
            20,
            "Probability of precipitation has been considered."
        )

        val sunshineScore = weather.sunshineDuration?.let {
            when {
                it >= 8 * 3600 -> 100
                it >= 5 * 3600 -> 80
                it >= 2 * 3600 -> 55
                else -> 25
            }
        }

        builder.add(
            sunshineScore,
            20,
            "Available sunshine duration has been considered."
        )

        builder.add(
            weather.weatherCode?.let(::weatherConditionScore),
            10,
            "General weather conditions have been considered."
        )

        return builder.build()
    }

    private fun weatherConditionScore(code: Int): Int {
        return when (code) {
            0 -> 100
            1, 2 -> 90
            3 -> 70
            45, 48 -> 55
            in 51..67 -> 35
            in 71..77 -> 30
            in 80..82 -> 35
            in 85..86 -> 25
            in 95..99 -> 10
            else -> 50
        }
    }
}

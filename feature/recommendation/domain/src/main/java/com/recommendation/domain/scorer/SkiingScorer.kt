package com.recommendation.domain.scorer

import com.recommendation.domain.model.ActivityScore
import com.recommendation.domain.model.ActivityType
import com.recommendation.domain.model.DailyWeather

class SkiingScorer : ActivityScorer {

    override val activityType = ActivityType.SKIING

    override fun score(weather: DailyWeather): ActivityScore {
        val builder = WeatherScoreBuilder(
            activity = activityType,
            expectedWeight = 100,
            limitations = listOf(
                "Snowfall does not confirm existing snowpack, " +
                        "resort opening status or lift accessibility."
            )
        )

        val snowfallScore = weather.snowfall?.let {
            when {
                it >= 10 -> 100
                it >= 5 -> 85
                it >= 1 -> 65
                it > 0 -> 45
                else -> 45
            }
        }

        builder.add(
            score = snowfallScore,
            weight = 45,
            reason = weather.snowfall?.let {
                when {
                    it >= 5 -> "Good fresh snowfall is forecast."
                    it > 0 -> "Some snowfall is forecast."
                    else -> "No fresh snowfall is forecast; existing snow is unknown."
                }
            } ?: ""
        )

        val temperatureScore = weather.maxTemperature?.let {
            when {
                it in -8.0..0.0 -> 100
                it in -15.0..5.0 -> 80
                it in -20.0..10.0 -> 55
                else -> 25
            }
        }

        builder.add(
            score = temperatureScore,
            weight = 25,
            reason = "Temperature conditions have been considered."
        )

        val windScore = weather.maxWindSpeed?.let {
            when {
                it <= 15 -> 100
                it <= 25 -> 75
                it <= 40 -> 45
                else -> 15
            }
        }

        builder.add(
            score = windScore,
            weight = 30,
            reason = "Maximum wind speed has been considered."
        )

        return builder.build()
    }
}

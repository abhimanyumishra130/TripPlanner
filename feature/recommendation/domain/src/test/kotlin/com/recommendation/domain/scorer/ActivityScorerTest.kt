package com.recommendation.domain.scorer

import com.recommendation.domain.model.DailyWeather
import com.recommendation.domain.model.RecommendationConfidence
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ActivityScorerTest {

    private val scorers = listOf(
        SkiingScorer(),
        SurfingScorer(),
        OutdoorSightseeingScorer(),
        IndoorSightseeingScorer()
    )

    private fun weather(
        snowfall: Double? = 10.0,
        minTemperature: Double? = 15.0,
        maxTemperature: Double? = 24.0,
        precipitation: Double? = 0.0,
        precipitationProbability: Int? = 5,
        maxWindSpeed: Double? = 10.0,
        maxWindGusts: Double? = 15.0,
        sunshineDuration: Double? = 8 * 3600.0,
        weatherCode: Int? = 0
    ) = DailyWeather(
        date = LocalDate.of(2026, 12, 6),
        minTemperature = minTemperature,
        maxTemperature = maxTemperature,
        precipitation = precipitation,
        precipitationProbability = precipitationProbability,
        snowfall = snowfall,
        maxWindSpeed = maxWindSpeed,
        maxWindGusts = maxWindGusts,
        sunshineDuration = sunshineDuration,
        weatherCode = weatherCode
    )

    @Test
    fun `every scorer returns a score between zero and one hundred`() {
        val forecast = weather()

        scorers.forEach { scorer ->
            val result = scorer.score(forecast)

            assertTrue(result.score in 0..100)
        }
    }

    @Test
    fun `all scorers return their corresponding activity`() {
        val forecast = weather()

        scorers.forEach { scorer ->
            assertEquals(
                scorer.activityType,
                scorer.score(forecast).activity
            )
        }
    }

    @Test
    fun `missing weather values do not become zero measurements`() {
        val forecast = weather(
            snowfall = null,
            minTemperature = null,
            maxTemperature = null,
            precipitation = null,
            precipitationProbability = null,
            maxWindSpeed = null,
            maxWindGusts = null,
            sunshineDuration = null,
            weatherCode = null
        )

        scorers.forEach { scorer ->
            val result = scorer.score(forecast)

            assertEquals(0, result.score)
            assertEquals(
                RecommendationConfidence.LOW,
                result.confidence
            )
            assertTrue(result.reasons.isNotEmpty())
        }
    }

    @Test
    fun `missing one metric reduces confidence coverage`() {
        val forecast = weather(
            snowfall = null,
            maxTemperature = -3.0,
            maxWindSpeed = 10.0
        )

        val result = SkiingScorer().score(forecast)

        assertEquals(
            RecommendationConfidence.MEDIUM,
            result.confidence
        )
    }

    @Test
    fun `surfing score includes limitation`() {
        val result = SurfingScorer().score(weather())

        assertTrue(result.limitations.isNotEmpty())
    }

    @Test
    fun `skiing score includes limitation`() {
        val result = SkiingScorer().score(weather())

        assertTrue(result.limitations.isNotEmpty())
    }
}

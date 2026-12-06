package com.recommendation.domain.engine

import com.recommendation.domain.model.ActivityType
import com.recommendation.domain.model.DailyWeather
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ActivityRecommendationEngineTest {

    private val engine = ActivityRecommendationEngine()

    private fun weather(date: LocalDate) = DailyWeather(
        date = date,
        minTemperature = 18.0,
        maxTemperature = 25.0,
        precipitation = 0.0,
        precipitationProbability = 5,
        snowfall = 0.0,
        maxWindSpeed = 10.0,
        maxWindGusts = 15.0,
        sunshineDuration = 8 * 3600.0,
        weatherCode = 0
    )

    @Test
    fun `engine generates four activities for every day`() {
        val forecast = listOf(
            weather(LocalDate.of(2026, 12, 6)),
            weather(LocalDate.of(2026, 12, 7))
        )

        val result = engine.recommend(forecast)

        assertEquals(2, result.size)

        result.forEach { day ->
            assertEquals(4, day.activities.size)
            assertEquals(
                ActivityType.entries.toSet(),
                day.activities.map { it.activity }.toSet()
            )
        }
    }

    @Test
    fun `activities are ranked in descending score order`() {
        val result = engine.recommend(
            listOf(weather(LocalDate.of(2026, 12, 6)))
        )

        val scores = result.first().activities.map { it.score }

        assertEquals(scores.sortedDescending(), scores)
    }

    @Test
    fun `forecasts are returned in chronological order`() {
        val forecast = listOf(
            weather(LocalDate.of(2026, 12, 8)),
            weather(LocalDate.of(2026, 12, 6)),
            weather(LocalDate.of(2026, 12, 7))
        )

        val result = engine.recommend(forecast)

        assertEquals(
            listOf(
                LocalDate.of(2026, 12, 6),
                LocalDate.of(2026, 12, 7),
                LocalDate.of(2026, 12, 8)
            ),
            result.map { it.date }
        )
    }

    @Test
    fun `empty forecast returns empty recommendations`() {
        assertTrue(engine.recommend(emptyList()).isEmpty())
    }

    @Test
    fun `every activity has deterministic tie priority`() {
        val result = engine.recommend(
            listOf(weather(LocalDate.of(2026, 12, 6)))
        ).first()

        val tiedActivities = result.activities
            .groupBy { it.score }
            .values
            .filter { it.size > 1 }

        tiedActivities.forEach { group ->
            val priorities = group.map {
                when (it.activity) {
                    ActivityType.OUTDOOR_SIGHTSEEING -> 0
                    ActivityType.INDOOR_SIGHTSEEING -> 1
                    ActivityType.SKIING -> 2
                    ActivityType.SURFING -> 3
                }
            }

            assertEquals(priorities.sorted(), priorities)
        }
    }
}

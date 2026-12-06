package com.recommendation.data.mapper

import com.recommendation.data.remote.dto.DailyForecastDto
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class DailyWeatherMapperTest {

    @Test
    fun `valid API response maps to daily weather`() {
        val dto = DailyForecastDto(
            time = listOf("2026-12-06"),
            maxTemperature = listOf(28.5),
            minTemperature = listOf(20.0),
            precipitation = listOf(2.5),
            precipitationProbability = listOf(40),
            snowfall = listOf(0.0),
            maxWindSpeed = listOf(15.0),
            maxWindGusts = listOf(22.0),
            sunshineDuration = listOf(18000.0),
            weatherCode = listOf(61)
        )

        val result = dto.toDomain()

        assertEquals(1, result.size)

        val weather = result.first()

        assertEquals(LocalDate.of(2026, 12, 6), weather.date)
        assertEquals(28.5, weather.maxTemperature!!, 0.0)
        assertEquals(20.0, weather.minTemperature!!, 0.0)
        assertEquals(2.5, weather.precipitation!!, 0.0)
        assertEquals(40, weather.precipitationProbability)
        assertEquals(0.0, weather.snowfall!!, 0.0)
        assertEquals(15.0, weather.maxWindSpeed!!, 0.0)
        assertEquals(22.0, weather.maxWindGusts!!, 0.0)
        assertEquals(18000.0, weather.sunshineDuration!!, 0.0)
        assertEquals(61, weather.weatherCode)
    }

    @Test
    fun `missing weather values remain null`() {
        val dto = DailyForecastDto(
            time = listOf("2026-12-06"),
            maxTemperature = null,
            minTemperature = null,
            precipitation = null,
            precipitationProbability = null,
            snowfall = null,
            maxWindSpeed = null,
            maxWindGusts = null,
            sunshineDuration = null,
            weatherCode = null
        )

        val result = dto.toDomain().first()

        assertNull(result.maxTemperature)
        assertNull(result.minTemperature)
        assertNull(result.precipitation)
        assertNull(result.precipitationProbability)
        assertNull(result.snowfall)
        assertNull(result.maxWindSpeed)
        assertNull(result.maxWindGusts)
        assertNull(result.sunshineDuration)
        assertNull(result.weatherCode)
    }

    @Test
    fun `short metric array does not crash mapping`() {
        val dto = DailyForecastDto(
            time = listOf("2026-12-06", "2026-12-07"),
            maxTemperature = listOf(28.5),
            minTemperature = listOf(20.0, 21.0)
        )

        val result = dto.toDomain()

        assertEquals(2, result.size)
        assertEquals(28.5, result[0].maxTemperature!!, 0.0)
        assertNull(result[1].maxTemperature)
    }

    @Test
    fun `invalid precipitation probability becomes null`() {
        val dto = DailyForecastDto(
            time = listOf("2026-12-06"),
            precipitationProbability = listOf(150)
        )

        val result = dto.toDomain().first()

        assertNull(result.precipitationProbability)
    }

    @Test
    fun `negative weather measurements become null`() {
        val dto = DailyForecastDto(
            time = listOf("2026-12-06"),
            precipitation = listOf(-2.0),
            snowfall = listOf(-1.0),
            maxWindSpeed = listOf(-10.0)
        )

        val result = dto.toDomain().first()

        assertNull(result.precipitation)
        assertNull(result.snowfall)
        assertNull(result.maxWindSpeed)
    }

    @Test
    fun `invalid date throws an error`() {
        val dto = DailyForecastDto(
            time = listOf("invalid-date")
        )

        assertThrows(IllegalArgumentException::class.java) {
            dto.toDomain()
        }
    }

    @Test
    fun `missing dates throws an error`() {
        val dto = DailyForecastDto(time = null)

        assertThrows(IllegalArgumentException::class.java) {
            dto.toDomain()
        }
    }
}

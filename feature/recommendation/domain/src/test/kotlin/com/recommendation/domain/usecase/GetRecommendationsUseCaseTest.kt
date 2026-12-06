package com.recommendation.domain.usecase

import com.recommendation.domain.engine.ActivityRecommendationEngine
import com.recommendation.domain.model.DailyWeather
import com.recommendation.domain.repo.WeatherRepository
import com.tripplanner.common.result.AppError
import com.tripplanner.common.result.AppResult
import java.time.LocalDate
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class GetRecommendationsUseCaseTest {

    private lateinit var repository: FakeWeatherRepository
    private lateinit var useCase: GetRecommendationsUseCase

    @Before
    fun setup() {
        repository = FakeWeatherRepository()

        useCase = GetRecommendationsUseCase(
            weatherRepository = repository,
            recommendationEngine = ActivityRecommendationEngine()
        )
    }

    @Test
    fun `valid location returns recommendations`() = runTest {
        repository.result = AppResult.Success(
            listOf(weather(LocalDate.of(2026, 12, 6)))
        )

        val result = useCase(
            latitude = 19.0760,
            longitude = 72.8777,
            timezone = "Asia/Kolkata"
        )

        assertTrue(result is AppResult.Success)
        assertEquals(1, (result as AppResult.Success).data.size)
    }

    @Test
    fun `invalid latitude returns invalid input`() = runTest {
        val result = useCase(
            latitude = 100.0,
            longitude = 72.8777,
            timezone = null
        )

        assertEquals(
            AppError.InvalidInput("Invalid latitude."),
            (result as AppResult.Failure).error
        )

        assertEquals(0, repository.callCount)
    }

    @Test
    fun `invalid longitude returns invalid input`() = runTest {
        val result = useCase(
            latitude = 19.0760,
            longitude = -200.0,
            timezone = null
        )

        assertEquals(
            AppError.InvalidInput("Invalid longitude."),
            (result as AppResult.Failure).error
        )

        assertEquals(0, repository.callCount)
    }

    @Test
    fun `repository failure is propagated`() = runTest {
        repository.result = AppResult.Failure(
            AppError.NetworkUnavailable
        )

        val result = useCase(
            latitude = 19.0760,
            longitude = 72.8777,
            timezone = null
        )

        assertEquals(
            AppResult.Failure(AppError.NetworkUnavailable),
            result
        )
    }

    @Test
    fun `only seven forecast days are returned`() = runTest {
        repository.result = AppResult.Success(
            (0..9).map {
                weather(LocalDate.of(2026, 12, 6).plusDays(it.toLong()))
            }
        )

        val result = useCase(
            latitude = 19.0760,
            longitude = 72.8777,
            timezone = "Asia/Kolkata"
        )

        assertEquals(
            7,
            (result as AppResult.Success).data.size
        )
    }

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

    private class FakeWeatherRepository : WeatherRepository {

        var callCount = 0

        var result: AppResult<List<DailyWeather>> =
            AppResult.Success(emptyList())

        override suspend fun getDailyForecast(
            latitude: Double,
            longitude: Double,
            timezone: String?
        ): AppResult<List<DailyWeather>> {
            callCount++
            return result
        }
    }
}

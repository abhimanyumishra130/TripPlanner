package com.recommendation.data.repo

import com.recommendation.data.remote.api.ForecastApi
import com.recommendation.data.remote.dto.DailyForecastDto
import com.recommendation.data.remote.dto.ForecastResponseDto
import com.tripplanner.common.result.AppError
import com.tripplanner.common.result.AppResult
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.SerializationException
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class WeatherRepositoryImplTest {

    private lateinit var api: ForecastApi
    private lateinit var repository: WeatherRepositoryImpl

    @Before
    fun setup() {
        api = mockk()
        repository = WeatherRepositoryImpl(api)
    }

    @Test
    fun `successful response returns mapped forecast`() = runTest {
        coEvery {
            api.getForecast(
                latitude = 19.0760,
                longitude = 72.8777,
                timezone = "Asia/Kolkata"
            )
        } returns ForecastResponseDto(
            daily = DailyForecastDto(
                time = listOf("2026-12-06"),
                maxTemperature = listOf(28.5),
                minTemperature = listOf(20.0),
                precipitation = listOf(0.0),
                precipitationProbability = listOf(5),
                snowfall = listOf(0.0),
                maxWindSpeed = listOf(10.0),
                maxWindGusts = listOf(15.0),
                sunshineDuration = listOf(28800.0),
                weatherCode = listOf(0)
            )
        )

        val result = repository.getDailyForecast(
            latitude = 19.0760,
            longitude = 72.8777,
            timezone = "Asia/Kolkata"
        )

        assertTrue(result is AppResult.Success)
        assertEquals(
            28.5,
            (result as AppResult.Success)
                .data.first().maxTemperature!!,
            0.0
        )
    }

    @Test
    fun `missing timezone uses auto`() = runTest {
        coEvery {
            api.getForecast(
                latitude = 19.0760,
                longitude = 72.8777,
                timezone = "auto"
            )
        } returns ForecastResponseDto(
            daily = DailyForecastDto(
                time = listOf("2026-12-06")
            )
        )

        val result = repository.getDailyForecast(
            latitude = 19.0760,
            longitude = 72.8777,
            timezone = null
        )

        assertTrue(result is AppResult.Success)
    }

    @Test
    fun `missing daily response returns invalid response`() = runTest {
        coEvery {
            api.getForecast(any(), any(), any(), any(), any(), any(), any(), any())
        } returns ForecastResponseDto(daily = null)

        val result = repository.getDailyForecast(
            19.0760,
            72.8777,
            "Asia/Kolkata"
        )

        assertEquals(
            AppResult.Failure(AppError.InvalidResponse),
            result
        )
    }

    @Test
    fun `network exception returns network unavailable`() = runTest {
        coEvery {
            api.getForecast(any(), any(), any(), any(), any(), any(), any(), any())
        } throws IOException()

        val result = repository.getDailyForecast(
            19.0760,
            72.8777,
            null
        )

        assertEquals(
            AppResult.Failure(AppError.NetworkUnavailable),
            result
        )
    }

    @Test
    fun `server error returns service unavailable`() = runTest {
        coEvery {
            api.getForecast(any(), any(), any(), any(), any(), any(), any(), any())
        } throws HttpException(
            Response.error<Any>(
                503,
                "".toResponseBody(null)
            )
        )

        val result = repository.getDailyForecast(
            19.0760,
            72.8777,
            null
        )

        assertEquals(
            AppResult.Failure(AppError.ServiceUnavailable),
            result
        )
    }

    @Test
    fun `rate limit returns service unavailable`() = runTest {
        coEvery {
            api.getForecast(any(), any(), any(), any(), any(), any(), any(), any())
        } throws HttpException(
            Response.error<Any>(
                429,
                "".toResponseBody(null)
            )
        )

        val result = repository.getDailyForecast(
            19.0760,
            72.8777,
            null
        )

        assertEquals(
            AppResult.Failure(AppError.ServiceUnavailable),
            result
        )
    }

    @Test
    fun `serialization exception returns invalid response`() = runTest {
        coEvery {
            api.getForecast(any(), any(), any(), any(), any(), any(), any(), any())
        } throws SerializationException("Invalid response")

        val result = repository.getDailyForecast(
            19.0760,
            72.8777,
            null
        )

        assertEquals(
            AppResult.Failure(AppError.InvalidResponse),
            result
        )
    }

    @Test
    fun `cancellation exception is rethrown`() = runTest {
        coEvery {
            api.getForecast(any(), any(), any(), any(), any(), any(), any(), any())
        } throws CancellationException()

        assertThrows(CancellationException::class.java) {
            kotlinx.coroutines.runBlocking {
                repository.getDailyForecast(
                    19.0760,
                    72.8777,
                    null
                )
            }
        }
    }
}

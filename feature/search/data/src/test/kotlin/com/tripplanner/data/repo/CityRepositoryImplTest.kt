package com.tripplanner.data.repo

import com.tripplanner.common.result.AppError
import com.tripplanner.common.result.AppResult
import com.tripplanner.data.remote.api.GeocodingApi
import com.tripplanner.data.remote.dto.GeocodingResponseDto
import com.tripplanner.data.remote.dto.GeocodingResultDto
import com.tripplanner.domain.model.City
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.SerializationException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import java.io.IOException
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.Response
import kotlin.collections.emptyList

class CityRepositoryImplTest {

    private lateinit var api: GeocodingApi
    private lateinit var repository: CityRepositoryImpl

    @Before
    fun setup() {
        api = mockk()
        repository = CityRepositoryImpl(api)
    }

    @Test
    fun `successful response returns mapped cities`() = runTest {
        coEvery {
            api.searchCities("Mumbai")
        } returns GeocodingResponseDto(
            results = listOf(
                GeocodingResultDto(
                    id = 1L,
                    name = "Mumbai",
                    latitude = 19.0760,
                    longitude = 72.8777,
                    country = "India",
                    countryCode = "IN",
                    adminArea = "Maharashtra",
                    timezone = "Asia/Kolkata"
                )
            )
        )

        val result = repository.searchCities("Mumbai")

        assertTrue(result is AppResult.Success)
        assertEquals(
            "Mumbai",
            (result as AppResult.Success).data.first().name
        )
    }

    @Test
    fun `empty response returns successful empty list`() = runTest {
        coEvery {
            api.searchCities("Unknown")
        } returns GeocodingResponseDto(results = null)

        val result = repository.searchCities("Unknown")

        assertEquals(
            AppResult.Success<List<City>>(emptyList()),
            result
        )
    }

    @Test
    fun `network exception returns network unavailable`() = runTest {
        coEvery {
            api.searchCities(any())
        } throws IOException()

        val result = repository.searchCities("Mumbai")

        assertEquals(
            AppResult.Failure(AppError.NetworkUnavailable),
            result
        )
    }

    @Test
    fun `server exception returns service unavailable`() = runTest {
        coEvery {
            api.searchCities(any())
        } throws HttpException(
            Response.error<Any>(
                503,
                "".toResponseBody(null)
            )
        )

        val result = repository.searchCities("Mumbai")

        assertEquals(
            AppResult.Failure(AppError.ServiceUnavailable),
            result
        )
    }

    @Test
    fun `serialization exception returns invalid response`() = runTest {
        coEvery {
            api.searchCities(any())
        } throws SerializationException("Invalid JSON")

        val result = repository.searchCities("Mumbai")

        assertEquals(
            AppResult.Failure(AppError.InvalidResponse),
            result
        )
    }
}

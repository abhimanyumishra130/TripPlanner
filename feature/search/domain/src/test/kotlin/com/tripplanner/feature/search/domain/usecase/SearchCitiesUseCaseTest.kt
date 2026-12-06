package com.tripplanner.feature.search.domain.usecase

import com.tripplanner.common.result.AppError
import com.tripplanner.common.result.AppResult
import com.tripplanner.domain.model.City
import com.tripplanner.domain.repo.CityRepository
import com.tripplanner.domain.usecase.SearchCitiesUseCase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchCitiesUseCaseTest {

    private class FakeCityRepository : CityRepository {

        var receivedQuery: String? = null

        var result: AppResult<List<City>> =
            AppResult.Success(emptyList())

        override suspend fun searchCities(
            query: String
        ): AppResult<List<City>> {
            receivedQuery = query
            return result
        }
    }

    private val repository = FakeCityRepository()
    private val useCase = SearchCitiesUseCase(repository)

    @Test
    fun `valid query should be passed to repository`() = runTest {
        val result = useCase("Mumbai")

        assertEquals("Mumbai", repository.receivedQuery)
        assertTrue(result is AppResult.Success)
    }

    @Test
    fun `query should be trimmed before searching`() = runTest {
        useCase("  Mumbai  ")

        assertEquals("Mumbai", repository.receivedQuery)
    }

    @Test
    fun `query shorter than two characters should return invalid input`() =
        runTest {
            val result = useCase("M")

            assertTrue(result is AppResult.Failure)
            assertEquals(
                AppError.InvalidInput(
                    "Enter at least 2 characters to search."
                ),
                (result as AppResult.Failure).error
            )
            assertEquals(null, repository.receivedQuery)
        }

    @Test
    fun `blank query should return invalid input`() = runTest {
        val result = useCase("   ")

        assertTrue(result is AppResult.Failure)
        assertEquals(null, repository.receivedQuery)
    }

    @Test
    fun `empty repository result should remain successful`() = runTest {
        repository.result = AppResult.Success(emptyList())

        val result = useCase("UnknownCity")

        assertTrue(result is AppResult.Success)
        assertTrue((result as AppResult.Success).data.isEmpty())
    }

    @Test
    fun `repository failure should be propagated`() = runTest {
        repository.result = AppResult.Failure(
            AppError.NetworkUnavailable
        )

        val result = useCase("Mumbai")

        assertEquals(
            AppResult.Failure(AppError.NetworkUnavailable),
            result
        )
    }
}

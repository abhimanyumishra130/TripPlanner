package com.tripplanner.ui.viewmodel

import com.tripplanner.common.result.AppResult
import com.tripplanner.domain.model.City
import com.tripplanner.domain.repo.CityRepository
import com.tripplanner.domain.usecase.SearchCitiesUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private lateinit var repository: CityRepository
    private lateinit var viewModel: SearchViewModel

    private val mumbai = City(
        id = 1L,
        name = "Mumbai",
        country = "India",
        countryCode = "IN",
        adminArea = "Maharashtra",
        latitude = 19.0760,
        longitude = 72.8777,
        timezone = "Asia/Kolkata"
    )

    @Before
    fun setup() {
        Dispatchers.setMain(dispatcher)

        repository = mockk()

        viewModel = SearchViewModel(
            SearchCitiesUseCase(repository)
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `query change triggers search after debounce`() = runTest(dispatcher) {
        coEvery {
            repository.searchCities("Mumbai")
        } returns AppResult.Success(listOf(mumbai))

        viewModel.onQueryChanged("Mumbai")

        advanceTimeBy(399)
        runCurrent()

        coVerify(exactly = 0) {
            repository.searchCities(any())
        }

        advanceTimeBy(1)
        runCurrent()

        coVerify(exactly = 1) {
            repository.searchCities("Mumbai")
        }

        assertTrue(viewModel.uiState.value is SearchUiState.Success)
    }

    @Test
    fun `blank query does not trigger repository`() = runTest(dispatcher) {
        viewModel.onQueryChanged(" ")

        advanceTimeBy(500)
        runCurrent()

        coVerify(exactly = 0) {
            repository.searchCities(any())
        }

        assertEquals(
            SearchUiState.Idle,
            viewModel.uiState.value
        )
    }

    @Test
    fun `empty search response produces empty state`() = runTest(dispatcher) {
        coEvery {
            repository.searchCities("Unknown")
        } returns AppResult.Success(emptyList())

        viewModel.onQueryChanged("Unknown")

        advanceTimeBy(400)
        runCurrent()

        assertTrue(viewModel.uiState.value is SearchUiState.Empty)
    }
}

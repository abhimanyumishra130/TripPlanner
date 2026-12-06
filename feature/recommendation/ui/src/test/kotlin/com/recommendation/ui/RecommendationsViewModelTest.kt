package com.recommendation.ui

import com.recommendation.domain.usecase.GetRecommendationsUseCase
import com.recommendation.ui.model.SelectedCity
import com.recommendation.ui.viewmodel.RecommendationsUiState
import com.recommendation.ui.viewmodel.RecommendationsViewModel
import com.tripplanner.common.result.AppError
import com.tripplanner.common.result.AppResult
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class RecommendationsViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private lateinit var useCase: GetRecommendationsUseCase
    private lateinit var viewModel: RecommendationsViewModel

    private val city = SelectedCity(
        name = "Mumbai",
        country = "India",
        latitude = 19.0760,
        longitude = 72.8777,
        timezone = "Asia/Kolkata"
    )

    @Before
    fun setup() {
        Dispatchers.setMain(dispatcher)
        useCase = mockk()
        viewModel = RecommendationsViewModel(useCase)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `network failure should show error state`() = runTest(dispatcher) {
        coEvery {
            useCase(
                latitude = city.latitude,
                longitude = city.longitude,
                timezone = city.timezone
            )
        } returns AppResult.Failure(AppError.NetworkUnavailable)

        viewModel.loadRecommendations(city)
        advanceUntilIdle()

        val state = viewModel.uiState.value

        assertTrue(state is RecommendationsUiState.Error)
        assertEquals(
            "Please check your internet connection.",
            (state as RecommendationsUiState.Error).message
        )
    }

    @Test
    fun `retry should execute request again`() = runTest(dispatcher) {
        coEvery {
            useCase(
                latitude = city.latitude,
                longitude = city.longitude,
                timezone = city.timezone
            )
        } returns AppResult.Failure(AppError.NetworkUnavailable)

        viewModel.loadRecommendations(city)
        advanceUntilIdle()

        viewModel.retry()
        advanceUntilIdle()

        io.mockk.coVerify(exactly = 2) {
            useCase(
                latitude = city.latitude,
                longitude = city.longitude,
                timezone = city.timezone
            )
        }
    }
}
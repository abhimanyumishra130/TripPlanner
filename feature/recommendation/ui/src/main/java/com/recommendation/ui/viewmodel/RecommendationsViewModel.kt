package com.recommendation.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.recommendation.domain.usecase.GetRecommendationsUseCase
import com.recommendation.ui.model.SelectedCity
import com.tripplanner.common.result.AppError
import com.tripplanner.common.result.AppResult
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class RecommendationsViewModel @Inject constructor(
    private val getRecommendationsUseCase: GetRecommendationsUseCase
) : ViewModel() {

    private val _uiState =
        MutableStateFlow<RecommendationsUiState>(RecommendationsUiState.Idle)

    val uiState: StateFlow<RecommendationsUiState> =
        _uiState.asStateFlow()

    private var selectedCity: SelectedCity? = null
    private var requestJob: Job? = null

    fun loadRecommendations(city: SelectedCity) {
        selectedCity = city
        fetchRecommendations(city)
    }

    fun retry() {
        val city = selectedCity ?: return
        fetchRecommendations(city)
    }

    private fun fetchRecommendations(city: SelectedCity) {
        requestJob?.cancel()

        _uiState.value = RecommendationsUiState.Loading(city)

        requestJob = viewModelScope.launch {
            when (
                val result = getRecommendationsUseCase(
                    latitude = city.latitude,
                    longitude = city.longitude,
                    timezone = city.timezone
                )
            ) {
                is AppResult.Success -> {
                    val recommendations = result.data

                    if (recommendations.isEmpty()) {
                        _uiState.value = RecommendationsUiState.Empty(city)
                    } else {
                        _uiState.value = RecommendationsUiState.Success(
                            city = city,
                            recommendations = recommendations,
                            selectedDate = recommendations.first().date
                        )
                    }
                }

                is AppResult.Failure -> {
                    _uiState.value = RecommendationsUiState.Error(
                        city = city,
                        message = result.error.toUserMessage()
                    )
                }
            }
        }
    }

    fun selectDate(date: java.time.LocalDate) {
        val currentState = _uiState.value

        if (currentState !is RecommendationsUiState.Success) return

        if (currentState.recommendations.none { it.date == date }) return

        _uiState.value = currentState.copy(selectedDate = date)
    }

    private fun AppError.toUserMessage(): String {
        return when (this) {
            AppError.NetworkUnavailable ->
                "Please check your internet connection."

            AppError.ServiceUnavailable ->
                "Weather information is temporarily unavailable. Please try again."

            AppError.InvalidResponse ->
                "We couldn't process the weather information."

            is AppError.InvalidInput ->
                message

            is AppError.Unknown ->
                "Something went wrong. Please try again."
        }
    }

    override fun onCleared() {
        requestJob?.cancel()
        super.onCleared()
    }
}
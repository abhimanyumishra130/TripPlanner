package com.recommendation.ui.viewmodel

import com.recommendation.domain.model.DailyRecommendation
import com.recommendation.ui.model.SelectedCity
import java.time.LocalDate

sealed interface RecommendationsUiState {

    data object Idle : RecommendationsUiState

    data class Loading(
        val city: SelectedCity
    ) : RecommendationsUiState

    data class Success(
        val city: SelectedCity,
        val recommendations: List<DailyRecommendation>,
        val selectedDate: LocalDate
    ) : RecommendationsUiState

    data class Empty(
        val city: SelectedCity
    ) : RecommendationsUiState

    data class Error(
        val city: SelectedCity,
        val message: String
    ) : RecommendationsUiState
}
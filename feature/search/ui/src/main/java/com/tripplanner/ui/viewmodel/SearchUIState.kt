package com.tripplanner.ui.viewmodel

import com.tripplanner.domain.model.City

sealed interface SearchUiState {

    data object Idle : SearchUiState

    data class Loading(
        val query: String
    ) : SearchUiState

    data class Success(
        val query: String,
        val cities: List<City>
    ) : SearchUiState

    data class Empty(
        val query: String
    ) : SearchUiState

    data class Error(
        val query: String,
        val message: String
    ) : SearchUiState
}

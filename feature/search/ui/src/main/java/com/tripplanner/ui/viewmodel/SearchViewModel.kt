package com.tripplanner.ui.viewmodel


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tripplanner.common.result.AppError
import com.tripplanner.common.result.AppResult
import com.tripplanner.domain.usecase.SearchCitiesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.tripplanner.ui.viewmodel.SearchUiState.Idle
import com.tripplanner.ui.viewmodel.SearchUiState.Loading
import com.tripplanner.ui.viewmodel.SearchUiState.Empty
import com.tripplanner.ui.viewmodel.SearchUiState.Success
import com.tripplanner.ui.viewmodel.SearchUiState.Error

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchCitiesUseCase: SearchCitiesUseCase
) : ViewModel() {

    private val _query =
        kotlinx.coroutines.flow.MutableStateFlow("")

    val query: kotlinx.coroutines.flow.StateFlow<String> = _query

    private val _uiState =
        kotlinx.coroutines.flow.MutableStateFlow<SearchUiState>(Idle)

    val uiState: kotlinx.coroutines.flow.StateFlow<SearchUiState> =
        _uiState

    private var searchJob: Job? = null
    private var currentQuery: String = ""

    fun onQueryChanged(query: String) {
        _query.value = query
        currentQuery = query

        searchJob?.cancel()

        if (query.isBlank()) {
            _uiState.value = Idle
            return
        }

        if (query.trim().length < MIN_QUERY_LENGTH) {
            _uiState.value = Idle
            return
        }

        _uiState.value = Loading(query)

        searchJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE_MILLIS)
            executeSearch(query)
        }
    }

    fun retry() {
        if (currentQuery.trim().length < MIN_QUERY_LENGTH) return

        searchJob?.cancel()

        _uiState.value = Loading(currentQuery)

        searchJob = viewModelScope.launch {
            executeSearch(currentQuery)
        }
    }

    private suspend fun executeSearch(query: String) {
        when (val result = searchCitiesUseCase(query)) {
            is AppResult.Success -> {
                _uiState.value = if (result.data.isEmpty()) {
                    Empty(query)
                } else {
                    Success(query, result.data)
                }
            }

            is AppResult.Failure -> {
                _uiState.value = Error(
                    query = query,
                    message = result.error.toUserMessage()
                )
            }
        }
    }

    private fun AppError.toUserMessage(): String {
        return when (this) {
            AppError.NetworkUnavailable ->
                "Please check your internet connection."

            AppError.ServiceUnavailable ->
                "City search is temporarily unavailable. Try again."

            AppError.InvalidResponse ->
                "We couldn't read the city search response."

            is AppError.InvalidInput ->
                message

            is AppError.Unknown ->
                "Something went wrong. Please try again."
        }
    }

    private companion object {
        const val MIN_QUERY_LENGTH = 2
        const val SEARCH_DEBOUNCE_MILLIS = 400L
    }
}

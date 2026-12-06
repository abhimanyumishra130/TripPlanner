package com.recommendation.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.recommendation.domain.model.DailyRecommendation
import com.recommendation.ui.viewmodel.RecommendationsUiState
import java.time.format.DateTimeFormatter

@Composable
fun RecommendationsContent(
    state: RecommendationsUiState,
    onDateSelected: (java.time.LocalDate) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (state) {
        RecommendationsUiState.Idle -> Unit

        is RecommendationsUiState.Loading -> {
            LoadingContent(modifier)
        }

        is RecommendationsUiState.Empty -> {
            MessageContent(
                title = "No forecast available",
                description = "We couldn't find daily forecast information for ${state.city.name}.",
                modifier = modifier
            )
        }

        is RecommendationsUiState.Error -> {
            MessageContent(
                title = "Unable to load recommendations",
                description = state.message,
                actionLabel = "Retry",
                onAction = onRetry,
                modifier = modifier
            )
        }

        is RecommendationsUiState.Success -> {
            SuccessContent(
                recommendations = state.recommendations,
                selectedDate = state.selectedDate,
                onDateSelected = onDateSelected,
                modifier = modifier
            )
        }
    }
}

@Composable
private fun SuccessContent(
    recommendations: List<DailyRecommendation>,
    selectedDate: java.time.LocalDate,
    onDateSelected: (java.time.LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedRecommendation = recommendations.firstOrNull {
        it.date == selectedDate
    } ?: recommendations.firstOrNull()

    if (selectedRecommendation == null) {
        MessageContent(
            title = "No recommendations",
            description = "There is no forecast data to display.",
            modifier = modifier
        )
        return
    }

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        DaySelector(
            recommendations = recommendations,
            selectedDate = selectedDate,
            onDateSelected = onDateSelected
        )

        Text(
            text = selectedRecommendation.date.format(
                DateTimeFormatter.ofPattern("EEEE, dd MMMM")
            ),
            style = MaterialTheme.typography.titleLarge
        )

        WeatherSummaryCard(
            weather = selectedRecommendation.weather
        )

        Text(
            text = "Recommended activities",
            style = MaterialTheme.typography.titleMedium
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            itemsIndexed(
                items = selectedRecommendation.activities,
                key = { _, item -> item.activity.name }
            ) { index, activity ->
                ActivityRecommendationCard(
                    activityScore = activity,
                    rank = index + 1
                )
            }
        }
    }
}

@Composable
private fun LoadingContent(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator()

        Text(
            text = "Finding the best activities...",
            modifier = Modifier.padding(top = 16.dp),
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun MessageContent(
    title: String,
    description: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge
        )

        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium
        )

        if (actionLabel != null && onAction != null) {
            TextButton(onClick = onAction) {
                Text(actionLabel)
            }
        }
    }
}
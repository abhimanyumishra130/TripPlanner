package com.recommendation.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.recommendation.domain.model.DailyWeather

@Composable
fun WeatherSummaryCard(
    weather: DailyWeather,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Weather overview",
                style = MaterialTheme.typography.titleMedium
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                WeatherMetric(
                    label = "Temperature",
                    value = formatTemperature(
                        weather.minTemperature,
                        weather.maxTemperature
                    )
                )

                WeatherMetric(
                    label = "Rain",
                    value = weather.precipitation?.let { "$it mm" } ?: "N/A"
                )

                WeatherMetric(
                    label = "Wind",
                    value = weather.maxWindSpeed?.let { "$it km/h" } ?: "N/A"
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                WeatherMetric(
                    label = "Snowfall",
                    value = weather.snowfall?.let { "$it cm" } ?: "N/A"
                )

                WeatherMetric(
                    label = "Rain chance",
                    value = weather.precipitationProbability?.let { "$it%" } ?: "N/A"
                )

                WeatherMetric(
                    label = "Sunshine",
                    value = weather.sunshineDuration?.let {
                        "${(it / 3600).toInt()} hrs"
                    } ?: "N/A"
                )
            }
        }
    }
}

@Composable
private fun WeatherMetric(
    label: String,
    value: String
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

private fun formatTemperature(
    minimum: Double?,
    maximum: Double?
): String {
    if (minimum == null && maximum == null) return "N/A"

    val minText = minimum?.let { "${it.toInt()}°" } ?: "N/A"
    val maxText = maximum?.let { "${it.toInt()}°" } ?: "N/A"

    return "$minText / $maxText"
}
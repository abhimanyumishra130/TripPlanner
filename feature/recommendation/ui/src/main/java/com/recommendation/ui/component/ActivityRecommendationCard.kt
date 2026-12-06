package com.recommendation.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.recommendation.domain.model.ActivityScore
import com.recommendation.domain.model.ActivityType
import com.recommendation.domain.model.RecommendationConfidence

@Composable
fun ActivityRecommendationCard(
    activityScore: ActivityScore,
    rank: Int,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "#$rank  ${activityScore.activity.displayName}",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(
                        text = "Confidence: ${
                            activityScore.confidence.name.lowercase()
                                .replaceFirstChar { it.uppercase() }
                        }"
                    )
                }

                Text(
                    text = "${activityScore.score}/100",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            LinearProgressIndicator(
                progress = { activityScore.score / 100f },
                modifier = Modifier.fillMaxWidth()
            )

            if (activityScore.reasons.isNotEmpty()) {
                Text(
                    text = "Why this activity?",
                    style = MaterialTheme.typography.labelLarge
                )

                activityScore.reasons.forEach { reason ->
                    Text(
                        text = "• $reason",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            if (activityScore.limitations.isNotEmpty()) {
                Text(
                    text = "Things to consider",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.error
                )

                activityScore.limitations.forEach { limitation ->
                    Text(
                        text = "• $limitation",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

private val ActivityType.displayName: String
    get() = when (this) {
        ActivityType.SKIING -> "Skiing"
        ActivityType.SURFING -> "Surfing"
        ActivityType.OUTDOOR_SIGHTSEEING -> "Outdoor sightseeing"
        ActivityType.INDOOR_SIGHTSEEING -> "Indoor sightseeing"
    }

private val RecommendationConfidence.displayName: String
    get() = name.lowercase()
        .replaceFirstChar { it.uppercase() }
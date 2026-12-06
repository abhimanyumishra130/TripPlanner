package com.recommendation.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ForecastResponseDto(
    @SerialName("daily")
    val daily: DailyForecastDto? = null
)

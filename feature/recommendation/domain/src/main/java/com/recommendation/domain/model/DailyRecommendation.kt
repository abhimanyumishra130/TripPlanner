package com.recommendation.domain.model

import java.time.LocalDate

data class DailyRecommendation(
    val date: LocalDate,
    val weather: DailyWeather,
    val activities: List<ActivityScore>
)

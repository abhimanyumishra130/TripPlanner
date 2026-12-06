package com.recommendation.domain.model

import java.time.LocalDate

data class DailyWeather(
    val date: LocalDate,
    val minTemperature: Double?,
    val maxTemperature: Double?,
    val precipitation: Double?,
    val precipitationProbability: Int?,
    val snowfall: Double?,
    val maxWindSpeed: Double?,
    val maxWindGusts: Double?,
    val sunshineDuration: Double?,
    val weatherCode: Int?
)

package com.recommendation.domain.repo

import com.recommendation.domain.model.DailyWeather
import com.tripplanner.common.result.AppResult

interface WeatherRepository {

    suspend fun getDailyForecast(
        latitude: Double,
        longitude: Double,
        timezone: String?
    ): AppResult<List<DailyWeather>>
}

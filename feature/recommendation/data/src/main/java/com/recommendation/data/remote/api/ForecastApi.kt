package com.recommendation.data.remote.api

import com.recommendation.data.remote.dto.ForecastResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

 interface ForecastApi {

    @GET(ForecastConstants.FORECAST_ENDPOINT)
    suspend fun getForecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,

        @Query("daily") daily: String =
            ForecastConstants.DAILY_VARIABLES.joinToString(","),

        @Query("forecast_days") forecastDays: Int =
            ForecastConstants.FORECAST_DAYS,

        @Query("timezone") timezone: String = "auto",

        @Query("temperature_unit") temperatureUnit: String =
            ForecastConstants.TEMPERATURE_UNIT,

        @Query("wind_speed_unit") windSpeedUnit: String =
            ForecastConstants.WIND_SPEED_UNIT,

        @Query("precipitation_unit") precipitationUnit: String =
            ForecastConstants.PRECIPITATION_UNIT
    ): ForecastResponseDto
}

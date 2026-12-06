package com.recommendation.data.remote.api

internal object ForecastConstants {

    const val BASE_URL = "https://api.open-meteo.com/"

    const val FORECAST_ENDPOINT = "v1/forecast"

    const val FORECAST_DAYS = 7

    const val TEMPERATURE_UNIT = "celsius"
    const val WIND_SPEED_UNIT = "kmh"
    const val PRECIPITATION_UNIT = "mm"

    val DAILY_VARIABLES = listOf(
        "weather_code",
        "temperature_2m_max",
        "temperature_2m_min",
        "precipitation_sum",
        "precipitation_probability_max",
        "snowfall_sum",
        "wind_speed_10m_max",
        "wind_gusts_10m_max",
        "sunshine_duration"
    )
}

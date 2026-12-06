package com.recommendation.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DailyForecastDto(

    @SerialName("time")
    val time: List<String>? = null,

    @SerialName("temperature_2m_max")
    val maxTemperature: List<Double?>? = null,

    @SerialName("temperature_2m_min")
    val minTemperature: List<Double?>? = null,

    @SerialName("precipitation_sum")
    val precipitation: List<Double?>? = null,

    @SerialName("precipitation_probability_max")
    val precipitationProbability: List<Int?>? = null,

    @SerialName("snowfall_sum")
    val snowfall: List<Double?>? = null,

    @SerialName("wind_speed_10m_max")
    val maxWindSpeed: List<Double?>? = null,

    @SerialName("wind_gusts_10m_max")
    val maxWindGusts: List<Double?>? = null,

    @SerialName("sunshine_duration")
    val sunshineDuration: List<Double?>? = null,

    @SerialName("weather_code")
    val weatherCode: List<Int?>? = null
)

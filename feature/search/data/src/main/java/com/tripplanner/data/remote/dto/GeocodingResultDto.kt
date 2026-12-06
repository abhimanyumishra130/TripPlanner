package com.tripplanner.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GeocodingResultDto(
    @SerialName("id")
    val id: Long,

    @SerialName("name")
    val name: String,

    @SerialName("latitude")
    val latitude: Double,

    @SerialName("longitude")
    val longitude: Double,

    @SerialName("country")
    val country: String? = null,

    @SerialName("country_code")
    val countryCode: String? = null,

    @SerialName("admin1")
    val adminArea: String? = null,

    @SerialName("timezone")
    val timezone: String? = null
)

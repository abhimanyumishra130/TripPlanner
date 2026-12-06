package com.tripplanner.domain.model

data class City(
    val id: Long,
    val name: String,
    val country: String?,
    val countryCode: String?,
    val adminArea: String?,
    val latitude: Double,
    val longitude: Double,
    val timezone: String?
)

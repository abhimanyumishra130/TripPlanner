package com.recommendation.ui.model

data class SelectedCity(
    val name: String,
    val country: String?,
    val latitude: Double,
    val longitude: Double,
    val timezone: String?
) {
    val displayName: String
        get() = listOfNotNull(name, country)
            .joinToString(", ")
}
package com.tripplanner.data.mapper

import com.tripplanner.data.remote.dto.GeocodingResultDto
import com.tripplanner.domain.model.City

internal fun GeocodingResultDto.toDomainOrNull(): City? {
    if (name.isBlank()) return null

    if (latitude !in -90.0..90.0) return null
    if (longitude !in -180.0..180.0) return null

    return City(
        id = id,
        name = name,
        country = country,
        countryCode = countryCode,
        adminArea = adminArea,
        latitude = latitude,
        longitude = longitude,
        timezone = timezone
    )
}

internal fun List<GeocodingResultDto>.toDomain(): List<City> {
    return mapNotNull { it.toDomainOrNull() }
}

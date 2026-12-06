package com.tripplanner.data.mapper

import com.tripplanner.data.remote.dto.GeocodingResultDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CityMapperTest {

    @Test
    fun `valid DTO maps to domain city`() {
        val dto = GeocodingResultDto(
            id = 123L,
            name = "Mumbai",
            latitude = 19.0760,
            longitude = 72.8777,
            country = "India",
            countryCode = "IN",
            adminArea = "Maharashtra",
            timezone = "Asia/Kolkata"
        )

        val city = dto.toDomainOrNull()

        assertEquals("Mumbai", city?.name)
        assertEquals("India", city?.country)
        assertEquals("IN", city?.countryCode)
        assertEquals("Maharashtra", city?.adminArea)
        assertEquals("Asia/Kolkata", city?.timezone)
    }

    @Test
    fun `blank city name is rejected`() {
        val dto = GeocodingResultDto(
            id = 123L,
            name = " ",
            latitude = 19.0760,
            longitude = 72.8777
        )

        assertNull(dto.toDomainOrNull())
    }

    @Test
    fun `invalid latitude is rejected`() {
        val dto = GeocodingResultDto(
            id = 123L,
            name = "Mumbai",
            latitude = 100.0,
            longitude = 72.8777
        )

        assertNull(dto.toDomainOrNull())
    }

    @Test
    fun `invalid longitude is rejected`() {
        val dto = GeocodingResultDto(
            id = 123L,
            name = "Mumbai",
            latitude = 19.0760,
            longitude = 200.0
        )

        assertNull(dto.toDomainOrNull())
    }

    @Test
    fun `optional values can be null`() {
        val dto = GeocodingResultDto(
            id = 123L,
            name = "Mumbai",
            latitude = 19.0760,
            longitude = 72.8777
        )

        val city = dto.toDomainOrNull()

        assertEquals(null, city?.country)
        assertEquals(null, city?.timezone)
    }
}

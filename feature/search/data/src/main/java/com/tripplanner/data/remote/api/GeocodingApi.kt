package com.tripplanner.data.remote.api

import com.tripplanner.data.remote.dto.GeocodingResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

interface GeocodingApi {

    @GET(GeocodingConstants.SEARCH_ENDPOINT)
    suspend fun searchCities(
        @Query("name") query: String,
        @Query("count") count: Int = GeocodingConstants.DEFAULT_RESULT_COUNT,
        @Query("language") language: String = GeocodingConstants.LANGUAGE,
        @Query("format") format: String = "json"
    ): GeocodingResponseDto
}

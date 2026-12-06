package com.tripplanner.domain.repo


import com.tripplanner.common.result.AppResult
import com.tripplanner.domain.model.City

interface CityRepository {

    suspend fun searchCities(
        query: String
    ): AppResult<List<City>>
}

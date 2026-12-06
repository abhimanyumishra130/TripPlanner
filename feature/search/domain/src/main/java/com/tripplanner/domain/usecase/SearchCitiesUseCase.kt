package com.tripplanner.domain.usecase

import com.tripplanner.common.result.AppError
import com.tripplanner.common.result.AppResult
import com.tripplanner.domain.model.City
import com.tripplanner.domain.repo.CityRepository

class SearchCitiesUseCase(
    private val cityRepository: CityRepository
) {

    suspend operator fun invoke(
        query: String
    ): AppResult<List<City>> {

        val normalizedQuery = query.trim()

        if (normalizedQuery.length < MIN_QUERY_LENGTH) {
            return AppResult.Failure(
                AppError.InvalidInput(
                    message = "Enter at least 2 characters to search."
                )
            )
        }

        return cityRepository.searchCities(normalizedQuery)
    }

    private companion object {
        const val MIN_QUERY_LENGTH = 2
    }
}

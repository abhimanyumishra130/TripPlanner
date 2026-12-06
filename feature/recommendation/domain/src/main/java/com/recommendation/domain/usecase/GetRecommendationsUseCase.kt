package com.recommendation.domain.usecase

import com.recommendation.domain.engine.ActivityRecommendationEngine
import com.recommendation.domain.model.DailyRecommendation
import com.recommendation.domain.repo.WeatherRepository
import com.tripplanner.common.result.AppError
import com.tripplanner.common.result.AppResult

class GetRecommendationsUseCase(
    private val weatherRepository: WeatherRepository,
    private val recommendationEngine: ActivityRecommendationEngine
) {

    suspend operator fun invoke(
        latitude: Double,
        longitude: Double,
        timezone: String?
    ): AppResult<List<DailyRecommendation>> {

        if (latitude !in -90.0..90.0) {
            return AppResult.Failure(
                AppError.InvalidInput("Invalid latitude.")
            )
        }

        if (longitude !in -180.0..180.0) {
            return AppResult.Failure(
                AppError.InvalidInput("Invalid longitude.")
            )
        }

        return when (
            val result = weatherRepository.getDailyForecast(
                latitude = latitude,
                longitude = longitude,
                timezone = timezone
            )
        ) {
            is AppResult.Failure -> result

            is AppResult.Success -> {
                val recommendations = recommendationEngine
                    .recommend(result.data)
                    .take(7)

                AppResult.Success(recommendations)
            }
        }
    }
}

package com.recommendation.ui.di

import com.recommendation.domain.engine.ActivityRecommendationEngine
import com.recommendation.domain.repo.WeatherRepository
import com.recommendation.domain.scorer.IndoorSightseeingScorer
import com.recommendation.domain.scorer.OutdoorSightseeingScorer
import com.recommendation.domain.scorer.SkiingScorer
import com.recommendation.domain.scorer.SurfingScorer
import com.recommendation.domain.usecase.GetRecommendationsUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent

@Module
@InstallIn(ViewModelComponent::class)
object RecommendationsUiModule {

    @Provides
    fun provideActivityRecommendationEngine(): ActivityRecommendationEngine {
        return ActivityRecommendationEngine(
            scorers = listOf(
                SkiingScorer(),
                SurfingScorer(),
                OutdoorSightseeingScorer(),
                IndoorSightseeingScorer()
            )
        )
    }

    @Provides
    fun provideGetRecommendationsUseCase(
        weatherRepository: WeatherRepository,
        recommendationEngine: ActivityRecommendationEngine
    ): GetRecommendationsUseCase {
        return GetRecommendationsUseCase(
            weatherRepository = weatherRepository,
            recommendationEngine = recommendationEngine
        )
    }
}
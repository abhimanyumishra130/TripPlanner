package com.recommendation.data.di

import com.recommendation.data.remote.api.ForecastApi
import com.recommendation.data.remote.api.ForecastConstants
import com.recommendation.data.repo.WeatherRepositoryImpl
import com.recommendation.domain.repo.WeatherRepository
import com.tripplanner.network.factory.RetrofitFactory
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ForecastNetworkModule {

    @Provides
    @Singleton
    fun provideForecastApi(
        retrofitFactory: RetrofitFactory
    ): ForecastApi {
        return retrofitFactory
            .create(ForecastConstants.BASE_URL)
            .create(ForecastApi::class.java)
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RecommendationsRepositoryModule {

    @Binds
    @Singleton
    internal abstract fun bindWeatherRepository(
        implementation: WeatherRepositoryImpl
    ): WeatherRepository
}

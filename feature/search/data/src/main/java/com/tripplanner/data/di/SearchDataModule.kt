package com.tripplanner.data.di

import com.tripplanner.data.remote.api.GeocodingApi
import com.tripplanner.data.remote.api.GeocodingConstants
import com.tripplanner.data.repo.CityRepositoryImpl
import com.tripplanner.domain.repo.CityRepository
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
object GeocodingNetworkModule {

    @Provides
    @Singleton
    fun provideGeocodingApi(
        retrofitFactory: RetrofitFactory
    ): GeocodingApi {
        return retrofitFactory
            .create(GeocodingConstants.BASE_URL)
            .create(GeocodingApi::class.java)
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class SearchRepositoryModule {

    @Binds
    @Singleton
    abstract fun bindCityRepository(
        implementation: CityRepositoryImpl
    ): CityRepository
}

package com.tripplanner.ui.di

import com.tripplanner.domain.repo.CityRepository
import com.tripplanner.domain.usecase.SearchCitiesUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent

@Module
@InstallIn(ViewModelComponent::class)
object SearchUiModule {

    @Provides
    fun provideSearchCitiesUseCase(
        repository: CityRepository
    ): SearchCitiesUseCase {
        return SearchCitiesUseCase(repository)
    }
}

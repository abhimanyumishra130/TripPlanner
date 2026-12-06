package com.tripplanner.data.repo

import com.tripplanner.common.result.AppError
import com.tripplanner.common.result.AppResult
import com.tripplanner.data.mapper.toDomain
import com.tripplanner.data.remote.api.GeocodingApi
import com.tripplanner.domain.model.City
import com.tripplanner.domain.repo.CityRepository
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException
import kotlinx.serialization.SerializationException
import javax.inject.Inject

class CityRepositoryImpl @Inject constructor(
    private val geocodingApi: GeocodingApi
) : CityRepository {

    override suspend fun searchCities(
        query: String
    ): AppResult<List<City>> {
        return try {
            val response = geocodingApi.searchCities(query)

            AppResult.Success(
                response.results.orEmpty().toDomain()
            )
        } catch (exception: CancellationException) {
            // Never swallow coroutine cancellation.
            throw exception
        } catch (exception: IOException) {
            AppResult.Failure(AppError.NetworkUnavailable)
        } catch (exception: SerializationException) {
            AppResult.Failure(AppError.InvalidResponse)
        } catch (exception: HttpException) {
            when (exception.code()) {
                in 500..599 ->
                    AppResult.Failure(AppError.ServiceUnavailable)

                else ->
                    AppResult.Failure(AppError.Unknown(exception.message))
            }
        } catch (exception: Exception) {
            AppResult.Failure(
                AppError.Unknown(exception.message)
            )
        }
    }
}

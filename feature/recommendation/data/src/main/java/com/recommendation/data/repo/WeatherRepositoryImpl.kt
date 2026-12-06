package com.recommendation.data.repo

import android.os.Build
import androidx.annotation.RequiresApi
import com.recommendation.data.mapper.toDomain
import com.recommendation.data.remote.api.ForecastApi
import com.recommendation.domain.model.DailyWeather
import com.recommendation.domain.repo.WeatherRepository
import com.tripplanner.common.result.AppError
import com.tripplanner.common.result.AppResult
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

internal class WeatherRepositoryImpl @Inject constructor(
    private val forecastApi: ForecastApi
) : WeatherRepository {

    @RequiresApi(Build.VERSION_CODES.O)
    override suspend fun getDailyForecast(
        latitude: Double,
        longitude: Double,
        timezone: String?
    ): AppResult<List<DailyWeather>> {

        return try {
            val response = forecastApi.getForecast(
                latitude = latitude,
                longitude = longitude,
                timezone = timezone
                    ?.takeIf { it.isNotBlank() }
                    ?: "auto"
            )

            val dailyForecast = response.daily
                ?: return AppResult.Failure(AppError.InvalidResponse)

            AppResult.Success(dailyForecast.toDomain())

        } catch (exception: CancellationException) {
            throw exception

        } catch (exception: IOException) {
            AppResult.Failure(AppError.NetworkUnavailable)

        } catch (exception: SerializationException) {
            AppResult.Failure(AppError.InvalidResponse)

        } catch (exception: IllegalArgumentException) {
            AppResult.Failure(AppError.InvalidResponse)

        } catch (exception: HttpException) {
            when {
                exception.code() in 500..599 ||
                        exception.code() == 429 ->
                    AppResult.Failure(AppError.ServiceUnavailable)

                else ->
                    AppResult.Failure(
                        AppError.Unknown(exception.message())
                    )
            }

        } catch (exception: Exception) {
            AppResult.Failure(
                AppError.Unknown(exception.message)
            )
        }
    }
}

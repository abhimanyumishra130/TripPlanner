package com.recommendation.data.mapper

import android.os.Build
import androidx.annotation.RequiresApi
import com.recommendation.data.remote.dto.DailyForecastDto
import com.recommendation.domain.model.DailyWeather
import java.time.LocalDate
import java.time.format.DateTimeParseException

@RequiresApi(Build.VERSION_CODES.O)
internal fun DailyForecastDto.toDomain(): List<DailyWeather> {
    val dates = time
        ?: throw IllegalArgumentException("Forecast dates are missing.")

    return dates.mapIndexed { index, dateString ->

        val date = try {
            LocalDate.parse(dateString)
        } catch (exception: DateTimeParseException) {
            throw IllegalArgumentException(
                "Invalid forecast date: $dateString",
                exception
            )
        }

        DailyWeather(
            date = date,
            minTemperature = minTemperature.valueAt(index)
                ?.takeIf { it.isFinite() },

            maxTemperature = maxTemperature.valueAt(index)
                ?.takeIf { it.isFinite() },

            precipitation = precipitation.valueAt(index)
                ?.takeIf { it.isFinite() && it >= 0.0 },

            precipitationProbability = precipitationProbability
                .valueAt(index)
                ?.takeIf { it in 0..100 },

            snowfall = snowfall.valueAt(index)
                ?.takeIf { it.isFinite() && it >= 0.0 },

            maxWindSpeed = maxWindSpeed.valueAt(index)
                ?.takeIf { it.isFinite() && it >= 0.0 },

            maxWindGusts = maxWindGusts.valueAt(index)
                ?.takeIf { it.isFinite() && it >= 0.0 },

            sunshineDuration = sunshineDuration.valueAt(index)
                ?.takeIf { it.isFinite() && it >= 0.0 },

            weatherCode = weatherCode.valueAt(index)
                ?.takeIf { it in 0..99 }
        )
    }
}

private fun <T> List<T?>?.valueAt(index: Int): T? {
    return this?.getOrNull(index)
}

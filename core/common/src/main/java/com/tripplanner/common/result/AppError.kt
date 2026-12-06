package com.tripplanner.common.result

sealed interface AppError {

    data object NetworkUnavailable : AppError

    data object ServiceUnavailable : AppError

    data object InvalidResponse : AppError

    data class InvalidInput(
        val message: String
    ) : AppError

    data class Unknown(
        val message: String? = null
    ) : AppError
}

package com.recommendation.domain.scorer

import com.recommendation.domain.model.ActivityScore
import com.recommendation.domain.model.ActivityType
import com.recommendation.domain.model.DailyWeather

interface ActivityScorer {

    val activityType: ActivityType

    fun score(weather: DailyWeather): ActivityScore
}

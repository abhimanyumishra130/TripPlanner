package com.tripplanner.core.network.factory

import com.tripplanner.network.factory.RetrofitFactory
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class RetrofitFactoryTest {

    private val factory = RetrofitFactory(
        okHttpClient = OkHttpClient(),
        json = Json
    )

    @Test
    fun `create should accept valid base URL`() {
        val retrofit = factory.create(
            "https://api.open-meteo.com/"
        )

        assertEquals(
            "https://api.open-meteo.com/",
            retrofit.baseUrl().toString()
        )
    }

    @Test
    fun `create should reject base URL without trailing slash`() {
        assertThrows(IllegalArgumentException::class.java) {
            factory.create("https://api.open-meteo.com")
        }
    }
}

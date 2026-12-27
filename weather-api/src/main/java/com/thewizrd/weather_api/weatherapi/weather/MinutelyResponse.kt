package com.thewizrd.weather_api.weatherapi.weather

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class MinutelyResponse(

    @field:Json(name = "location")
    val location: Location? = null,

    @field:Json(name = "minutely")
    val minutely: Minutely? = null
)

@JsonClass(generateAdapter = true)
data class Minutely(

    @field:Json(name = "summary")
    val summary: String? = null,

    @field:Json(name = "provider")
    val provider: String? = null,

    @field:Json(name = "issued_epoch")
    val issuedEpoch: Long? = null,

    @field:Json(name = "source")
    val source: String? = null,

    @field:Json(name = "interval_minutes")
    val intervalMinutes: Int? = null,

    @field:Json(name = "issued")
    val issued: String? = null,

    @field:Json(name = "minute")
    val minute: List<MinuteItem>? = null
)

@JsonClass(generateAdapter = true)
data class MinuteItem(

    @field:Json(name = "precip_mm_h")
    val precipMmH: Float? = null,

    @field:Json(name = "intensity")
    val intensity: String? = null,

    @field:Json(name = "time_epoch")
    val timeEpoch: Long? = null,

    @field:Json(name = "precip_in_h")
    val precipInH: Float? = null,

    @field:Json(name = "time")
    val time: String? = null
)

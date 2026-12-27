package com.thewizrd.weather_api.utils

import android.content.Context
import okhttp3.Request

fun Request.Builder.addAndroidPackageHeader(context: Context): Request.Builder {
    return this.addHeader("X-Android-Package", context.packageName)
}

fun Context.getAndroidPackageHeaders(): Map<String, String> {
    return mapOf("X-Android-Package" to packageName)
}
package com.thewizrd.weather_api.weatherapi.location

import android.util.Log
import com.ibm.icu.util.ULocale
import com.thewizrd.shared_resources.exceptions.ErrorStatus
import com.thewizrd.shared_resources.exceptions.WeatherException
import com.thewizrd.shared_resources.json.listType
import com.thewizrd.shared_resources.locationdata.LocationQuery
import com.thewizrd.shared_resources.okhttp3.OkHttp3Utils.await
import com.thewizrd.shared_resources.okhttp3.OkHttp3Utils.getStream
import com.thewizrd.shared_resources.sharedDeps
import com.thewizrd.shared_resources.utils.ConversionMethods
import com.thewizrd.shared_resources.utils.Coordinate
import com.thewizrd.shared_resources.utils.JSONParser
import com.thewizrd.shared_resources.utils.LocaleUtils
import com.thewizrd.shared_resources.utils.Logger
import com.thewizrd.shared_resources.weatherdata.WeatherAPI
import com.thewizrd.shared_resources.weatherdata.WeatherAPI.LocationProviders
import com.thewizrd.weather_api.google.location.isGeocoderAvailable
import com.thewizrd.weather_api.keys.Keys
import com.thewizrd.weather_api.locationdata.WeatherLocationProviderImpl
import com.thewizrd.weather_api.utils.APIRequestUtils.checkForErrors
import com.thewizrd.weather_api.utils.APIRequestUtils.checkRateLimit
import com.thewizrd.weather_api.utils.addAndroidPackageHeader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.CacheControl
import okhttp3.Request
import okhttp3.Response
import okhttp3.internal.closeQuietly
import java.io.IOException
import java.net.URLEncoder
import java.text.DecimalFormat
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.abs

class WeatherApiLocationProvider : WeatherLocationProviderImpl() {
    companion object {
        private const val QUERY_URL =
            "https://api.weatherapi.com/v1/search.json?key=%s&q=%s&lang=%s"
    }

    @LocationProviders
    override fun getLocationAPI(): String {
        return WeatherAPI.WEATHERAPI
    }

    override fun isKeyRequired(): Boolean {
        return false
    }

    override fun supportsLocale(): Boolean {
        return true
    }

    override fun needsLocationFromName(): Boolean {
        return true
    }

    @Throws(WeatherException::class)
    override suspend fun getLocations(
        ac_query: String?, weatherAPI: String?
    ): Collection<LocationQuery> = withContext(Dispatchers.IO) {
        var locations: Collection<LocationQuery>? = null

        // Limit amount of results shown
        var maxResults = 10

        val uLocale = ULocale.forLocale(LocaleUtils.getLocale())
        val locale = localeToLangCode(uLocale.language, uLocale.toLanguageTag())

        val key = getProviderKey()

        val client = sharedDeps.httpClient
        var response: Response? = null
        var wEx: WeatherException? = null

        try {
            // If were under rate limit, deny request
            checkRateLimit()

            if (key.isNullOrBlank()) {
                throw WeatherException(ErrorStatus.INVALIDAPIKEY)
            }

            val request = Request.Builder()
                .cacheControl(
                    CacheControl.Builder()
                        .maxAge(14, TimeUnit.DAYS)
                        .build()
                )
                .get()
                .url(String.format(QUERY_URL, key, URLEncoder.encode(ac_query, "UTF-8"), locale))
                .addAndroidPackageHeader(context)
                .build()

            // Connect to webstream
            response = client.newCall(request).await()
            checkForErrors(response)

            val stream = response.getStream()

            // Load data
            locations = HashSet() // Use HashSet to avoid duplicate location (names)
            val arrListType = listType<LocationItem>()
            val root = JSONParser.deserializer<List<LocationItem>>(stream, arrListType)

            // End Stream
            stream.closeQuietly()

            requireNotNull(root) { "List<LocationItem> is null" }

            for (result in root) {
                val added = locations.add(createLocationModel(result, weatherAPI!!))

                // Limit amount of results
                if (added) {
                    maxResults--
                    if (maxResults <= 0) break
                }
            }
        } catch (ex: Exception) {
            if (ex is IOException) {
                wEx = WeatherException(ErrorStatus.NETWORKERROR, ex)
            } else if (ex is WeatherException) {
                wEx = ex
            }
            Logger.writeLine(Log.ERROR, ex, "WeatherApiLocationProvider: error getting locations")
        } finally {
            response?.closeQuietly()
        }

        if (wEx != null) throw wEx

        if (locations.isNullOrEmpty()) {
            locations = listOf(LocationQuery())
        }

        return@withContext locations
    }

    @Throws(WeatherException::class)
    override suspend fun getLocationFromID(model: LocationQuery): LocationQuery? {
        return null
    }

    @Throws(WeatherException::class)
    override suspend fun getLocationFromName(
        model: LocationQuery
    ): LocationQuery? {
        return if (isGeocoderAvailable()) {
            super.getLocationFromName(model)
        } else {
            model
        }
    }

    @Throws(WeatherException::class)
    override suspend fun getLocation(
        coordinate: Coordinate, weatherAPI: String?
    ): LocationQuery = withContext(Dispatchers.IO) {
        val uLocale = ULocale.forLocale(LocaleUtils.getLocale())
        val locale = localeToLangCode(uLocale.language, uLocale.toLanguageTag())

        val key = getProviderKey()

        val client = sharedDeps.httpClient
        var response: Response? = null
        var result: LocationItem? = null
        var wEx: WeatherException? = null

        try {
            // If were under rate limit, deny request
            checkRateLimit()

            if (key.isNullOrBlank()) {
                throw WeatherException(ErrorStatus.INVALIDAPIKEY)
            }

            val df = DecimalFormat.getInstance(Locale.ROOT) as DecimalFormat
            df.applyPattern("0.##")

            val request = Request.Builder()
                .cacheControl(
                    CacheControl.Builder()
                        .maxAge(14, TimeUnit.DAYS)
                        .build()
                )
                .get()
                .url(
                    String.format(
                        Locale.ROOT,
                        QUERY_URL,
                        key,
                        String.format(
                            "%s,%s",
                            df.format(coordinate.latitude),
                            df.format(coordinate.longitude)
                        ),
                        locale
                    )
                )
                .addAndroidPackageHeader(context)
                .build()

            // Connect to webstream
            response = client.newCall(request).await()
            checkForErrors(response)

            val stream = response.getStream()

            // Load data
            val arrListType = listType<LocationItem>()
            val locations = JSONParser.deserializer<List<LocationItem>>(stream, arrListType)

            requireNotNull(locations) { "List<LocationItem> is null" }

            for (item in locations) {
                if (abs(
                        ConversionMethods.calculateHaversine(
                            coordinate.latitude,
                            coordinate.longitude,
                            item.lat,
                            item.lon
                        )
                    ) <= 100
                ) {
                    result = item
                    break
                }
            }

            if (result == null) {
                result = locations[0]
            }

            // End Stream
            stream.closeQuietly()
        } catch (ex: Exception) {
            result = null
            if (ex is IOException) {
                wEx = WeatherException(ErrorStatus.NETWORKERROR, ex)
            } else if (ex is WeatherException) {
                wEx = ex
            }
            Logger.writeLine(Log.ERROR, ex, "LocationIQProvider: error getting location")
        } finally {
            response?.closeQuietly()
        }

        if (wEx != null) throw wEx

        return@withContext result?.let { createLocationModel(it, weatherAPI!!) }
            ?: LocationQuery()
    }

    override suspend fun isKeyValid(key: String?): Boolean {
        return false
    }

    override fun getAPIKey(): String? {
        return Keys.getWeatherApiKey()
    }

    override fun localeToLangCode(iso: String, name: String): String {
        val code = when (iso) {
            // Chinese
            "zh" -> when (name) {
                // Chinese - Traditional
                "zh-Hant", "zh-HK", "zh-MO", "zh-TW" -> "zh_tw"
                // Mandarin
                "zh-cmn" -> "zh_cmn"
                // Wu
                "zh-wuu" -> "zh_wuu"
                // Xiang
                "zh-hsn" -> "zh_hsn"
                // Cantonese
                "zh-yue" -> "zh_yue"
                // Chinese - Simplified
                else -> "zh"
            }
            else -> iso
        }

        return code
    }
}
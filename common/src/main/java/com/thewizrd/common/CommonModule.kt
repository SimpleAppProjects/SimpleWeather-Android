package com.thewizrd.common

import android.content.Context
import android.os.Build
import android.os.StrictMode
import android.os.StrictMode.VmPolicy
import com.thewizrd.common.migrations.VersionMigrations
import com.thewizrd.shared_resources.database.LocationsDatabase
import com.thewizrd.shared_resources.database.WeatherDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking

private lateinit var _commonModule: CommonModule

var commonModule: CommonModule
    get() = _commonModule
    set(value) {
        _commonModule = value
        value.init()
    }

abstract class CommonModule {
    abstract val context: Context

    internal fun init() {
        if (BuildConfig.DEBUG) {
            val threadPolicy = StrictMode.ThreadPolicy.Builder()
                .detectCustomSlowCalls()
                .penaltyLog()

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                threadPolicy.detectResourceMismatches()
            }

            StrictMode.setThreadPolicy(threadPolicy.build())

            val vmPolicy = VmPolicy.Builder()
                .detectActivityLeaks()
                .detectLeakedClosableObjects()
                .detectLeakedRegistrationObjects()
                .detectLeakedSqlLiteObjects()
                .penaltyLog()

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                vmPolicy.detectCleartextNetwork()
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                vmPolicy.detectNonSdkApiUsage()
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                vmPolicy.detectIncorrectContextUse()
                    .detectUnsafeIntentLaunch()
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.BAKLAVA) {
                vmPolicy.detectBlockedBackgroundActivityLaunch()
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.CINNAMON_BUN) {
                vmPolicy.detectImplicitUriPermissionGrant()
            }

            StrictMode.setVmPolicy(vmPolicy.build())
        }

        runBlocking(Dispatchers.IO) {
            /* Version-specific Migrations */
            VersionMigrations.performMigrations(
                context,
                WeatherDatabase.getWeatherDAO(context),
                LocationsDatabase.getLocationsDAO(context)
            )
        }
    }
}
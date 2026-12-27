@file:JvmMultifileClass
@file:JvmName("ExtrasKt")

package com.thewizrd.simpleweather.extras

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.preference.Preference
import com.thewizrd.extras.R
import com.thewizrd.extras.extrasModule
import com.thewizrd.extras.premium.WearPremiumFragment
import com.thewizrd.shared_resources.di.localBroadcastManager
import com.thewizrd.simpleweather.FirebaseConfigurator
import com.thewizrd.simpleweather.preferences.SettingsActivity
import com.thewizrd.simpleweather.preferences.WearPreference
import com.thewizrd.simpleweather.wearable.WearableListenerActions
import com.thewizrd.extras.R as extrasRes

fun initializeExtras() {
    extrasModule.initialize()
}

fun initializeFirebase(context: Context) {
    FirebaseConfigurator.initialize(context)
}

fun initializeExtras() {
    extrasModule.initialize()
}

fun isIconPackSupported(packKey: String?): Boolean {
    return extrasModule.isIconPackSupported(packKey)
}

fun isWeatherAPISupported(api: String?): Boolean {
    return extrasModule.isWeatherAPISupported(api)
}

fun isPremiumWeatherAPI(api: String?): Boolean {
    return extrasModule.isPremiumWeatherAPI(api)
}

fun SettingsActivity.SettingsFragment.navigateToPremiumFragment() {
    // Navigate to premium page
    if (isPremiumSupported()) {
        parentFragmentManager.beginTransaction()
            .add(android.R.id.content, WearPremiumFragment())
            .addToBackStack(null)
            .commit()
    } else {
        showToast(R.string.message_premium_required, Toast.LENGTH_SHORT);
        localBroadcastManager.sendBroadcast(
            Intent(WearableListenerActions.ACTION_OPENONPHONE)
                .putExtra(WearableListenerActions.EXTRA_SHOWANIMATION, true)
        )
    }
    return
}

fun SettingsActivity.IconsFragment.navigateUnsupportedIconPack() {
    if (isPremiumSupported()) {
        parentFragmentManager.beginTransaction()
            .add(android.R.id.content, WearPremiumFragment())
            .addToBackStack(null)
            .commit()
    } else {
        // Navigate to premium page
        showToast(R.string.message_premium_required, Toast.LENGTH_SHORT);
        localBroadcastManager.sendBroadcast(
            Intent(WearableListenerActions.ACTION_OPENONPHONE)
                .putExtra(WearableListenerActions.EXTRA_SHOWANIMATION, true)
        )
    }
    return
}

fun enableAdditionalRefreshIntervals(): Boolean {
    return extrasModule.isPremiumEnabled()
}

fun checkPremiumStatus() {
    extrasModule.checkPremiumStatus()
}

fun isPremiumSupported(): Boolean {
    return extrasModule.areSubscriptionsSupported
}

fun SettingsActivity.SettingsFragment.createPremiumPreference(): Preference {
    val premiumPref = WearPreference(requireContext()).apply {
        title = context.getString(extrasRes.string.pref_title_premium)
        summary = context.getString(extrasRes.string.pref_summary_premium)
        order = 0
    }
    premiumPref.onPreferenceClickListener = Preference.OnPreferenceClickListener {
        navigateToPremiumFragment()
        true
    }
    return premiumPref
}
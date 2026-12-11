package com.yapp.plus.navigation

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.core.net.toUri

internal const val PLAY_STORE_URL = "https://play.google.com/store/apps/details?id=com.yapp.plus"

internal fun Context.openYappStore() {
    try {
        startActivity(Intent(Intent.ACTION_VIEW, "market://details?id=com.yapp.plus".toUri()))
    } catch (_: ActivityNotFoundException) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, PLAY_STORE_URL.toUri()))
        } catch (_: ActivityNotFoundException) {
            // Keep the update gate visible if neither a store nor a browser is installed.
        }
    }
}

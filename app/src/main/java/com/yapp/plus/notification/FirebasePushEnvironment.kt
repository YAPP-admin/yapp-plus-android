package com.yapp.plus.notification

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.installations.FirebaseInstallations
import com.google.firebase.messaging.FirebaseMessaging
import com.yapp.plus.BuildConfig
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

private const val DEBUG_FIREBASE_PROJECT_ID = "yappplus-dev"
private const val PRODUCTION_FIREBASE_PROJECT_ID = "yappplus-prod"

internal class FirebasePushEnvironment
    @Inject
    constructor(
        @param:ApplicationContext private val context: Context,
    ) : PushEnvironment {
        override fun isConfigured(): Boolean {
            val expectedProject = if (BuildConfig.DEBUG) DEBUG_FIREBASE_PROJECT_ID else PRODUCTION_FIREBASE_PROJECT_ID
            return FirebaseApp.getApps(context).any {
                it.name == FirebaseApp.DEFAULT_APP_NAME && it.options.projectId == expectedProject
            }
        }

        override fun hasPermission(): Boolean = canShowPushNotifications(context)

        override suspend fun fetchInstallationId(): String = FirebaseInstallations.getInstance().id.await()

        @Suppress("DEPRECATION")
        override suspend fun fetchToken(): String = FirebaseMessaging.getInstance().token.await()
    }

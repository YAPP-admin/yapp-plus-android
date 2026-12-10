package com.yapp.plus.feature.login

import android.app.Activity
import com.yapp.plus.domain.auth.model.GoogleLoginCredential

internal interface GoogleLoginCredentialProvider {
    suspend fun getGoogleLoginCredential(
        activity: Activity?,
        serverClientId: String,
    ): GoogleLoginCredential
}

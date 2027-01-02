import com.google.gms.googleservices.GoogleServicesPlugin.MissingGoogleServicesStrategy

plugins {
    id("yapp.android.application")
    id("yapp.hilt")
    id("yapp.kotlin.serialization")
    alias(libs.plugins.google.services)
}

googleServices {
    missingGoogleServicesStrategy = MissingGoogleServicesStrategy.WARN
}

android {
    namespace = "com.yapp.plus"
    buildFeatures {
        buildConfig = true
    }
    defaultConfig {
        applicationId = "com.yapp.plus"
        targetSdk = 37
        versionCode = 15
        versionName = "1.0.7"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
        }
        release {
            optimization {
                enable = false
            }
        }
    }
}

dependencies {
    implementation(project(":feature:home"))
    implementation(project(":feature:home:attendance"))
    implementation(project(":feature:home:notification"))
    implementation(project(":feature:home:team:verifications"))
    implementation(project(":feature:home:team:verification-feed"))
    implementation(project(":feature:board"))
    implementation(project(":feature:community"))
    implementation(project(":feature:community:gathering"))
    implementation(project(":feature:community:impromptu"))
    implementation(project(":feature:community:afterparty"))
    implementation(project(":feature:community:settlement"))
    implementation(project(":feature:community:my-settlement"))
    implementation(project(":feature:my"))
    implementation(project(":feature:setting"))
    implementation(project(":feature:schedule"))
    implementation(project(":feature:splash"))
    implementation(project(":feature:login"))
    implementation(project(":feature:signup"))
    implementation(project(":domain"))
    implementation(project(":data"))
    implementation(project(":core:network"))
    implementation(project(":core:designsystem"))
    implementation(project(":core:ui"))
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.hilt.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.viewmodel.savedstate)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.ktor.client.core)
    implementation(libs.ktor.client.android)
    implementation(libs.hilt.android)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.installations)
    implementation(libs.firebase.messaging)
    implementation(libs.kotlinx.coroutines.play.services)
    ksp(libs.hilt.compiler)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.coil.compose)
    androidTestImplementation(libs.ktor.client.content.negotiation)
    androidTestImplementation(libs.ktor.client.mock)
    androidTestImplementation(libs.ktor.serialization.kotlinx.json)
    debugImplementation(project(":core:preview"))
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}

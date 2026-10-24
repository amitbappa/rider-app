import java.net.URI

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.hilt)
    alias(libs.plugins.ksp)
    alias(libs.plugins.google.services)
}

fun quoted(value: String) = "\"${value.replace("\\", "\\\\").replace("\"", "\\\"")}\""

val debugApiBaseUrl = providers.gradleProperty("BAZAARILLA_RIDER_DEBUG_API_BASE_URL")
    .orElse("https://landlord-atop-jury.ngrok-free.dev/").get()
val localE2eConnectivity = providers.gradleProperty("BAZAARILLA_RIDER_LOCAL_E2E").orElse("false").get().toBoolean()
if (localE2eConnectivity) {
    val uri = URI(debugApiBaseUrl)
    require(uri.scheme == "http" && uri.host in setOf("127.0.0.1", "localhost") && uri.port in 1..65535
        && uri.rawUserInfo == null && uri.rawQuery == null && uri.rawFragment == null && uri.path == "/") {
        "Local E2E connectivity requires an explicit loopback HTTP base URL and port"
    }
}
val releaseApiBaseUrl = providers.environmentVariable("BAZAARILLA_RIDER_API_BASE_URL")
    .orElse(providers.gradleProperty("BAZAARILLA_RIDER_API_BASE_URL"))
    .orElse("https://release-api-not-configured.invalid/")

android {
    namespace = "com.orangejumbo.bazaarilla.rider"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.orangejumbo.bazaarilla.rider"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        buildConfigField("String", "APPLICATION_NAME", "\"Bazaarilla Rider\"")
    }

    buildTypes {
        debug {
            buildConfigField("String", "API_BASE_URL", quoted(debugApiBaseUrl))
            buildConfigField("boolean", "LOCAL_E2E_CONNECTIVITY_ENABLED", localE2eConnectivity.toString())
            manifestPlaceholders["usesCleartextTraffic"] = localE2eConnectivity
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            buildConfigField("String", "API_BASE_URL", quoted(releaseApiBaseUrl.get()))
            buildConfigField("boolean", "LOCAL_E2E_CONNECTIVITY_ENABLED", "false")
            manifestPlaceholders["usesCleartextTraffic"] = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.service)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.hilt.navigation.compose)
    implementation(libs.androidx.work.runtime.ktx)
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.play.services.location)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.messaging)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}

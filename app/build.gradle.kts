plugins {
    id("com.android.application") version "9.4.1"
    id("org.jetbrains.kotlin.plugin.compose") version "2.2.10"
}

android {
    namespace = "dev.neil.homepodtv"
    compileSdk = 37
    defaultConfig {
        applicationId = "dev.neil.homepodtv"
        minSdk = 26
        targetSdk = 37
        val releaseVersion = providers.gradleProperty("releaseVersion").orNull
        versionName = releaseVersion ?: "0.1.0"
        versionCode = if (releaseVersion == null || releaseVersion == "0.1.0") {
            1 // Original published APK.
        } else {
            require(Regex("(0|[1-9][0-9]{0,2})(\\.(0|[1-9][0-9]{0,2})){2}").matches(releaseVersion))
            val (major, minor, patch) = releaseVersion.split('.').map(String::toInt)
            major * 1_000_000 + minor * 1_000 + patch
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures { compose = true }
}

dependencies {
    implementation("androidx.core:core-ktx:1.16.0")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.9.4")
    implementation(platform("androidx.compose:compose-bom:2026.05.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
    implementation("org.bouncycastle:bcprov-jdk18on:1.79")
    testImplementation("junit:junit:4.13.2")
}

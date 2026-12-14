plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.mobin.jarvismobile"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.mobin.jarvismobile"
        minSdk = 26
        targetSdk = 35
        versionCode = 2
        versionName = "12.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

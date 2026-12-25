plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.example.rpgrandautofarm"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.example.rpgrandautofarm"
        minSdk = 30
        targetSdk = 35
        versionCode = 2
        versionName = "0.2-test-overlay"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}

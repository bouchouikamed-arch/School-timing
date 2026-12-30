
plugins {
    id("com.android.application") version "8.7.3"
}

android {
    namespace = "com.smartschool.timing"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.smartschool.timing"
        minSdk = 23
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }
}


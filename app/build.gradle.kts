plugins {
    id("com.android.application")
}

android {
    namespace = "com.erdin.uyapwatcher"

    compileSdk {
        version = release(37) {
            minorApiLevel = 0
        }
    }

    buildToolsVersion = "36.0.0"

    defaultConfig {
        applicationId = "com.erdin.uyapwatcher"
        minSdk = 26
        targetSdk = 37

        versionCode = 1
        versionName = "0.2.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation("androidx.work:work-runtime-ktx:2.12.0")
}

plugins {
    id("com.android.library")
}

android {
    namespace = "com.jjoe64.graphview"
    compileSdk = 36

    defaultConfig {
        minSdk = 26
    }
    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }
    lint {
        targetSdk = 36
    }
}

dependencies {
    implementation(libs.androidx.core)
}

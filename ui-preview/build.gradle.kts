plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "ru.hck.voice.preview"
    compileSdk = 36

    defaultConfig {
        applicationId = "ru.hck.voice.preview"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0-ui-preview"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(project(":ui"))
    implementation(libs.activity)
    implementation(libs.material)
}

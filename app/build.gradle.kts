plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.mitzqii.decalque"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.mitzqii.decalque"
        // takeScreenshot() do serviço de acessibilidade só existe a partir do Android 11 (API 30)
        minSdk = 30
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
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
    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    // só pro FileProvider (botão Ctrl+C / Compartilhar no visualizador)
    implementation("androidx.core:core:1.13.1")
}

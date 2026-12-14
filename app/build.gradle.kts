plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.freshmarket"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.freshmarket"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // URL base de la API PHP.
        //  - Emulador de Android Studio + XAMPP en el PC: http://10.0.2.2/freshmarket_api/
        //  - Móvil físico en la misma Wi-Fi:              http://192.168.1.X/freshmarket_api/
        buildConfigField("String", "API_BASE_URL", "\"http://10.0.2.2/freshmarket_api/\"")
    }

    buildFeatures {
        buildConfig = true
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    // AndroidX + Material Design
    implementation(libs.appcompat)
    implementation(libs.activity)
    implementation(libs.material)
    implementation(libs.constraintlayout)
    implementation(libs.fragment)
    implementation(libs.recyclerview)
    implementation(libs.swiperefreshlayout)

    // Red: Retrofit + Gson
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.gson)
    implementation(libs.okhttp.logging)

    // Imágenes remotas
    implementation(libs.glide)

    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
}

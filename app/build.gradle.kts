plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "romero.estefania.ideapocket"
    compileSdk = 35  // Actualizado a 34 (última estable)

    defaultConfig {
        applicationId = "romero.estefania.ideapocket"
        minSdk = 24
        targetSdk = 35  // Actualizado a 34 (mismo que compileSdk)
        versionCode = 6
        versionName = "1.5"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    // Opcional: Si usas viewBinding
    buildFeatures {
        viewBinding = true
    }
}

dependencies {
    // Versiones específicas compatibles con API 34
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.11.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation("androidx.activity:activity:1.8.2")  // Versión compatible con API 34

    // ⚠️ IMPORTANTE: Si NO usas Kotlin en tu proyecto, REMUEVE esta línea:
    // implementation("androidx.core:core-ktx:1.12.0")

    // ⚠️ REMUEVE esta dependencia si no la necesitas (parece incorrecta):
    // implementation("androidx.navigationevent:navigationevent-android:1.0.1")

    // Si usas Navigation Component, añade esto en su lugar:
    // implementation("androidx.navigation:navigation-fragment:2.7.6")
    // implementation("androidx.navigation:navigation-ui:2.7.6")

    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
}
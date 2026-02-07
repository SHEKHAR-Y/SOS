plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)

    kotlin("plugin.serialization") version "2.0.21"
    kotlin("kapt")
    id("com.google.devtools.ksp")
    id("com.google.dagger.hilt.android")
}

android {
    namespace = "com.example.sos"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "com.example.sos"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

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
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
    }
    sourceSets {
        getByName("main") {
            assets {
                srcDirs("src/main/assets")
            }
        }
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    // hilt
    implementation(libs.hilt.android)
    // annotation processor for hilt
    kapt(libs.hilt.android.compiler)
    // for viewmodel
    implementation(libs.androidx.hilt.lifecycle.viewmodel.compose)

    // room
    implementation(libs.androidx.room.runtime)
    // ksp annotation processor for room
    ksp(libs.androidx.room.compiler)
    // coroutine support for room
    implementation(libs.androidx.room.ktx)

    // compose navigation
    implementation(libs.androidx.navigation.compose)

    // preference datastore
    implementation(libs.androidx.datastore.preferences)

    // location service
    implementation(libs.play.services.location)

    // map libre for map
    implementation(libs.android.sdk)

    // retrofit
    implementation(libs.retrofit)
    // convertor
    implementation(libs.retrofit2.converter.gson)
    // logging interceptor
    implementation(libs.logging.interceptor)

    // mapsforge for map
    implementation("org.mapsforge:mapsforge-map-android:0.21.0")
    implementation("org.mapsforge:mapsforge-themes:0.21.0")

    implementation(libs.androidx.appcompat)



}
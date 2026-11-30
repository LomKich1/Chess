import java.io.File
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

val ksPath = System.getenv("ANDROID_KEYSTORE_PATH")
val storePass = System.getenv("ANDROID_STORE_PASSWORD")
val alias = System.getenv("ANDROID_KEY_ALIAS")
val keyPass = System.getenv("ANDROID_KEY_PASSWORD")
val signingReady = listOf(ksPath, storePass, alias, keyPass).all { !it.isNullOrBlank() } && File(ksPath ?: "").exists()

android {
    namespace = "com.example.chess"
    compileSdk = 36
    defaultConfig {
        applicationId = "com.example.chess"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0.0"
        ndk { abiFilters += "arm64-v8a" }
    }
    signingConfigs {
        if (signingReady) create("release") {
            storeFile = File(ksPath!!)
            storePassword = storePass!!
            keyAlias = alias!!
            keyPassword = keyPass!!
        }
    }
    buildTypes {
        debug { applicationIdSuffix = ".debug" }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            if (signingReady) signingConfig = signingConfigs.getByName("release")
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    buildFeatures { compose = true }
    packaging { jniLibs { useLegacyPackaging = false }; resources { excludes += "/META-INF/{AL2.0,LGPL2.1}" } }
}

kotlin {
    compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2025.12.00"))
    implementation("androidx.core:core-ktx:1.17.0")
    implementation("androidx.activity:activity-compose:1.12.2")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.10.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.10.0")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")
    implementation("com.google.android.material:material:1.13.0")
    implementation("io.github.cvb941:kchesslib:1.0.5")
    implementation("fr.axl-lvy:stockfish-multiplatform:0.1.0")
    debugImplementation("androidx.compose.ui:ui-tooling")
}

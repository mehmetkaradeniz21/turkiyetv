plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.turkiyetv.app"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.turkiyetv.app"
        minSdk = 26
        targetSdk = 36
        versionCode = 6
        versionName = "0.6.0"
    }

    // GitHub Actions can sign every debug APK with the same private keystore.
    // The keystore and passwords are supplied through GitHub Actions secrets.
    val persistentStoreFile = rootProject.file("signing/turkiye-tv-upload.jks")
    val persistentStorePassword = System.getenv("ANDROID_KEYSTORE_PASSWORD")
    val persistentKeyAlias = System.getenv("ANDROID_KEY_ALIAS")
    val persistentKeyPassword = System.getenv("ANDROID_KEY_PASSWORD")

    if (persistentStoreFile.exists() &&
        !persistentStorePassword.isNullOrBlank() &&
        !persistentKeyAlias.isNullOrBlank() &&
        !persistentKeyPassword.isNullOrBlank()
    ) {
        signingConfigs {
            create("persistent") {
                storeFile = persistentStoreFile
                storePassword = persistentStorePassword
                keyAlias = persistentKeyAlias
                keyPassword = persistentKeyPassword
            }
        }
        buildTypes {
            getByName("debug") {
                signingConfig = signingConfigs.getByName("persistent")
            }
            getByName("release") {
                signingConfig = signingConfigs.getByName("persistent")
                isMinifyEnabled = false
            }
        }
    }

    buildFeatures { compose = true }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions { jvmTarget = "17" }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.activity:activity-compose:1.10.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("io.coil-kt:coil-compose:2.7.0")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.media3:media3-exoplayer:1.5.1")
    implementation("androidx.media3:media3-exoplayer-hls:1.5.1")
    implementation("androidx.media3:media3-ui:1.5.1")
    implementation("androidx.core:core-ktx:1.15.0")
    debugImplementation("androidx.compose.ui:ui-tooling")
}

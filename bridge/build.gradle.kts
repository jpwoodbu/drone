import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

val playKeystoreProperties = Properties()
val playKeystorePropertiesFile = rootProject.file("key.properties")
if (playKeystorePropertiesFile.exists()) {
    playKeystorePropertiesFile.inputStream().use { playKeystoreProperties.load(it) }
}

val githubKeystoreProperties = Properties()
val githubKeystorePropertiesFile = rootProject.file("github-key.properties")
if (githubKeystorePropertiesFile.exists()) {
    githubKeystorePropertiesFile.inputStream().use { githubKeystoreProperties.load(it) }
}

android {
    namespace = "one.woodbury.drone.bridge"
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "one.woodbury.drone.bridge"
        minSdk = 29
        targetSdk = 36
        versionCode = 2026112701
        versionName = "1.0.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        if (playKeystorePropertiesFile.exists()) {
            create("play") {
                keyAlias = playKeystoreProperties.getProperty("keyAlias")
                keyPassword = playKeystoreProperties.getProperty("keyPassword")
                storeFile = playKeystoreProperties.getProperty("storeFile")?.let { file(it) }
                storePassword = playKeystoreProperties.getProperty("storePassword")
            }
        }

        if (githubKeystorePropertiesFile.exists()) {
            create("github") {
                keyAlias = githubKeystoreProperties.getProperty("keyAlias")
                keyPassword = githubKeystoreProperties.getProperty("keyPassword")
                storeFile = githubKeystoreProperties.getProperty("storeFile")?.let { file(it) }
                storePassword = githubKeystoreProperties.getProperty("storePassword")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfigs.findByName("play")?.let { signingConfig = it }
        }
        create("githubRelease") {
            initWith(getByName("release"))
            matchingFallbacks += listOf("release")
            signingConfigs.findByName("github")?.let { signingConfig = it }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
    lint {
        // The YYYYMMDDXX versionCode scheme intentionally exceeds
        // 2,000,000,000. Our convention wouldn't hit the max value until after
        // the year 2100.
        disable += "HighAppVersionCode"
    }
}

dependencies {
    implementation(project(":core"))
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
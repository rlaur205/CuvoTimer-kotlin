import org.jetbrains.kotlin.gradle.dsl.JvmTarget

fun String.asBuildConfigString(): String =
    "\"" + replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r") + "\""

plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.kotlinSerialization)
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_11
    }
}

dependencies {
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play.services.auth)
    implementation(libs.googleid)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.compose.animation)
    implementation(libs.compose.runtime)
    implementation(libs.compose.foundation)
    implementation(libs.compose.material3)
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.okhttp)
    debugImplementation(libs.compose.ui.tooling)
    testImplementation(libs.kotlin.test.junit)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}

android {
    namespace = "org.example.project"
    ndkVersion = "28.2.13676358"
    externalNativeBuild {
        cmake {
            path = file("src/main/cpp/CMakeLists.txt")
            version = "3.22.1"
        }
    }
    compileSdk {
        version = release(libs.versions.android.compileSdk.get().toInt()) {
            minorApiLevel = libs.versions.android.compileSdkMinor.get().toInt()
        }
    }

    defaultConfig {
        applicationId = "org.example.project"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 1
        versionName = "1.0"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    buildTypes {
        debug {
            buildConfigField("String", "GOOGLE_WEB_CLIENT_ID", providers.gradleProperty("googleWebClientIdDebug")
                .orElse("914320610911-uhb0rblsvqd83lvrgr1pijeoedu2uejq.apps.googleusercontent.com").get().asBuildConfigString())
            buildConfigField("String", "ACCOUNTS_BASE_URL", providers.gradleProperty("accountsUrlDebug")
                .orElse("https://cuvotimer-accounts.cuvotimer-rooms.workers.dev").get().asBuildConfigString())
            buildConfigField("String", "ROOMS_BASE_URL", providers.gradleProperty("roomsUrlDebug")
                .orElse("https://cuvotimer-rooms-staging.cuvotimer-rooms.workers.dev").get().asBuildConfigString())
        }
        release {
            buildConfigField("String", "GOOGLE_WEB_CLIENT_ID", providers.gradleProperty("googleWebClientIdRelease")
                .orElse("").get().asBuildConfigString())
            buildConfigField("String", "ACCOUNTS_BASE_URL", providers.gradleProperty("accountsUrlRelease")
                .orElse("").get().asBuildConfigString())
            buildConfigField("String", "ROOMS_BASE_URL", providers.gradleProperty("roomsUrlRelease")
                .orElse("").get().asBuildConfigString())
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
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

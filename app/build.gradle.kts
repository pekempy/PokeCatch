plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

// Derive version from nearest git tag (e.g. v1.2.3 → "1.2.3", code 10203).
// Falls back to "dev" / 1 for untagged local builds.
val gitTag: String = try {
    providers.exec { commandLine("git", "describe", "--tags", "--exact-match") }
        .standardOutput.asText.get().trim().removePrefix("v")
} catch (_: Exception) {
    try {
        providers.exec { commandLine("git", "describe", "--tags") }
            .standardOutput.asText.get().trim().removePrefix("v")
    } catch (_: Exception) { "dev" }
}

val gitVersionCode: Int = try {
    val parts = gitTag.split("-")[0].split(".")
    val major = parts.getOrNull(0)?.toIntOrNull() ?: 0
    val minor = parts.getOrNull(1)?.toIntOrNull() ?: 0
    val patch = parts.getOrNull(2)?.toIntOrNull() ?: 0
    maxOf(1, (major * 10_000) + (minor * 100) + patch)
} catch (_: Exception) { 1 }

android {
    namespace = "com.pokecatch"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.pokecatch"
        minSdk = 26
        targetSdk = 35
        versionCode = gitVersionCode
        versionName = gitTag
    }

    signingConfigs {
        create("release") {
            storeFile     = System.getenv("KEYSTORE_FILE")?.let { file(it) }
            storePassword = System.getenv("KEYSTORE_PASSWORD")
            keyAlias      = System.getenv("KEY_ALIAS")
            keyPassword   = System.getenv("KEY_PASSWORD")
        }
    }

    splits {
        abi {
            isEnable = project.hasProperty("enableAbiSplit") &&
                       project.property("enableAbiSplit") == "true"
            reset()
            include("arm64-v8a", "x86_64")
            isUniversalApk = true
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            val hasSigning = System.getenv("KEYSTORE_FILE") != null
            signingConfig = if (hasSigning) signingConfigs.getByName("release") else null
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true }
}

dependencies {
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.compose.material3)
    implementation(libs.compose.material.icons)
    implementation(libs.activity.compose)
    implementation(libs.material)

    implementation(libs.navigation.compose)
    implementation(libs.hilt.navigation.compose)

    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)

    implementation(libs.workmanager.ktx)
    implementation(libs.hilt.work)
    ksp(libs.hilt.work.compiler)

    implementation(libs.coil.compose)
    implementation(libs.coroutines.android)
    implementation(libs.lifecycle.viewmodel.compose)
    implementation(libs.lifecycle.runtime.compose)
    implementation(libs.core.ktx)
    implementation(libs.datastore.prefs)

    debugImplementation(libs.compose.ui.tooling)
}

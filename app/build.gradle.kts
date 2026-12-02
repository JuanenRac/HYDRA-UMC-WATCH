// =============================================================================
// HYDRA-UMC-WATCH - App module Gradle build: app/build.gradle.kts
// Copyright (C) 2026 JuanenRac (Electro Hobby 3D) <electrohobby3d@gmail.com>
// GPL-3.0 - see LICENSE
// =============================================================================
plugins {
    id("com.android.application")
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

import java.util.Properties

// Data Layer rejects messages unless the phone and Watch packages have the
// same signature. Configure the same private release keystore in each repo's
// ignored keystore.properties (or via CI secrets); debug builds use Android's
// shared local debug key only for development.
val releaseSigningProperties = Properties().also { properties ->
    val localSigningFile = rootProject.file("keystore.properties")
    if (localSigningFile.isFile) localSigningFile.inputStream().use(properties::load)
}

fun releaseSigningValue(key: String, environmentKey: String): String? =
    providers.gradleProperty(key).orNull
        ?: System.getenv(environmentKey)
        ?: releaseSigningProperties.getProperty(key)

val releaseStoreFilePath = releaseSigningValue("hydraUmcReleaseStoreFile", "HYDRA_UMC_RELEASE_STORE_FILE")
val releaseStorePassword = releaseSigningValue("hydraUmcReleaseStorePassword", "HYDRA_UMC_RELEASE_STORE_PASSWORD")
val releaseKeyAlias = releaseSigningValue("hydraUmcReleaseKeyAlias", "HYDRA_UMC_RELEASE_KEY_ALIAS")
val releaseKeyPassword = releaseSigningValue("hydraUmcReleaseKeyPassword", "HYDRA_UMC_RELEASE_KEY_PASSWORD")
val hasPrivateReleaseSigning = listOf(
    releaseStoreFilePath,
    releaseStorePassword,
    releaseKeyAlias,
    releaseKeyPassword,
).all { !it.isNullOrBlank() }

// =============================================================================
// Version source of truth
// =============================================================================
// Gradle always reads version.properties and never writes it, and neither do
// build.bat/build.sh: building never changes a version. The explicit bump
// command (python tools/hydra_project_tool.py bump) synchronizes the native
// version, hydra-umc.project.json and CHANGELOG.md and increments versionCode.
// This keeps every APK's version equal to the project manifest.
val versionPropsFile = file("version.properties")
val versionPropsText = versionPropsFile.readText()

fun readIntProp(text: String, key: String): Int {
    val match = Regex("(?m)^$key=(\\d+)\\s*$").find(text)
        ?: throw GradleException("version.properties: missing '$key=<number>' line")
    return match.groupValues[1].toInt()
}

val appVersionMajor = readIntProp(versionPropsText, "versionMajor")
val appVersionMinor = readIntProp(versionPropsText, "versionMinor")
val appVersionPatch = readIntProp(versionPropsText, "versionPatch")
val appVersionCode = readIntProp(versionPropsText, "versionCode")

// Versions from 0.8.0 on carry a fourth component, kept in its own optional
// `versionBuild` line.
val appVersionBuild = Regex("(?m)^versionBuild=(\\d+)\\s*$").find(versionPropsText)?.groupValues?.get(1)?.toInt()
val appVersionName = "$appVersionMajor.$appVersionMinor.$appVersionPatch" +
    if (appVersionBuild != null && appVersionMajor * 10000 + appVersionMinor * 100 + appVersionPatch >= 800) ".$appVersionBuild" else ""

android {
    namespace = "com.hydraumc.watch"
    // 37.1 required by the Compose 1.13 libraries (BOM 2026.11); compiling against a newer minor level of the API does not change targetSdk.
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        // Data Layer accepts messages only between packages with an identical
        // application ID and signing certificate. Android Control owns the
        // paired Server session, so both APKs intentionally use this ID.
        applicationId = "com.hydraumc.control"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        // 30 = Wear OS 3 baseline (the platform androidx.wear.compose
        // targets today) - lower than the phone app's minSdk 24 on purpose,
        // this is a standalone watch app, not a companion that has to
        // support old Wear OS 2 hardware.
        minSdk = 30
        // 35 (Android 15 / Wear OS 5) for stable runtime behavior, same
        // pin as HYDRA-UMC-ANDROID-CONTROL.
        targetSdk = 35
        versionCode = appVersionCode
        versionName = appVersionName
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
    buildFeatures {
        compose = true
        // Needed so BuildConfig.VERSION_NAME reflects the coordinated
        // versionName above at runtime (MainActivity reads it for the
        // on-watch version label) - disabled by default on AGP 8+.
        buildConfig = true
    }

    testOptions {
        unitTests {
            // Robolectric needs the merged resources and the manifest to start MainActivity.
            isIncludeAndroidResources = true
            // Robolectric loads the classes of the app through its own class loader, which the coverage agent does not see unless it is told to
            // include classes without a source location.
            all { test ->
                test.extensions.findByType(org.gradle.testing.jacoco.plugins.JacocoTaskExtension::class.java)?.apply {
                    isIncludeNoLocationClasses = true
                    excludes = listOf("jdk.internal.*")
                }
            }
        }
    }

    buildTypes {
        debug {
            // Line coverage of the unit tests, measured only when asked for (-PhydraUmcCoverage=true): the instrumentation slows the tests down.
            enableUnitTestCoverage = providers.gradleProperty("hydraUmcCoverage").isPresent
        }
        release {
            // R8 shrinks and obfuscates the release build; the protocol
            // messages are kept by proguard-rules.pro (kotlinx-serialization).
            isMinifyEnabled = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            signingConfig = if (hasPrivateReleaseSigning) {
                signingConfigs.maybeCreate("hydraUmcRelease").apply {
                    storeFile = file(requireNotNull(releaseStoreFilePath))
                    storePassword = requireNotNull(releaseStorePassword)
                    keyAlias = requireNotNull(releaseKeyAlias)
                    keyPassword = requireNotNull(releaseKeyPassword)
                }
            } else {
                signingConfigs.getByName("debug")
            }
        }
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)

    // Wear OS UI toolkit - Wear's own MaterialTheme/Text/Scaffold/TimeText,
    // NOT androidx.compose.material3 (the handheld/tablet variant).
    implementation(libs.wear.compose.material)
    implementation(libs.wear.compose.foundation)
    // Declares this app as Wear OS-aware to the Play/ADB tooling and
    // brings the AmbientModeSupport helpers used for always-on display.
    implementation(libs.androidx.wear)
    // The complication with the robots running or the alarm (complication/RobotsComplicationService.kt).
    implementation(libs.androidx.wear.complications.data.source)
    // The tile with the last state (tile/RobotsTileService.kt).
    implementation(libs.androidx.wear.tiles)
    implementation(libs.androidx.wear.protolayout)
    implementation(libs.androidx.concurrent.futures)

    // Real JSON codec for the SERVER<->WATCH sync protocol (see
    // protocol/SyncMessage.kt) - the actual WebSocket transport is future
    // work, but the message shapes it will carry are real and tested today.
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.play.services.wearable)

    // Testing
    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(platform(libs.androidx.compose.bom))
    testImplementation(libs.androidx.compose.ui.test.junit4)
    testImplementation(libs.androidx.compose.ui.test.manifest)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    debugImplementation(libs.androidx.compose.ui.tooling)
}

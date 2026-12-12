import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.google.services) apply false
    alias(libs.plugins.ksp)     // Lab 5: Room code generation (replaces kapt)
    jacoco
    alias(libs.plugins.hilt)    // Lab 7: dependency injection (Dagger Hilt), the graph is checked at compile time
}

// Lab 4: the Google Services plugin is applied only when google-services.json is present in app/.
// Without the file (local Firebase emulator) the app initializes Firebase manually.
if (file("google-services.json").exists()) {
    apply(plugin = libs.plugins.google.services.get().pluginId)
}

// Lab 3: the database URL is read from local.properties (the file is not committed to git)
val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) file.inputStream().use { load(it) }
}
val firebaseDbUrl: String = localProperties.getProperty("FIREBASE_DB_URL", "")
val firebaseDbNs: String = localProperties.getProperty("FIREBASE_DB_NS", "")

// Lab 7: the release signing data is read from keystore.properties (the file and the .jks are not committed to git)
val keystoreProperties = Properties().apply {
    val file = rootProject.file("keystore.properties")
    if (file.exists()) file.inputStream().use { load(it) }
}
val hasReleaseKeystore = keystoreProperties.getProperty("storeFile")?.let { rootProject.file(it).exists() } == true

android {
    namespace = "com.example.lab1"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.lab1"
        minSdk = 31
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField("String", "FIREBASE_DB_URL", "\"$firebaseDbUrl\"")
        buildConfigField("String", "FIREBASE_DB_NS", "\"$firebaseDbNs\"")
    }

    // Lab 7: a signed release is built only when keystore.properties exists; a debug build never needs it
    signingConfigs {
        if (hasReleaseKeystore) {
            create("release") {
                storeFile = rootProject.file(keystoreProperties.getProperty("storeFile"))
                storePassword = keystoreProperties.getProperty("storePassword")
                keyAlias = keystoreProperties.getProperty("keyAlias")
                keyPassword = keystoreProperties.getProperty("keyPassword")
            }
        }
    }

    // Lab 7: debug and release are separated: a different application id (both can be installed side by side),
    // the debug label, the logs and the HTTP traffic are available only in debug
    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
            manifestPlaceholders["appLabel"] = "SafeBox (debug)"
            enableUnitTestCoverage = true
        }
        release {
            isDebuggable = false
            manifestPlaceholders["appLabel"] = "Safe Box Guardian"
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlinx.**")
            }
            if (hasReleaseKeystore) signingConfig = signingConfigs.getByName("release")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    androidResources {
        // Lab 6: without compression the model file can be memory-mapped
        noCompress += "tflite"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    testOptions {
        // android.util.Log and friends return default values in JVM unit tests instead of throwing
        unitTests.isReturnDefaultValues = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.kotlinx.coroutines.android)
    // Lab 7: Dagger Hilt
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.androidx.hilt.navigation.compose)
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp.logging)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.database)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    implementation(libs.mpandroidchart)
    // Lab 6: TensorFlow Lite (now LiteRT, the org.tensorflow.lite.Interpreter API is the same).
    // The version is pinned instead of "+" to keep the build reproducible; the 1.x branch, because
    // LiteRT 2.x is built with Kotlin 2.4 and is incompatible with Kotlin 2.2.10 of this project.
    implementation(libs.litert)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.mockk)
    testImplementation(libs.turbine)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}

// Lab 7: coverage of the code that holds the logic. The report is built by `gradlew coverageReport`.
// Excluded: the Compose UI (checked through @Preview), generated code (Hilt, Room, BuildConfig, R) and the adapters
// that wrap the Android framework or Firebase (sensor, network, vibration, TFLite, Firebase listener) - they
// need a device and are covered by the instrumented tests.
val coverageExcludes = listOf(
    "**/R.class", "**/R$*.class", "**/BuildConfig.*", "**/Manifest*.*",
    "**/*_Factory*.*", "**/*_MembersInjector*.*", "**/*_HiltModules*.*", "**/Hilt_*.*", "**/Dagger*.*",
    "**/hilt_aggregated_deps/**", "dagger/hilt/**", "**/*_Impl*.*", "**/*ComposableSingletons*.*",
    "**/com/example/lab1/di/**",
    "**/com/example/lab1/MainActivity*.*", "**/com/example/lab1/SafeBoxApp*.*",
    "**/presentation/theme/**", "**/presentation/common/**", "**/presentation/main/**",
    "**/presentation/**/components/**", "**/presentation/**/*Screen*.*", "**/presentation/**/*Route*.*",
    "**/data/device/**", "**/data/ml/**", "**/data/remote/firebase/**", "**/data/ble/Mock*.*",
    "**/data/local/db/AppDatabase*.*", "**/data/local/db/Migrations*.*", "**/data/local/prefs/GuardPrefs*.*",
    "**/data/local/prefs/DevicePrefs*.*"
)

tasks.register<JacocoReport>("coverageReport") {
    group = "verification"
    description = "Coverage of the unit tests for the logic layers (without UI, DI and generated code)."
    dependsOn("testDebugUnitTest")
    executionData.setFrom(
        fileTree(layout.buildDirectory) { include("outputs/unit_test_code_coverage/debugUnitTest/*.exec") }
    )
    classDirectories.setFrom(
        fileTree(layout.buildDirectory.dir("intermediates/built_in_kotlinc/debug/compileDebugKotlin/classes")) {
            exclude(coverageExcludes)
        }
    )
    sourceDirectories.setFrom(layout.projectDirectory.dir("src/main/java"))
    reports {
        xml.required = true
        html.required = true
        html.outputLocation = layout.buildDirectory.dir("reports/coverage/logic")
        xml.outputLocation = layout.buildDirectory.file("reports/coverage/logic/report.xml")
    }
}

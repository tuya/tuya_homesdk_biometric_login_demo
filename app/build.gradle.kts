plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

fun demoSetting(name: String): String? = providers.environmentVariable(name)
    .orElse(providers.gradleProperty(name))
    .orNull
    ?.takeIf { it.isNotBlank() }

val releaseSigningSettings = listOf(
    "DEMO_RELEASE_STORE_FILE",
    "DEMO_RELEASE_STORE_PASSWORD",
    "DEMO_RELEASE_KEY_ALIAS",
    "DEMO_RELEASE_KEY_PASSWORD"
)
val releaseSigningValues = releaseSigningSettings.mapNotNull(::demoSetting)
require(releaseSigningValues.isEmpty() || releaseSigningValues.size == releaseSigningSettings.size) {
    "Set all release signing settings: ${releaseSigningSettings.joinToString()}."
}

android {
    namespace = "com.thingclips.smart.biometrics_login"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.thingclips.smart.biometrics_login"
        minSdk = 23
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        demoSetting("THING_SMART_APPKEY")?.let { manifestPlaceholders["thingSmartAppKey"] = it }
        demoSetting("THING_SMART_SECRET")?.let { manifestPlaceholders["thingSmartAppSecret"] = it }

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        ndk {
            abiFilters.addAll(listOf("armeabi-v7a", "arm64-v8a"))
        }
    }
    packaging {
       jniLibs.pickFirsts.add("lib/*/libc++_shared.so")
        jniLibs.pickFirsts.add("lib/*/libthing_security_algorithm.so")
    }

    if (releaseSigningValues.isNotEmpty()) {
        val (storePath, storePass, alias, keyPass) = releaseSigningValues
        signingConfigs.create("release") {
            storeFile = rootProject.file(storePath)
            storePassword = storePass
            keyAlias = alias
            keyPassword = keyPass
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.findByName("release")
        }
        debug {
            isMinifyEnabled = false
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
        viewBinding = true
    }
}


configurations.all {
    exclude(group = "com.thingclips.smart", module = "thingsmart-modularCampAnno")
}


dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    implementation(fileTree(mapOf("dir" to "libs", "include" to listOf("*.aar"))))
    implementation("com.alibaba:fastjson:1.1.67.android")
    implementation("com.squareup.okhttp3:okhttp-urlconnection:3.14.9")

    // App SDK 最新稳定安卓版：
    implementation("com.thingclips.smart:thingsmart:6.11.6")

    implementation("com.thingclips.smart:thingsmart-biometrics-login:1.0.2")
    implementation("androidx.biometric:biometric:1.1.0")

}
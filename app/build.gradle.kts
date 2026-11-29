val sampleAdMobAppId = "ca-app-pub-3940256099942544~3347511713"
val sampleBannerAdUnitId = "ca-app-pub-3940256099942544/6300978111"
val sampleInterstitialAdUnitId = "ca-app-pub-3940256099942544/1033173712"
val sampleRewardedAdUnitId = "ca-app-pub-3940256099942544/5224354917"

val releaseAdMobAppId = providers.environmentVariable("ADMOB_APP_ID").orElse(sampleAdMobAppId).get()
val releaseBannerAdUnitId = providers.environmentVariable("ADMOB_BANNER_AD_UNIT_ID").orElse(sampleBannerAdUnitId).get()
val releaseInterstitialAdUnitId = providers.environmentVariable("ADMOB_INTERSTITIAL_AD_UNIT_ID").orElse(sampleInterstitialAdUnitId).get()
val releaseRewardedAdUnitId = providers.environmentVariable("ADMOB_REWARDED_AD_UNIT_ID").orElse(sampleRewardedAdUnitId).get()

plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.kotlin.compose)
  alias(libs.plugins.google.devtools.ksp)
  alias(libs.plugins.roborazzi)
}

android {
  namespace = "com.example"
  compileSdk = 37

  defaultConfig {
    applicationId = "com.aistudio.mathverse.kqwzxy"
    minSdk = 24
    targetSdk = 36
    versionCode = 1
    versionName = "1.0"

    manifestPlaceholders["ADMOB_APP_ID"] = sampleAdMobAppId
    buildConfigField("String", "ADMOB_BANNER_AD_UNIT_ID", "\"$sampleBannerAdUnitId\"")
    buildConfigField("String", "ADMOB_INTERSTITIAL_AD_UNIT_ID", "\"$sampleInterstitialAdUnitId\"")
    buildConfigField("String", "ADMOB_REWARDED_AD_UNIT_ID", "\"$sampleRewardedAdUnitId\"")

    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
  }

  signingConfigs {
    create("release") {
      val keystorePath = System.getenv("KEYSTORE_PATH") ?: "$rootDir/my-upload-key.jks"
      storeFile = file(keystorePath)
      storePassword = System.getenv("STORE_PASSWORD")
      keyAlias = "upload"
      keyPassword = System.getenv("KEY_PASSWORD")
    }
  }

  buildTypes {
    release {
      isCrunchPngs = false
      isMinifyEnabled = true
      isShrinkResources = true
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
      signingConfig = signingConfigs.getByName("release")
      manifestPlaceholders["ADMOB_APP_ID"] = releaseAdMobAppId
      buildConfigField("String", "ADMOB_BANNER_AD_UNIT_ID", "\"$releaseBannerAdUnitId\"")
      buildConfigField("String", "ADMOB_INTERSTITIAL_AD_UNIT_ID", "\"$releaseInterstitialAdUnitId\"")
      buildConfigField("String", "ADMOB_REWARDED_AD_UNIT_ID", "\"$releaseRewardedAdUnitId\"")
    }
    debug { }
  }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
  }
  buildFeatures {
    compose = true
    buildConfig = true
  }
  testOptions { unitTests { isIncludeAndroidResources = true } }
  dependenciesInfo {
    includeInApk = false
    includeInBundle = true
  }
}

ksp {
  arg("room.schemaLocation", "$projectDir/schemas")
}

val verifyReleaseAdConfiguration = tasks.register("verifyReleaseAdConfiguration") {
  group = "verification"
  description = "Fails release builds when AdMob test IDs are still configured."
  doLast {
    val productionValues = listOf(
      "ADMOB_APP_ID" to releaseAdMobAppId,
      "ADMOB_BANNER_AD_UNIT_ID" to releaseBannerAdUnitId,
      "ADMOB_INTERSTITIAL_AD_UNIT_ID" to releaseInterstitialAdUnitId,
      "ADMOB_REWARDED_AD_UNIT_ID" to releaseRewardedAdUnitId,
    )
    val testValues = setOf(sampleAdMobAppId, sampleBannerAdUnitId, sampleInterstitialAdUnitId, sampleRewardedAdUnitId)
    val missing = productionValues.asSequence().filter { (_, value) -> (value in testValues) || value.isBlank() }.map { (key, _) -> key }.toList()
    check(missing.isEmpty()) {
      "Release builds require production AdMob IDs. Configure: ${missing.joinToString()}"
    }
  }
}

tasks.matching { it.name == "bundleRelease" }.configureEach {
  dependsOn(verifyReleaseAdConfiguration)
}

dependencies {
  implementation(platform(libs.androidx.compose.bom))
  implementation(libs.androidx.activity.compose)
  implementation(libs.androidx.compose.material.icons.core)
  implementation(libs.androidx.compose.material.icons.extended)
  implementation(libs.androidx.compose.material3)
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.ui.graphics)
  implementation(libs.androidx.compose.ui.tooling.preview)
  implementation(libs.androidx.core.ktx)
  implementation(libs.androidx.lifecycle.runtime.compose)
  implementation(libs.androidx.lifecycle.runtime.ktx)
  implementation(libs.androidx.lifecycle.viewmodel.compose)
  implementation(libs.androidx.navigation.compose)
  implementation(libs.androidx.room.ktx)
  implementation(libs.androidx.room.runtime)
  implementation(libs.play.services.ads)
  implementation(libs.kotlinx.coroutines.android)
  implementation(libs.kotlinx.coroutines.core)
  testImplementation(libs.androidx.compose.ui.test.junit4)
  testImplementation(libs.androidx.core)
  testImplementation(libs.androidx.junit)
  testImplementation(libs.junit)
  testImplementation(libs.kotlinx.coroutines.test)
  testImplementation(libs.robolectric)
  testImplementation(libs.roborazzi)
  testImplementation(libs.roborazzi.compose)
  testImplementation(libs.roborazzi.junit.rule)
  androidTestImplementation(platform(libs.androidx.compose.bom))
  androidTestImplementation(libs.androidx.compose.ui.test.junit4)
  androidTestImplementation(libs.androidx.espresso.core)
  androidTestImplementation(libs.androidx.junit)
  androidTestImplementation(libs.androidx.runner)
  debugImplementation(libs.androidx.compose.ui.test.manifest)
  debugImplementation(libs.androidx.compose.ui.tooling)
  "ksp"(libs.androidx.room.compiler)
}

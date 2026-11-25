import java.util.Properties

plugins {
    id("com.google.gms.google-services")
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}
val accountApiUrl = providers.gradleProperty("PUSULA_ACCOUNT_API_URL").orNull.orEmpty()
require(accountApiUrl.isEmpty() || (accountApiUrl.startsWith("https://") && accountApiUrl.none { it == '"' || it == '\n' || it == '\r' || it == '\\' })) { "PUSULA_ACCOUNT_API_URL must be an HTTPS URL." }
val releaseSigningFile = rootProject.file("secrets/release-signing.properties")
val releaseSigningProperties = Properties().apply {
    if (releaseSigningFile.isFile) releaseSigningFile.inputStream().use { load(it) }
}
val releaseSigningReady = listOf("storeFile", "storePassword", "keyAlias", "keyPassword").all { !releaseSigningProperties.getProperty(it).isNullOrBlank() }
android {
    namespace = "com.pusula.app"
    compileSdk = 36
    testBuildType = providers.gradleProperty("PUSULA_TEST_BUILD_TYPE").orElse("debug").get()
    defaultConfig {
        applicationId = "com.pusula.app"
        minSdk = 26
        targetSdk = 36
        versionCode = 10
        versionName = "1.0.8"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true; buildConfig = true }
    signingConfigs {
        if (releaseSigningReady) create("release") {
            storeFile = rootProject.file(releaseSigningProperties.getProperty("storeFile"))
            storePassword = releaseSigningProperties.getProperty("storePassword")
            keyAlias = releaseSigningProperties.getProperty("keyAlias")
            keyPassword = releaseSigningProperties.getProperty("keyPassword")
        }
    }
    buildTypes {
        getByName("debug") { buildConfigField("String", "ACCOUNT_API_URL", "\"${accountApiUrl.ifEmpty { "http://10.0.2.2:8787" }}\"") }
        getByName("release") {
            buildConfigField("String", "ACCOUNT_API_URL", "\"$accountApiUrl\"")
            if (releaseSigningReady) signingConfig = signingConfigs.getByName("release")
        }
        create("direct") {
            initWith(getByName("release"))
            matchingFallbacks += listOf("release")
        }
    }
    sourceSets {
        getByName("direct").java.srcDir("src/debug/java")
        getByName("direct").manifest.srcFile("src/release/AndroidManifest.xml")
        // External updater tests belong only to the builds that include the updater.
        maybeCreate("androidTestDirect").java.srcDir("src/androidTestDebug/java")
    }
}
dependencies {
    implementation(platform("com.google.firebase:firebase-bom:33.16.0"))
    implementation("com.google.firebase:firebase-auth")
    implementation("com.google.firebase:firebase-firestore")
    implementation(platform("androidx.compose:compose-bom:2025.04.01"))
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.8.7")
    implementation("androidx.webkit:webkit:1.14.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    debugImplementation("androidx.compose.ui:ui-tooling")
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test:runner:1.6.2")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
}

// Never silently deliver an unsigned build or a release pointed at a local emulator URL.
tasks.matching { it.name in setOf("assembleRelease", "bundleRelease", "assembleDirect") }.configureEach {
    doFirst {
        check(releaseSigningReady) { "Run tools/Setup-ReleaseSigning.ps1 first. Signing files stay outside Git." }
        check(accountApiUrl.startsWith("https://")) { "Set PUSULA_ACCOUNT_API_URL to the existing HTTPS service for release builds." }
    }
}

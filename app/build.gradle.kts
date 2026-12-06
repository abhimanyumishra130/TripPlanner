plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

android {
    namespace = "com.tripplanner.app"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.tripplanner.app"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
    }
}
dependencies {
    // Feature UI modules
    implementation(projects.feature.search.ui)
    implementation(projects.feature.recommendation.ui)

    // Feature data modules: makes their Hilt bindings available
    implementation(projects.feature.search.data)
    implementation(projects.feature.recommendation.data)

    // Domain model used at the navigation boundary
    implementation(projects.feature.search.domain)

    // Core
    implementation(projects.core.common)
    implementation(projects.core.network)

    // Android and Compose
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui.tooling.preview)

    // Navigation
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.hilt.navigation.compose)

    // Lifecycle
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)

    // Hilt
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)

    // Hilt integration with Navigation Compose
    implementation("androidx.hilt:hilt-navigation-compose:1.2.0")

    debugImplementation(libs.androidx.compose.ui.tooling)
}
plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.plugin.compose")
}
android {
    namespace = "com.rmztech.commerce.feature.notifications"
    compileSdk { version = release(37) }
    defaultConfig { minSdk = 26 }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures { compose = true }
}
dependencies {
    implementation(project(":domain"))
    implementation(libs.kotlinxCoroutinesAndroid)
    implementation(libs.pagingCommon)
    implementation(platform(libs.composeBom))
    implementation(libs.material3)
    implementation(libs.materialIconsCore)
    implementation(libs.foundation)
    implementation(libs.lifecycleViewmodelKtx)
    implementation(project(":presentation"))
}

kotlin { compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) } }

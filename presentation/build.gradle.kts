plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.plugin.compose")
}
android {
    namespace = "com.rmztech.commerce.presentation"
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
}
dependencies {
    api(project(":core:designsystem"))
    api(project(":core:common"))
    api(libs.lifecycleViewmodelCompose)
    api(libs.lifecycleRuntimeCompose)
    api(libs.pagingCompose)
}

kotlin { compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) } }

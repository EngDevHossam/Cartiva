plugins {
    id("com.android.library")
}
android {
    namespace = "com.rmztech.commerce.data"
    compileSdk { version = release(37) }
    defaultConfig { minSdk = 26 }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
dependencies {
    implementation(project(":domain"))
    implementation(project(":core:common"))
    implementation(project(":core:network"))
    implementation(project(":core:database"))
    implementation(libs.kotlinxCoroutinesAndroid)
}

dependencies {
    implementation(libs.datastorePreferences)
    implementation(libs.converterGson)
    implementation(libs.roomRuntime)
    implementation(libs.roomKtx)
}

kotlin { compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) } }

dependencies { implementation(project(":core:security")) }

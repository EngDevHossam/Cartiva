plugins { id("com.android.library") }
android {
    namespace = "com.rmztech.commerce.datastore"
    compileSdk { version = release(37) }
    defaultConfig { minSdk = 26 }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
}
kotlin { compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) } }
dependencies {
    implementation(libs.kotlinxCoroutinesAndroid)
    implementation(libs.datastorePreferences)
    implementation(project(":domain"))
    implementation(project(":core:security"))
}

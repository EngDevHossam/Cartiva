plugins {
    id("com.google.devtools.ksp")
    id("com.google.dagger.hilt.android")
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}
android {
    namespace = "com.rmztech.commerce"
    compileSdk { version = release(37) }
    defaultConfig {
        applicationId = "com.rmztech.commerce"
        minSdk = 26
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        targetSdk = 37
        versionCode = 5
        versionName = "4.0"
    }
    buildTypes {
        create("benchmark") {
            initWith(getByName("release"))
            signingConfig = signingConfigs.getByName("debug")
            matchingFallbacks += "release"
            isDebuggable = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures { compose = true; buildConfig = true }
}
dependencies {
    androidTestImplementation(platform(libs.composeBom))
    androidTestImplementation(libs.uiTestJunit4)
    androidTestImplementation(libs.androidxJunit)
    androidTestImplementation(libs.runner)
    implementation(project(":domain"))
    implementation(platform(libs.composeBom))
    implementation(libs.material3)
    implementation(libs.materialIconsCore)
    implementation(libs.foundation)
    implementation(libs.activityCompose)
    implementation(libs.navigationCompose)
    implementation(libs.lifecycleRuntimeCompose)
    implementation(libs.lifecycleViewmodelKtx)
    implementation(libs.converterGson)
}
dependencies {
    implementation(project(":presentation"))
    implementation(project(":feature:home"))
    implementation(project(":feature:search"))
    implementation(project(":feature:details"))
    implementation(project(":feature:wishlist"))
    implementation(project(":feature:cart"))
    implementation(project(":feature:delivery"))
    implementation(project(":feature:review"))
    implementation(project(":feature:confirmation"))
    implementation(project(":core:network"))
    implementation(project(":core:database"))
    implementation(project(":core:designsystem"))
    implementation(project(":core:common"))
    testImplementation(project(":core:testing"))
    implementation(project(":data"))
    implementation(libs.hiltAndroid)
    ksp(libs.hiltCompiler)
    implementation(libs.workRuntimeKtx)
    implementation(libs.profileinstaller)
    implementation(libs.roomRuntime)
    implementation(libs.pagingCommon)
    testImplementation(libs.robolectric)
    testImplementation(platform(libs.composeBom))
    testImplementation(libs.uiTestJunit4)
    testImplementation(libs.androidxJunit)
    testImplementation(libs.junit)
    implementation(libs.okhttp)
    testImplementation(libs.kotlinxCoroutinesTest)
    testImplementation(libs.mockwebserver)
}
android.testOptions.unitTests.isIncludeAndroidResources = true

kotlin { compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) } }

dependencies {
    implementation(project(":feature:auth"))
    implementation(project(":feature:onboarding"))
    implementation(project(":feature:categories"))
    implementation(project(":feature:profile"))
    implementation(project(":feature:settings"))
    implementation(project(":feature:orders"))
    implementation(project(":feature:notifications"))
    implementation(project(":feature:payment"))
    implementation(project(":core:security"))
    implementation(project(":core:datastore"))
}

dependencies { implementation(project(":core:navigation")); implementation(project(":core:analytics")) }

plugins { kotlin("jvm") }
kotlin { jvmToolchain(17) }
dependencies {
    implementation(libs.converterGson)
    implementation(project(":core:common"))
}

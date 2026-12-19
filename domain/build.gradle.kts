plugins { kotlin("jvm"); `java-library` }
kotlin { jvmToolchain(17) }
dependencies { testImplementation(libs.junit) }
dependencies {
    implementation(libs.kotlinxCoroutinesCore)
    testImplementation(libs.kotlinxCoroutinesTest)
    testImplementation(libs.mockk)
    testImplementation(libs.turbine)
}

// Load MockK's instrumentation agent at JVM startup for environments without dynamic attach.
val mockAgent by configurations.creating
dependencies { mockAgent(libs.byteBuddyAgent) { isTransitive = false } }
tasks.test {
    val agent = mockAgent.singleFile
    jvmArgs("-javaagent:$agent")
}

dependencies { api(project(":core:model")) }

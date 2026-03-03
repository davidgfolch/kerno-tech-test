plugins {
    kotlin("jvm") version "2.3.0"
    kotlin("plugin.serialization") version "2.3.0"
    application
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("ai.koog:koog-agents-jvm:0.6.3")
    runtimeOnly("ai.koog:prompt-executor-ollama-client:0.6.3")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.10.1") // Koog recommends 1.10.2 but this is stable enough if not found
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.8.0")
    implementation("com.github.ajalt.clikt:clikt:4.4.0") // CLI arg parsing
}

application {
    mainClass.set("ai.testSuggest.MainKt")
}

kotlin {
    jvmToolchain(21)
}

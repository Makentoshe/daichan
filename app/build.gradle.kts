plugins {
    id("buildsrc.plugin.convention.kotlin-jvm")

    kotlin("plugin.serialization") version "2.2.21"
}

dependencies {
    implementation("org.apache.commons:commons-compress:1.28.0")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.9.0")
}

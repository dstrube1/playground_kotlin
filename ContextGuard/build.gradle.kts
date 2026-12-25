// using the IntelliJ Platform Gradle Plugin 2.x DSL

plugins {
    id("java")
    kotlin("jvm") version "2.1.0"
    id("org.jetbrains.intellij.platform") version "2.2.1"
}

group = "com.contextguard"
version = "0.1.0"

repositories {
    mavenCentral()
    intellijPlatform {
        defaultRepositories()
    }
}

dependencies {
    intellijPlatform {
        intellijIdeaCommunity("2024.3")
        pluginVerifier()
    }
    testImplementation(kotlin("test"))
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(24))
    }
}

kotlin {
    jvmToolchain(24)
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_23)
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.release.set(23)
}

intellijPlatform {
    pluginConfiguration {
        id = "com.contextguard.plugin"
        name = "ContextGuard Agent"
        version = project.version.toString()
        ideaVersion {
            sinceBuild = "243"
        }
    }
}

//(Tip: If you don't have 2024.3 cached locally, change "2024.3" to match the IntelliJ version you already have installed or run ./gradlew runIde to download it.)
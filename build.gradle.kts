import org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

plugins {
    kotlin("jvm") version "2.4.21"
    kotlin("kapt") version "2.4.21"
    application
    jacoco
}

group = "nl.jackploeg"
version = "1.0"

repositories {
    mavenCentral()
}

dependencies {
    // main dependencies
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin:2.23.0")
    implementation("io.arrow-kt:arrow-core:2.2.3")
    implementation("org.apache.commons:commons-text:1.15.0")
    implementation("org.apache.commons:commons-math3:3.6.1")
    implementation("org.apache.commons:commons-geometry-core:1.0")
    implementation("org.apache.commons:commons-geometry-euclidean:1.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.11.0")
    implementation("tools.aqua:z3-turnkey:4.14.1")
    implementation("org.jgrapht:jgrapht-core:1.5.3")
    implementation("org.ejml:ejml-all:0.46.1")

    // used for generating skeletons
    implementation("com.squareup:kotlinpoet:2.4.0")

    // dependency injection library and annotation procressing
    implementation("com.google.dagger:dagger:2.60.1")
    kapt("com.google.dagger:dagger-compiler:2.60.1")
    kaptTest("com.google.dagger:dagger-compiler:2.60.1")

    // test libraries
    testImplementation(kotlin("test"))
    testImplementation("org.junit.jupiter:junit-jupiter:6.1.3")
}

tasks.test {
    useJUnitPlatform()
    testLogging {
        events("SKIPPED", "FAILED", "STANDARD_OUT", "STANDARD_ERROR")
        exceptionFormat = FULL
    }
    finalizedBy(tasks.jacocoTestReport)
    maxParallelForks = ((Runtime.getRuntime().availableProcessors() / 3.0) * 2.0).toInt()
}
tasks.jacocoTestReport {
    dependsOn(tasks.test)
    reports {
        html.required.set(true)
        xml.required.set(true)
    }
    classDirectories.setFrom(files(classDirectories.files.map {
        fileTree(it) {
            exclude("**/skeleton/**", "**/Application*")
        }
    }))
}

tasks.withType<KotlinCompile> {
    compilerOptions.jvmTarget.set(JvmTarget.JVM_17)
}

jacoco {
    toolVersion = "0.8.15"
}

sourceSets {
    test {
        java {
            setSrcDirs(listOf("build/generated/source/kapt/test"))
        }
    }
}

application {
    mainClass.set("nl.jackploeg.aoc.Application")
}

tasks.named<JavaExec>("run") {
    standardInput = System.`in`
}

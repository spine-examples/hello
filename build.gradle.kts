/*
 * Copyright 2026 CodeMatters, Lda.
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file
 * except in compliance with the License. You may obtain a copy of the License at
 *
 * https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software distributed under
 * the License is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND,
 * either express or implied. See the License for the specific language governing permissions
 * and limitations under the License.
 */

import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    java
    // The Spine CoreJvm Gradle plugin uses Kotlin Symbol Processing, which requires
    // the Kotlin plugin, even if a project is written in Java.
    kotlin("jvm") version "2.4.21"
    id("io.spine.core-jvm") version "2.0.0-SNAPSHOT.132"
}

val spineVersion = "2.0.0-SNAPSHOT.1083"
val junitVersion = "6.1.3"

group = "io.spine.helloworld"
version = spineVersion

dependencies {
    implementation("io.spine:spine-server:$spineVersion")

    testImplementation("io.spine.tools:server-testlib:$spineVersion")
    testImplementation("org.junit.jupiter:junit-jupiter-api:$junitVersion")
    testRuntimeOnly("org.junit.jupiter:junit-jupiter-engine:$junitVersion")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:$junitVersion")
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_17
    }
}

tasks.test {
    useJUnitPlatform {
        includeEngines("junit-jupiter")
    }
}

// The task for running example application from the command line.
tasks.register<JavaExec>("sayHello") {
    mainClass = "io.spine.helloworld.Example"
    classpath = sourceSets.main.get().runtimeClasspath
}

/**
 * The task for composite builds to build this example.
 *
 * This build task is not a part of the example. It is used by the composite build of
 * the spine.io project which includes this project for embedding the source code of
 * this example into the site.
 */
tasks.register<GradleBuild>("buildAll") {
    tasks = listOf("build")
}

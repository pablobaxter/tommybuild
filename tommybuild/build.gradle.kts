/*
 * Copyright 2026 Frybits
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *     http://www.apache.org/licenses/LICENSE-2.0
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

plugins {
    kotlin("jvm")
    `java-gradle-plugin`
    `jvm-test-suite`
    id("com.vanniktech.maven.publish")
    kotlin("plugin.serialization")
}

testing {
    @Suppress("UnstableApiUsage", "unused")
    suites {
        val test by getting(JvmTestSuite::class) {
            useKotlinTest()
        }

        val functionalTest by registering(JvmTestSuite::class) {
            useKotlinTest()
        }
    }
}

// Special thanks to https://github.com/melix/jmh-gradle-plugin/blob/master/build-logic/src/main/kotlin/me.champeau.convention-funcTest.gradle.kts
val pluginsUnderTest by configurations.registering

gradlePlugin {
    plugins {
        // Base plugin
        register("tommybuildPlugin") {
            id = "com.frybits.tommybuild"
            implementationClass = "com.frybits.tommybuild.gradle.plugins.TommyBuildPlugin"
        }
    }

    // These functional tests are performing actual Gradle builds, and aren't automatically added by the testing suite. Adding here instead.
    testSourceSets(sourceSets.getByName("functionalTest"))
}

dependencies {
    compileOnly(gradleApi())
    compileOnly(gradleKotlinDsl())

    implementation(project(":core"))

    implementation(libs.kotlinx.serialization.core)
    implementation(libs.bundles.kotlinx.toml)
}

kotlin {
    explicitApi()
}

tasks.withType<ValidatePlugins>().configureEach {
    enableStricterValidation.set(true)
}

// Add in the classpaths the functional tests will expect
tasks.withType<PluginUnderTestMetadata>().configureEach {
    pluginClasspath.from(pluginsUnderTest)
}

// Checks should include all tests
tasks.check {
    dependsOn("functionalTest")
}

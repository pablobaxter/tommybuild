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

package com.frybits.tommybuild.gradle.plugins

import com.frybits.tommybuild.core.BuildFile
import com.frybits.tommybuild.core.extensions.TommyBuildExtension
import dev.eav.tomlkt.Toml
import dev.eav.tomlkt.decodeFromString
import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.modules.EmptySerializersModule
import kotlinx.serialization.serializer
import org.gradle.api.Plugin
import org.gradle.api.initialization.Settings
import org.gradle.kotlin.dsl.create

/**
 * Entry plugin for TommyBuild.
 *
 * id: com.frybits.plugin
 */
internal class TommyBuildPlugin : Plugin<Settings> {

    @OptIn(InternalSerializationApi::class)
    override fun apply(target: Settings): Unit = target.run {
        println("Blah")
        val tommyBuild = extensions.create<TommyBuildExtension>("tommyBuild")

        gradle.settingsEvaluated {

            val results = tommyBuild.registeredConfigurers.getOrElse(emptyList())

            @Suppress("UnstableApiUsage")
            gradle.lifecycle.beforeProject {
                results.forEach { result ->
                    val buildFile = it.providers.fileContents(it.layout.projectDirectory.file("build.toml"))
                        .asText
                        .map { Toml { ignoreUnknownKeys = true }.decodeFromString(result.serializer, it) }.orNull ?: return@forEach

                    result.applyPlugins(buildFile)
                }
            }

            @Suppress("UnstableApiUsage")
            gradle.lifecycle.afterProject {

            }
        }
    }
}

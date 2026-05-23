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

import com.frybits.tommybuild.core.BasicBuildFile
import com.frybits.tommybuild.core.BuildFile
import dev.eav.tomlkt.Toml
import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.decodeFromString
import org.gradle.api.Plugin
import org.gradle.api.initialization.Settings

internal val toml = Toml { ignoreUnknownKeys = true }

/**
 * Entry plugin for TommyBuild.
 *
 * id: com.frybits.tommybuild
 */
public class TommyBuildPlugin : Plugin<Settings> {

    @OptIn(InternalSerializationApi::class)
    override fun apply(target: Settings): Unit = target.run {
        @Suppress("UnstableApiUsage")
        gradle.lifecycle.beforeProject { project ->
            with(project) {
                val buildFileContents = providers.fileContents(layout.projectDirectory.file("build.toml")).asText
                val buildFile = buildFileContents.map { toml.decodeFromString<BasicBuildFile>(it) }.orNull ?: return@with

                buildFile.plugins.forEach {
                    val tommyBuildPlugin = (plugins.apply(it) as? TommyBuildProjectPlugin<out BuildFile>) ?: return@forEach

                    tommyBuildPlugin.beforeProject(buildFileContents)
                }
            }
        }

        @Suppress("UnstableApiUsage")
        gradle.lifecycle.afterProject { project ->
            with(project) {
                val buildFileContents = providers.fileContents(layout.projectDirectory.file("build.toml")).asText
                val buildFile = buildFileContents.map { toml.decodeFromString<BasicBuildFile>(it) }.orNull ?: return@with

                buildFile.plugins.forEach {
                    val tommyBuildPlugin = (plugins.getPlugin(it) as? TommyBuildProjectPlugin<out BuildFile>) ?: return@forEach

                    tommyBuildPlugin.afterProject(buildFileContents)
                }
            }
        }
    }
}

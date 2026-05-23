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
import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.serializer
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.provider.Provider
import kotlin.reflect.KClass

/**
 * Abstract plugin class that handles deserialization and emitting of given build file class.
 * This implements the [Plugin] interface with a generic type of [Project].
 *
 */
public abstract class TommyBuildProjectPlugin<B: BuildFile> : Plugin<Project> {

    /**
     * Class to deserialize to. This must be annotated with [kotlinx.serialization.Serializable].
     */
    public abstract val kClass: KClass<B>

    @OptIn(InternalSerializationApi::class)
    internal fun beforeProject(buildFileContents: Provider<String>) {
        onBeforeProject(
            buildFileContents.map {
                toml.decodeFromString(kClass.serializer(), it)
            }.orNull ?: return
        )
    }

    /**
     * This is run before the project is configured. This will run before any `build.gradle` file.
     * It is safe to apply other plugins at this point, though not all extensions will be available, such as [org.gradle.api.artifacts.VersionCatalogsExtension].
     */
    public abstract fun onBeforeProject(buildFile: B)

    @OptIn(InternalSerializationApi::class)
    internal fun afterProject(buildFileContents: Provider<String>) {
        onAfterProject(
            buildFileContents.map {
                toml.decodeFromString(kClass.serializer(), it)
            }.orNull ?: return
        )
    }

    /**
     * This is run after the `build.gradle` file. Plugins ARE NOT safe to apply here, but task/extension configurations can occur here.
     */
    public abstract fun onAfterProject(buildFile: B)
}

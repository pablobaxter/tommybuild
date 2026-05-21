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

package com.frybits.tommybuild.core

import kotlinx.serialization.DeserializationStrategy

/**
 * Configures the projects with the given build file
 */
public interface Configurer<out T: BuildFile> {

    /**
     * The type this configurer should deserialize the build file to.
     */
    public val serializer: DeserializationStrategy<T>

    /**
     * Applies plugins required based on build file
     */
    public fun applyPlugins(buildFile: @UnsafeVariance T)

    /**
     * Configures the current project based on the provided build file
     */
    public fun configureBuild(buildFile: @UnsafeVariance T)
}

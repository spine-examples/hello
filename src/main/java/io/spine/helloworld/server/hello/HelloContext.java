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

package io.spine.helloworld.server.hello;

import io.spine.server.BoundedContext;
import io.spine.server.BoundedContextBuilder;

/**
 * Provides {@link BoundedContextBuilder} for the Hello Context.
 */
public final class HelloContext {

    /** The name of the Context. */
    private static final String NAME = "Hello";

    /** Prevents instantiation of this utility class. */
    private HelloContext() {
    }

    /**
     * Creates new instance of the Hello Context builder.
     */
    public static BoundedContextBuilder newBuilder() {
        return BoundedContext
                .singleTenant(NAME)
                .add(Console.class);
    }
}

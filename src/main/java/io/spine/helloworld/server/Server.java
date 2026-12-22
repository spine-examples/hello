/*
 * Copyright 2024, TeamDev. All rights reserved.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Redistribution and use in source and/or binary forms, with or without
 * modification, must retain the above copyright notice and the following
 * disclaimer.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS
 * "AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT
 * LIMITED TO, THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR
 * A PARTICULAR PURPOSE ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT
 * OWNER OR CONTRIBUTORS BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL,
 * SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT
 * LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF USE,
 * DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON ANY
 * THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
 * (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
 * OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */

package io.spine.helloworld.server;

import io.spine.base.Identifier;
import io.spine.environment.DefaultMode;
import io.spine.helloworld.server.hello.HelloContext;
import io.spine.server.Application;
import io.spine.server.NodeId;
import io.spine.server.ServerEnvironment;
import io.spine.server.delivery.Delivery;
import io.spine.server.storage.memory.InMemoryStorageFactory;
import io.spine.server.transport.memory.InMemoryTransportFactory;

import java.io.IOException;

import static io.spine.server.Server.inProcess;

/**
 * Backend implementation of the Hello Context.
 */
public final class Server {

    private final Application application;
    private final io.spine.server.Server server;

    /**
     * Creates the application with the Hello Context, and the in-process server
     * with the passed name which exposes the application.
     */
    public Server(String serverName) {
        this.application = Application.newBuilder()
                .setServerEnvironment(createEnvironment())
                .add(HelloContext.newBuilder())
                .build();
        this.server = inProcess(serverName)
                .setApplication(application)
                .build();
    }

    /**
     * Creates the server-side environment for non-testing mode.
     *
     * <p>We use in-memory implementations (that are typically used in tests) to simplify this
     * example application. Real applications would use implementations that correspond
     * to their environments.
     */
    private static ServerEnvironment createEnvironment() {
        var nodeId = NodeId.newBuilder()
                .setValue(Identifier.newUuid())
                .build();
        var storageFactory = InMemoryStorageFactory.newInstance();
        return ServerEnvironment.newBuilder()
                .under(DefaultMode.class, env -> {
                    env.use(storageFactory);
                    env.use(Delivery.localAsync(nodeId, storageFactory));
                    env.use(InMemoryTransportFactory.newInstance());
                })
                .build();
    }

    /**
     * Starts the server.
     */
    public void start() throws IOException {
        server.start();
    }

    /**
     * Shuts down the server and then closes the application it exposes.
     */
    public void shutdown() {
        server.shutdown();
        application.close();
    }
}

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

package io.spine.helloworld.client;

import io.spine.base.EventMessage;
import io.spine.client.Subscription;
import io.spine.helloworld.hello.command.Print;
import io.spine.helloworld.hello.event.Printed;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import static io.spine.client.Client.inProcess;
import static io.spine.type.Json.toCompactJson;
import static java.lang.String.format;

/**
 * A simple client that sends the {@link Print} command to the Hello server, subscribes to
 * the resulting events, and prints them as they arrive.
 */
public final class Client {

    private final io.spine.client.Client client;

    public Client(String serverName) {
        this.client = inProcess(serverName)
                .shutdownTimeout(2, TimeUnit.SECONDS)
                .build();
    }

    /**
     * Sends the {@link Print} command to the server subscribing to resulting event.
     *
     * @implNote The event may arrive before {@code post()} returns the subscription.
     *         So, we pass the subscription to the event handler as a future. This way
     *         the subscription is cancelled as soon as both the event and the subscription
     *         are available, whichever comes first.
     */
    public void sendCommand() {
        String userName = System.getProperty("user.name");
        Print commandMessage =
                Print.newBuilder()
                     .setUsername(userName)
                     .setText("Hello World!")
                     .build();
        var futureSubscription = new CompletableFuture<Subscription>();
        var subscription =
                client.asGuest()
                      .command(commandMessage)
                      .observe(Printed.class, event -> onPrinted(event, futureSubscription))
                      .post();
        // The subscription is `null` if the server refused the command.
        if (subscription != null) {
            futureSubscription.complete(subscription);
        }
    }

    /**
     * Prints the passed event and cancels the subscription which delivered it.
     *
     * @implNote Since we expect only one event produced in response to the {@link Print}
     *         command, we cancel the subscription as the event arrives.
     */
    private void onPrinted(Printed event, CompletableFuture<Subscription> subscription) {
        printEvent(event);
        subscription.thenAccept(s -> client.subscriptions().cancel(s));
    }

    /**
     * Prints the JSON form of the passed event message to the console.
     */
    private void printEvent(EventMessage e) {
        String out = format(
                "The client received the event: %s%s",
                e.getClass()
                 .getName(),
                toCompactJson(e)
        );
        System.out.println(out);
    }

    /**
     * Tests if the client finished cancelling active subscriptions.
     */
    public boolean isDone() {
        return client
                .subscriptions()
                .isEmpty();
    }

    /**
     * Closes the client, performing all necessary cleanups.
     */
    public void close() {
        client.close();
    }
}

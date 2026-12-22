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

import io.spine.helloworld.hello.command.Print;
import io.spine.helloworld.hello.event.Printed;
import io.spine.server.command.Assign;
import io.spine.server.procman.ProcessManager;

import static java.lang.String.format;

/**
 * This Process Manager handles the {@linkplain Print printing} commands.
 */
final class Console extends ProcessManager<String, Output, Output.Builder> {

    /**
     * Handles the printing command.
     *
     * <p>
     * <ol>
     *    <li>Updates the state of the process by adding the passed text.
     *    <li>Prints the text to the system output.
     *    <li>Emits the event on the fact.
     * </ol>
     */
    @Assign
    Printed handle(Print command) {
        String username = command.getUsername();
        String text = command.getText();
        builder().setUsername(username)
                 .addLines(text);
        println(username, text);
        return Printed.newBuilder()
                .setUsername(username)
                .setText(command.getText())
                .build();
    }

    /**
     * Prints the passed text to console.
     */
    @SuppressWarnings("UseOfSystemOutOrSystemErr")
    private void println(String userName, String text) {
        String output = format("[%s] %s", userName, text);
        System.out.println(output);
    }
}

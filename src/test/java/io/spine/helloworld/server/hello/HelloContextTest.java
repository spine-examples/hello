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
import io.spine.server.BoundedContextBuilder;
import io.spine.testing.server.blackbox.ContextAwareTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static io.spine.testing.TestValues.randomString;

@DisplayName("Hello context should")
class HelloContextTest extends ContextAwareTest {

    @Override
    protected BoundedContextBuilder contextBuilder() {
        return HelloContext.newBuilder();
    }

    @Nested
    @DisplayName("handle the `Print` command")
    class PrintCommand {

        private Print command;

        @BeforeEach
        void sendCommand() {
            command = Print.newBuilder()
                    .setUsername(randomString())
                    .setText(randomString())
                    .build();
            context().receivesCommand(command);
        }

        @Test @DisplayName("emitting the `Printed` event")
        void event() {
            Printed expected = Printed.newBuilder()
                    .setUsername(command.getUsername())
                    .setText(command.getText())
                    .build();
            context().assertEvent(expected);
        }

        @Test @DisplayName("updating the `Console` entity")
        void entity() {
            Output expected = Output.newBuilder()
                    .setUsername(command.getUsername())
                    .addLines(command.getText())
                    .build();
            context().assertState(command.getUsername(), expected);
        }
    }
}

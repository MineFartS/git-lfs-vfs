// MineFartS/soundcard-vlan
// Copyright (c) 2026 Phil Hunt <philiphuntiv@gmail.com>
// SPDX-License-Identifier: MIT
package vfs;

import org.zeroturnaround.exec.ProcessExecutor;

import java.util.concurrent.TimeoutException;
import java.nio.charset.StandardCharsets;
import java.io.IOException;

public final class WIN {

    public static String runScript(String... lines) throws RuntimeException {
        String script = String.join(" && ", lines);
        return run(script);
    }

    public static String run(String... command) throws RuntimeException {
        try {
            return new ProcessExecutor()
                .command(command)
                .readOutput(true)
                .redirectOutputAlsoTo(System.out)
                .redirectErrorAlsoTo(System.err)
                .exitValueNormal() // Throws InvalidExitValueException if exit code != 0
                .execute()
                .outputString(StandardCharsets.UTF_8.name());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(String.join(" ", command), e);
        } catch (IOException | TimeoutException e) {
            throw new RuntimeException(String.join(" ", command), e);
        }
    }

}

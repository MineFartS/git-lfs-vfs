// MineFartS/soundcard-vlan
// Copyright (c) 2026 Phil Hunt <philiphuntiv@gmail.com>
// SPDX-License-Identifier: MIT
package vfs;

import org.zeroturnaround.exec.ProcessExecutor;

import java.util.concurrent.TimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.function.UnaryOperator;
import java.io.IOException;

public final class WIN {

    public static String run(String... command) throws RuntimeException {
        return run(
            pe -> pe.redirectOutputAlsoTo(System.out).redirectErrorAlsoTo(System.err),
            command
        );
    }

    public static String runH(String... command) throws RuntimeException {
        return run(pe -> pe, command);
    }

    public static String run(
        UnaryOperator<ProcessExecutor> mod,
        String... command
    ) throws RuntimeException {
        try {

            var pe = new ProcessExecutor()
                .command(command)
                .readOutput(true);

            pe = mod.apply(pe);

            return pe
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

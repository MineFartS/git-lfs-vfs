// MineFartS/soundcard-vlan
// Copyright (c) 2026 Phil Hunt <philiphuntiv@gmail.com>
// SPDX-License-Identifier: MIT
package vfs;

import static org.apache.commons.text.StringEscapeUtils.escapeXSI;
import org.apache.commons.text.StringEscapeUtils;

import org.zeroturnaround.exec.ProcessExecutor;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeoutException;
import java.util.stream.Collectors;
import java.util.Arrays;

public final class WSL {

    public static boolean hasPkg(String name) {
        String cmd = "command -v " + escapeXSI(name) + " || true";
        return !run(cmd).trim().isEmpty();
    }

    public static void addPkg(String name) {
        runScript(
            "apt-get update",
            "DEBIAN_FRONTEND=noninteractive apt-get install -y " + escapeXSI(name)
        );
    }

    public static void addPkg(String name, String url) {
        runScript(
            "mkdir -p ~/.local/bin",
            "curl -fL# " + escapeXSI(url) + " | tar -xzv -C ~/.local/bin " + escapeXSI(name),
            "chmod +x ~/.local/bin/" + escapeXSI(name)
        );
    }

    public static String runScript(String... lines) throws RuntimeException {
        String script = String.join(" && ", lines);
        return run(script);
    }
        
    public static String run(String... command) throws RuntimeException {
        String joined = Arrays.stream(command)
            .map(StringEscapeUtils::escapeXSI)
            .collect(Collectors.joining(" "));
        return run(joined);
    }

    public static String run(String command) throws RuntimeException {

        String[] cmd = {
            "wsl.exe",
            "-d", "Ubuntu",
            "-u", "root",
            "-e", "bash",
            "-lic", command
        };

        try {
            return new ProcessExecutor()
                .command(cmd)
                .readOutput(true)
                .redirectOutputAlsoTo(System.out)
                .redirectErrorAlsoTo(System.err)
                .exitValueNormal() // Throws InvalidExitValueException if exit code != 0
                .execute()
                .outputString(StandardCharsets.UTF_8.name());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(command, e);
        } catch (IOException | TimeoutException e) {
            throw new RuntimeException(command, e);
        }

    }

}

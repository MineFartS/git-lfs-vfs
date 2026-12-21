// MineFartS/soundcard-vlan
// Copyright (c) 2026 Phil Hunt <philiphuntiv@gmail.com>
// SPDX-License-Identifier: MIT
package vfs;

import org.apache.commons.text.StringEscapeUtils;

import java.util.stream.Collectors;
import java.util.Arrays;

public final class WSL {

    public static boolean hasPkg(String name) {
        String r = run("command", "-v", name, "||", "true");
        return !r.trim().isEmpty();
    }

    public static void addPkg(String name) {
        run("apt-get", "update");
        run("DEBIAN_FRONTEND=noninteractive", "apt-get", "install", "-y", name);
    }

    public static void addPkg(String name, String url) {
        run("mkdir", "-p", "~/.local/bin");
        run("curl", "-fL#", url, "|", "tar", "-xzv", "-C", "~/.local/bin", name);
        run("chmod", "+x", "~/.local/bin/", name);
    }

    private static String[] parseCmd(String... command) {

        String joined = Arrays.stream(command)
            .map(StringEscapeUtils::escapeXSI)
            .collect(Collectors.joining(" "));

        return new String[] {
            "wsl.exe",
            "-d", "Ubuntu",
            "-u", "root",
            "-e", "bash",
            "-lic", joined
        };

    }

    public static String run(String... command) throws RuntimeException {
        return WIN.run(parseCmd(command));
    }

    public static String runH(String... command) throws RuntimeException {
        return WIN.runH(parseCmd(command));
    }

}

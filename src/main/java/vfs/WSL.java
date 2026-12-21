// MineFartS/soundcard-vlan
// Copyright (c) 2026 Phil Hunt <philiphuntiv@gmail.com>
// SPDX-License-Identifier: MIT
package vfs;

import org.zeroturnaround.exec.InvalidExitValueException;

import org.apache.commons.text.StringEscapeUtils;

import java.util.function.UnaryOperator;
import java.util.stream.Collectors;
import java.util.Arrays;

public final class WSL {

    private static final String usrbin = "/usr/local/bin/";

    public static boolean hasPkg(String name) {
        try {
            String r = runH("command", "-v", name);
            return !r.trim().isEmpty();
        } catch (InvalidExitValueException e) {
            return false;
        }
    }

    public static void addPkg(String name) {
        run("apt-get", "update");
        run("DEBIAN_FRONTEND=noninteractive", "apt-get", "install", "-y", name);
    }

    public static void addPkg(String name, String url) {
        run("mkdir", "-p", usrbin);
        runL("curl", "-fL#", url, "|", "tar", "-xzv", "-C", usrbin, name);
        run("chmod", "+x", usrbin + name);
    }

    private static String joinCmd(UnaryOperator<String> map, String... command) {
        return Arrays.stream(command)
            .map(map)
            .collect(Collectors.joining(" "));
    }

    private static String[] parseCmd(String... command) {
        return new String[] {
            "wsl.exe",
            "-d", "Ubuntu",
            "-u", "root",
            "-e", "bash",
            "-lic", joinCmd(StringEscapeUtils::escapeXSI, command)
        };
    }

    public static String runL(String... command) {
        return run("sh", "-c", joinCmd(s->s, command));
    }

    public static String runLH(String... command) {
        return runH("sh", "-c", joinCmd(s->s, command));
    }

    public static String run(String... command) throws RuntimeException {
        return WIN.run(parseCmd(command));
    }

    public static String runH(String... command) throws RuntimeException {
        return WIN.runH(parseCmd(command));
    }

}

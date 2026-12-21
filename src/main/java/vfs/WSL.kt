// MineFartS/soundcard-vlan
// Copyright (c) 2026 Phil Hunt <philiphuntiv@gmail.com>
// SPDX-License-Identifier: MIT
package vfs;

import org.zeroturnaround.exec.InvalidExitValueException;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

public object WSL {

    @JvmStatic
    fun writeFile(
        path: String,
        vararg lines: String,
    ) {
        val content = lines.joinToString("\n");
        val b64 = Base64.getEncoder().encodeToString(content.toByteArray(StandardCharsets.UTF_8))
        run("echo", b64, "|", "base64", "-d", ">", path, shell=true)
    }

    @JvmStatic
    fun hasPkg(name: String): Boolean =
        try {
            val r = run("command", "-v", name, hide=true);
            /* return */ r.trim().isNotEmpty();
        } catch (_: InvalidExitValueException) {
            /* return */ false;
        }

    @JvmStatic
    @JvmOverloads
    fun addPkg(
        name: String,
        url: String? = null,
    ) {
        if (url == null) {
            run("apt-get", "update");
            run("env", "DEBIAN_FRONTEND=noninteractive", "apt-get", "install", "-y", name);
        } else {
            run("mkdir", "-p", Path.BIN);
            run("curl", "-fL#", url, "|", "tar", "-xzv", "-C", Path.BIN, name, shell=true);
            run("chmod", "+x", Path.BIN + name);
        }
    }

    @JvmStatic
    @JvmOverloads
    fun run(
        vararg cmd: String,
        hide: Boolean = false,
        shell: Boolean = false,
        root: Boolean = true,
    ): String {

        val _cmd = if (shell) arrayOf("sh", "-c", WIN.joinCmd(*cmd))
                   else cmd;
        
        val _usr = if (root) arrayOf("-u", "root")
                   else emptyArray();

        return WIN.run(
            "wsl.exe",
            "-d", "Ubuntu",
            *_usr,
            "-e", "bash",
            "-lic", WIN.joinCmd(*_cmd, escape=true),
            hide = hide,
        );

    }
    
}

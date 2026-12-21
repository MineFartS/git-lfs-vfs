// MineFartS/soundcard-vlan
// Copyright (c) 2026 Phil Hunt <philiphuntiv@gmail.com>
// SPDX-License-Identifier: MIT
package vfs;

import org.zeroturnaround.exec.InvalidExitValueException;

public object WSL {

    private const val USR_BIN: String = "/usr/local/bin/";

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
            run("mkdir", "-p", USR_BIN);
            run("curl", "-fL#", url, "|", "tar", "-xzv", "-C", USR_BIN, name, shell=true);
            run("chmod", "+x", "$USR_BIN$name");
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

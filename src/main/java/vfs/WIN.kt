// MineFartS/soundcard-vlan
// Copyright (c) 2026 Phil Hunt <philiphuntiv@gmail.com>
// SPDX-License-Identifier: MIT
package vfs;

import org.zeroturnaround.exec.ProcessExecutor;

import org.apache.commons.text.StringEscapeUtils.escapeXSI;

import java.util.concurrent.TimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.function.UnaryOperator;
import java.io.IOException;

public object WIN {

    @JvmStatic
    @JvmOverloads
    fun joinCmd(
        vararg cmd: String,
        escape: Boolean = false,
    ): String {
        var map = if (escape) ::escapeXSI else null;
        return cmd.joinToString(" ", transform=map);
    }

    @JvmStatic
    @JvmOverloads
    fun run(
        vararg cmd: String,
        hide: Boolean = false,
    ): String =
        try {
            /* return */ ProcessExecutor().apply {
                command(*cmd)
                readOutput(true);
                if (!hide) {
                    redirectOutputAlsoTo(System.out)
                    redirectErrorAlsoTo(System.err)
                }
            }
            .exitValueNormal()
            .execute()
            .outputString(StandardCharsets.UTF_8.name());
        } catch (e: InterruptedException) {
            Thread.currentThread().interrupt();
            throw RuntimeException(joinCmd(*cmd), e);
        } catch (e: TimeoutException) {
            throw RuntimeException(joinCmd(*cmd), e);
        } catch (e: IOException) {
            throw RuntimeException(joinCmd(*cmd), e);
        }

}

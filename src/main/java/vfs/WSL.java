package vfs;

import org.zeroturnaround.exec.ProcessExecutor;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeoutException;

public final class WSL {

    public static String run(String command) throws RuntimeException {

        String[] cmd = {
            "wsl.exe",
            "-d", "Ubuntu",
            "-e", "bash",
            "-lic", command
        };

        try {
            return new ProcessExecutor()
                .command(cmd)
                .readOutput(true)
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

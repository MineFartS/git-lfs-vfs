// MineFartS/soundcard-vlan
// Copyright (c) 2026 Phil Hunt <philiphuntiv@gmail.com>
// SPDX-License-Identifier: MIT
package vfs;

import net.sourceforge.argparse4j.ArgumentParsers;
import net.sourceforge.argparse4j.inf.ArgumentParser;
import net.sourceforge.argparse4j.inf.Namespace;

public class MainApp {

    static String repo;
    static String mount;
    static String branch;

    static final String wslMount = "/mnt/lfs-vfs";
    static final String uncPath = "\\\\wsl.localhost\\Ubuntu\\mnt\\lfs-vfs";

    private static void parseArgs(String[] args) {

        ArgumentParser parser = ArgumentParsers.newFor("App").build()
            .defaultHelp(true)
            .description("Mount a repository branch.");

        parser.addArgument("-r", "--repo")
            .type(String.class)
            .required(true)
            .help("Path to the repository");

        parser.addArgument("-m", "--mount")
            .type(String.class)
            .required(true)
            .help("Target mount point");

        parser.addArgument("-b", "--branch")
            .setDefault("main")
            .help("Branch name to checkout");

        Namespace ns = parser.parseArgsOrFail(args);
        repo   = ns.getString("repo");
        mount  = ns.getString("mount");
        branch = ns.getString("branch");

    }

    private static void shutdownHook() {
        try { 
            WIN.run("net", "use", mount, "/delete", "/y");
            WSL.run("fusermount3", "-u", wslMount);
        } catch (RuntimeException ignored) {
            // NOP
        }
    }

    private static void ensureWslDeps() {

        if (!WSL.hasPkg("git-lfs")) {
            WSL.addPkg("git-lfs");
            WSL.run("git", "lfs", "install");
        }

        if (!WSL.hasPkg("fusermount3"))
            WSL.addPkg("fuse3");
        
        if (!WSL.hasPkg("git-lfs-fuse")) WSL.addPkg(
            "git-lfs-fuse",
            "https://github.com/git-lfs-fuse/git-lfs-fuse/releases/download/v0.0.1-alpha.6/git-lfs-fuse_Linux_x86_64.tar.gz"
        );

    }

    private static void mountFs() throws InterruptedException {

        shutdownHook();

        WSL.run("mkdir", "-p", wslMount);

        WSL.run(
            "git-lfs-fuse",
            "mount", repo, wslMount,
            "--branch", branch
        );

        // Expose the WSL mount on Windows
        WIN.run("net", "use", mount, uncPath);

    }

    public static void main(String[] args) throws Exception {

        parseArgs(args);

        ensureWslDeps();

        // Register shutdown for Ctrl+C
        Runtime.getRuntime().addShutdownHook(new Thread(MainApp::shutdownHook));
        
        mountFs();

        System.out.println("Mounted " + repo + " (" + branch + ") at " + mount);
        System.out.println("Press Ctrl+C to unmount and exit.");

        Thread.currentThread().join();

    }

}

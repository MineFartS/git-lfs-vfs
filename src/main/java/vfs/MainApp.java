// MineFartS/soundcard-vlan
// Copyright (c) 2026 Phil Hunt <philiphuntiv@gmail.com>
// SPDX-License-Identifier: MIT
package vfs;

import net.sourceforge.argparse4j.ArgumentParsers;
import net.sourceforge.argparse4j.inf.ArgumentParser;
import net.sourceforge.argparse4j.inf.Namespace;

public class MainApp {

    public static void main(String[] args) throws Exception {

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
        String repo   = ns.getString("repo");
        String mount  = ns.getString("mount");
        String branch = ns.getString("branch");

        if (!WSL.hasPkg("git-lfs-fuse")) WSL.addPkg(
            "git-lfs-fuse",
            "https://github.com/git-lfs-fuse/git-lfs-fuse/releases/download/v0.0.1-alpha.6/git-lfs-fuse_Linux_x86_64.tar.gz"
        );

    }

}

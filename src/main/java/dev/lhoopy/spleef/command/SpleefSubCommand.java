package dev.lhoopy.spleef.command;

import org.bukkit.entity.Player;

interface SpleefSubCommand {
    String getName();

    String getUsage();

    String getDescription();

    void execute(Player player, String[] args);
}

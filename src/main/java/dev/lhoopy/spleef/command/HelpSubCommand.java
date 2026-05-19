package dev.lhoopy.spleef.command;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.Collection;

final class HelpSubCommand implements SpleefSubCommand {
    private final Collection<SpleefSubCommand> subCommands;

    HelpSubCommand(Collection<SpleefSubCommand> subCommands) {
        this.subCommands = subCommands;
    }

    @Override
    public String getName() {
        return "help";
    }

    @Override
    public String getUsage() {
        return "help";
    }

    @Override
    public String getDescription() {
        return "показать эту подсказку";
    }

    @Override
    public void execute(Player player, String[] args) {
        for (SpleefSubCommand subCommand : subCommands) {
            player.sendMessage(ChatColor.AQUA + "/spleef " + subCommand.getUsage()
                    + ChatColor.GRAY + " - " + subCommand.getDescription());
        }
    }
}

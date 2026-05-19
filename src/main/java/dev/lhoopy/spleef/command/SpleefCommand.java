package dev.lhoopy.spleef.command;

import dev.lhoopy.spleef.arena.ArenaManager;
import dev.lhoopy.spleef.stats.StatisticsService;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public class SpleefCommand implements CommandExecutor {
    private final Map<String, SpleefSubCommand> subCommands = new LinkedHashMap<>();

    public SpleefCommand(ArenaManager arenaManager, StatisticsService statsService) {
        register(new JoinSubCommand(arenaManager));
        register(new LeaveSubCommand(arenaManager));
        register(new ArenasSubCommand(arenaManager));
        register(new TopSubCommand(statsService));
        register(new HelpSubCommand(subCommands.values()));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Эту команду может использовать только игрок.");
            return true;
        }

        Player player = (Player) sender;

        if (args.length == 0) {
            subCommands.get("help").execute(player, new String[0]);
            return true;
        }

        SpleefSubCommand subCommand = subCommands.get(args[0].toLowerCase(Locale.ROOT));

        if (subCommand == null) {
            player.sendMessage(ChatColor.RED + "Неизвестная команда. Напиши /spleef help.");
            return true;
        }

        String[] subCommandArgs = Arrays.copyOfRange(args, 1, args.length);
        subCommand.execute(player, subCommandArgs);
        return true;
    }

    private void register(SpleefSubCommand subCommand) {
        subCommands.put(subCommand.getName().toLowerCase(Locale.ROOT), subCommand);
    }
}

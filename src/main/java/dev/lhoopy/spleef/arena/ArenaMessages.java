package dev.lhoopy.spleef.arena;

import org.bukkit.ChatColor;

import java.util.HashMap;
import java.util.Map;

class ArenaMessages {
    private final String arenaName;
    private final int minPlayers;
    private final int maxPlayers;
    private final Map<String, String> messages;

    ArenaMessages(String arenaName, int minPlayers, int maxPlayers, Map<String, String> messages) {
        this.arenaName = arenaName;
        this.minPlayers = minPlayers;
        this.maxPlayers = maxPlayers;
        this.messages = new HashMap<>(messages);
    }

    String get(String key, int playerCount) {
        String text = messages.get(key);

        if (text == null) {
            text = defaultMessage(key);
        }

        return ChatColor.translateAlternateColorCodes('&', text)
                .replace("{arena}", arenaName)
                .replace("{players}", String.valueOf(playerCount))
                .replace("{max}", String.valueOf(maxPlayers))
                .replace("{min}", String.valueOf(minPlayers));
    }

    private String defaultMessage(String key) {
        if (key.equals("join")) {
            return "&a{player} зашёл на арену {arena} ({players}/{max})";
        }

        if (key.equals("you-left")) {
            return "&eТы вышел с арены {arena}.";
        }

        if (key.equals("left")) {
            return "&e{player} вышел с арены.";
        }

        if (key.equals("quit")) {
            return "&e{player} вышел с сервера.";
        }

        if (key.equals("not-enough")) {
            return "&cОтсчёт отменён: не хватает игроков.";
        }

        if (key.equals("no-spawns")) {
            return "&cИгра отменена: точки появления не настроены.";
        }

        if (key.equals("countdown")) {
            return "&bИгра начнётся через {time} сек.";
        }

        if (key.equals("start")) {
            return "&aИгра началась!";
        }

        if (key.equals("you-eliminated")) {
            return "&cТы выбыл!";
        }

        if (key.equals("eliminated")) {
            return "&e{player} выбыл из игры.";
        }

        if (key.equals("winner")) {
            return "&6{winner} победил!";
        }

        if (key.equals("end")) {
            return "&7Игра закончилась.";
        }

        if (key.equals("shrink")) {
            return "&cАрена сужается!";
        }

        if (key.equals("shrink-bossbar")) {
            return "&cСужение арены через &f{time} сек.";
        }

        if (key.equals("snowball-found")) {
            return "&bТы нашёл снежок!";
        }

        return key;
    }
}

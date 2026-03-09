package org.quen.qnlevel.util;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.List;

public final class MessageUtil {
    public static void sendRawMessage(Player player, String message) {
        if (player != null) {
            player.sendRawMessage(message.replace("&", "§"));
        } else {
            Bukkit.getConsoleSender().sendMessage(message.replace("&", "§"));
        }
    }
    public static void sendRawMessage(Player player, List<String> messages) {
        for (String message : messages) {
            if (player != null) {
                player.sendRawMessage(message.replace("&", "§"));
            } else {
                Bukkit.getConsoleSender().sendMessage(message.replace("&", "§"));
            }
        }
    }
}

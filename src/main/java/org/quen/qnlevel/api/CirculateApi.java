package org.quen.qnlevel.api;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitScheduler;

import java.util.HashMap;
import java.util.Map;

@SuppressWarnings("ALL")
public class CirculateApi implements Listener {
    private static boolean listener = false;
    private static final Map<String, Player> players = new HashMap<>();
    private static final BukkitScheduler bukkitScheduler = Bukkit.getScheduler();

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerJoinEvent(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        players.put(player.getUniqueId().toString(), player);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerQuitEvent(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        players.remove(player.getUniqueId().toString());
    }

    public static Map<String, Player> getPlayers() {
        return players;
    }

    public static void runTaskTimer(Plugin main, Runnable runnable, long delay) {
        if (!listener) {
            main.getServer().getPluginManager().registerEvents(new CirculateApi(), main);
            listener = true;
        }
        bukkitScheduler.runTaskTimer(main, () -> {
            try {
                runnable.run();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }, 0L, delay);
    }

    public static void runTaskTimerAsynchronously(Plugin main, Runnable runnable, long delay) {
        if (!listener) {
            main.getServer().getPluginManager().registerEvents(new CirculateApi(), main);
            listener = true;
        }
        bukkitScheduler.runTaskTimerAsynchronously(main, () -> {
            try {
                runnable.run();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }, 0L, delay);
    }

    public static void unloadedTimeRun(Plugin main) {
        bukkitScheduler.cancelTasks(main);
    }
}

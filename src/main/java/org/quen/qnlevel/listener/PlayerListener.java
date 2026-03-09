package org.quen.qnlevel.listener;

import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerExpChangeEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.quen.qnlevel.Config;
import org.quen.qnlevel.QNLevel;
import org.quen.qnlevel.manager.PlayerManager;
import org.quen.qnlevel.object.LevelObject;
import org.quen.qnlevel.object.PlayerObject;
import org.quen.qnlevel.sql.LinkUtil;
import org.quen.qnlevel.util.MessageUtil;

public class PlayerListener implements Listener {

    @EventHandler
    public void onEntityDeath(EntityDeathEvent event) {
        if (event.getEntity() instanceof Player) {
            if (!Config.config.getBoolean("originalExpDrop")) {
                event.setDroppedExp(0);
            }
        }
    }

    @EventHandler
    public void onPlayerJoinEvent(PlayerJoinEvent event) {
        Bukkit.getScheduler().runTaskAsynchronously(QNLevel.main, () -> {
            PlayerObject playerObject = LinkUtil.implementData(QNLevel.main,event.getPlayer());
            PlayerManager.setPlayerObject(playerObject.getPlayerUuid(), playerObject);
        });
    }

    @EventHandler
    public void onPlayerQuitEvent(PlayerQuitEvent event) {
        Bukkit.getScheduler().runTaskAsynchronously(QNLevel.main, () -> {
            PlayerObject playerObject = PlayerManager.getPlayerObject(event.getPlayer().getUniqueId().toString());
            LinkUtil.storeData(QNLevel.main,playerObject);
        });
    }

    @EventHandler
    public void onPlayerExpChangeEvent(PlayerExpChangeEvent event) {
        Player player = event.getPlayer();
        String playerUuid = player.getUniqueId().toString();
        PlayerObject playerObject = PlayerManager.getPlayerObject(playerUuid);
        LevelObject levelObject = playerObject.getLevelObjectMap().get(Config.config.getString("inheritedLevel"));
        if (levelObject == null) {
            if (Config.message.getBoolean("shield")) {
                MessageUtil.sendRawMessage(player, Config.message.getString("thereIsNoRank").replace("<v>", Config.config.getString("inheritedLevel")));
            }
            return;
        }
        if (Config.config.getBoolean("originalExp")) {
            try {
                levelObject.setExp(levelObject.getExp() + event.getAmount() + ((Double.parseDouble(PlaceholderAPI.setPlaceholders(player, Config.grade.get(Config.config.getString("inheritedLevel")).getString("bonus"))) / 100) * event.getAmount()));
                if (Config.message.getBoolean("shield")) {
                    MessageUtil.sendRawMessage(player, Config.message.getString("exp.add").replace("<v>", Config.config.getString("inheritedLevel")).replace("<v1>", String.valueOf(event.getAmount() + ((Double.parseDouble(PlaceholderAPI.setPlaceholders(player, Config.grade.get(Config.config.getString("inheritedLevel")).getString("bonus"))) / 100) * event.getAmount()))));
                }
            } catch (NumberFormatException e) {
                levelObject.setExp(levelObject.getExp() + event.getAmount());
                if (Config.message.getBoolean("shield")) {
                    MessageUtil.sendRawMessage(player, Config.message.getString("exp.add").replace("<v>", Config.config.getString("inheritedLevel")).replace("<v1>", String.valueOf(event.getAmount())));
                }
            }
            event.setAmount(0);
        }
    }
}

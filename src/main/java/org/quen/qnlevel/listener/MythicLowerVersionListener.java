package org.quen.qnlevel.listener;

import io.lumine.xikage.mythicmobs.api.bukkit.events.MythicDropLoadEvent;
import io.lumine.xikage.mythicmobs.api.bukkit.events.MythicMobLootDropEvent;
import io.lumine.xikage.mythicmobs.drops.Drop;
import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.quen.qnlevel.Config;
import org.quen.qnlevel.manager.PlayerManager;
import org.quen.qnlevel.object.LevelObject;
import org.quen.qnlevel.object.PlayerObject;
import org.quen.qnlevel.util.MessageUtil;

public class MythicLowerVersionListener implements Listener {

    @EventHandler
    public void onMythicDropLoadEvent(MythicDropLoadEvent event) {
        for (String uuid : Config.grade.keySet()) {
            if (event.getDropName().equals("ll_" + uuid)) {
                event.register(event.getContainer());
            }
        }
    }

    @EventHandler
    public void onMythicMobLootDropEvent(MythicMobLootDropEvent event) {
        for (Drop drop : event.getDrops().getDrops()) {
            for (String uuid : Config.grade.keySet()) {
                if (drop.getLine().contains("ll_" + uuid)) {
                    if (event.getKiller() instanceof Player) {
                        Player player = (Player) event.getKiller();
                        String playerUuid = player.getUniqueId().toString();
                        PlayerObject playerObject = PlayerManager.getPlayerObject(playerUuid);
                        if (playerObject != null) {
                            LevelObject levelObject = playerObject.getLevelObjectMap().get(uuid);
                            if (levelObject == null) {
                                if (Config.message.getBoolean("shield")) {
                                    MessageUtil.sendRawMessage(player, Config.message.getString("thereIsNoRank").replace("<v>", uuid));
                                }
                                return;
                            }
                            levelObject.setExp(levelObject.getExp() + Double.parseDouble(drop.getLine().split(" ")[1]) + ((Double.parseDouble(PlaceholderAPI.setPlaceholders(player, Config.grade.get(uuid).getString("bonus"))) / 100) * Double.parseDouble(drop.getLine().split(" ")[1])));
                            if (Config.message.getBoolean("shield")) {
                                MessageUtil.sendRawMessage(player, Config.message.getString("exp.add").replace("<v>", uuid).replace("<v1>", String.valueOf((Double.parseDouble(drop.getLine().split(" ")[1])) + ((Double.parseDouble(PlaceholderAPI.setPlaceholders(player, Config.grade.get(uuid).getString("bonus"))) / 100) * Double.parseDouble(drop.getLine().split(" ")[1])))));
                            }
                        }
                    }
                }
            }
        }
    }
}

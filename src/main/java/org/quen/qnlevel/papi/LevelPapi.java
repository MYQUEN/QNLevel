package org.quen.qnlevel.papi;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.quen.qnlevel.Config;
import org.quen.qnlevel.manager.PlayerManager;
import org.quen.qnlevel.object.LevelObject;
import org.quen.qnlevel.object.PlayerObject;

public class LevelPapi extends PlaceholderExpansion {

    @Override
    public String getIdentifier() {
        return "level";
    }

    @Override
    public String getAuthor() {
        return "";
    }

    @Override
    public String getVersion() {
        return "1.0.0";
    }

    @Override
    public String onRequest(OfflinePlayer player, String string) {
        try {
            String[] strings = string.split("_");
            String playerUuid = player.getUniqueId().toString();
            PlayerObject playerObject = PlayerManager.getPlayerObject(playerUuid);
            LevelObject levelObject = playerObject.getLevelObjectMap().get(strings[1]);
            if (strings[0].equalsIgnoreCase("level")) {
                return String.valueOf(levelObject.getLevel());
            }
            if (strings[0].equalsIgnoreCase("levelMax")) {
                String levelMax = null;
                for (String level : Config.config.getConfigurationSection("level").getKeys(true)) {
                    levelMax = level;
                }
                return levelMax;
            }
            if (strings[0].equalsIgnoreCase("exp")) {
                return String.format("%.2f", levelObject.getExp());
            }
            if (strings[0].equalsIgnoreCase("expMax")) {
                return String.format("%.2f", levelObject.getExpMax());
            }
            if (strings[0].equalsIgnoreCase("expPercentage")) {
                double percentage = (levelObject.getExp() / levelObject.getExpMax()) * levelObject.getExpMax();
                if (percentage > levelObject.getExpMax()) {
                    return String.valueOf(levelObject.getExpMax());
                } else {
                    return String.format("%.2f", percentage);
                }
            }
            if (strings[0].equalsIgnoreCase("permission")) {
                return levelObject.getPermission();
            }
            if (strings[0].equalsIgnoreCase("title")) {
                return levelObject.getTitle();
            }
        } catch (NullPointerException e) {
            return "0";
        }
        return "0";
    }
}

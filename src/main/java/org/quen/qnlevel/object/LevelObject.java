package org.quen.qnlevel.object;

import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import org.quen.qnlevel.Config;
import org.quen.qnlevel.util.MessageUtil;

import java.util.UUID;

public class LevelObject {
    private String playerUuid;
    private String uuid;
    private int level;
    private double exp;
    private double expMax;
    private String permission;
    private String title;

    public LevelObject(String playerUuid, String uuid) {
        this.playerUuid = playerUuid;
        this.uuid = uuid;
        this.level = 0;
        this.exp = 0;
        this.expMax = 0;
        this.permission = null;
        this.title = "无";
    }

    public String getPlayerUuid() {
        return playerUuid;
    }

    public void setPlayerUuid(String playerUuid) {
        this.playerUuid = playerUuid;
    }

    public String getUuid() {
        return uuid;
    }

    public void setUuid(String uuid) {
        this.uuid = uuid;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public double getExp() {
        return exp;
    }

    public void setExp(double exp) {
        this.exp = exp;
        if (Config.config.getBoolean("sync")) {
            Bukkit.getPlayer(UUID.fromString(this.playerUuid)).setLevel(this.level);
        }
        YamlConfiguration configuration = Config.grade.get(this.uuid);
        if (!configuration.getBoolean("functionSwitch")) {
            for (String level : configuration.getConfigurationSection("level").getKeys(true)) {
                if (!level.contains(".")) {
                    if (this.level <= Integer.parseInt(level)) {
                        if (this.level == Integer.parseInt(level) && configuration.getConfigurationSection("level").getConfigurationSection(level).getString("permission") != null && Config.message.getBoolean("shield")) {
                            MessageUtil.sendRawMessage(Bukkit.getPlayer(UUID.fromString(this.playerUuid)), Config.message.getString("noPermission").replace("<v>", uuid).replace("<v1>", configuration.getConfigurationSection("level").getConfigurationSection(level).getString("permission")));
                        }
                    }
                }
            }
        }
    }

    public double getExpMax() {
        return expMax;
    }

    public void setExpMax(double expMax) {
        this.expMax = expMax;
    }

    public String getPermission() {
        return permission;
    }

    public void setPermission(String permission) {
        this.permission = permission;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }
}

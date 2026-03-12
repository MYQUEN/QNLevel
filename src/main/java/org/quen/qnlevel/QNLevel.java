package org.quen.qnlevel;

import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.quen.qnlevel.api.CirculateApi;
import org.quen.qnlevel.api.ComputeApi;
import org.quen.qnlevel.listener.MythicLowerVersionListener;
import org.quen.qnlevel.listener.PlayerListener;
import org.quen.qnlevel.manager.PlayerManager;
import org.quen.qnlevel.network.Client;
import org.quen.qnlevel.object.LevelObject;
import org.quen.qnlevel.object.PlayerObject;
import org.quen.qnlevel.papi.LevelPapi;
import org.quen.qnlevel.sql.LinkUtil;
import org.quen.qnlevel.util.CommandUtil;
import org.quen.qnlevel.util.MessageUtil;
import org.serverct.ersha.attribute.data.AttributeData;

import java.util.List;

public final class QNLevel extends JavaPlugin {
    public static QNLevel main;

    @Override
    public void onEnable() {
        main = this;
        Config.reload();
        if (!Client.authorization(main, "Mc80.starmc.cn", 42657, Config.config.getString("user"), Config.config.getString("authorization"))) {
            getLogger().severe("===================================");
            getLogger().severe(main.getName() + "插件授权失败！");
            getLogger().severe("===================================");
            main.getServer().getPluginManager().disablePlugin(this);
            return;
        } else {
            getLogger().info("§a§l" + main.getName() + "插件授权成功");
        }
        main.loadCommand();
        main.loadListener();
        main.loadPapi();
        CirculateApi.runTaskTimerAsynchronously(main, main::processor, 10);
        LinkUtil.cyclicStorage(main);
    }

    private void processor() {
        boolean shouldSync = Config.config.getBoolean("sync", false);
        String inheritedLevel = Config.config.getString("inheritedLevel", "");
        boolean hasNewApi = checkForNewAttributeAPI();
        boolean shieldMessage = Config.message.getBoolean("shield", false);
        String upgradeMessage = Config.message.getString("upgrade", "");

        for (Player player : CirculateApi.getPlayers().values()) {
            processPlayerLevels(player, shouldSync, inheritedLevel, hasNewApi, shieldMessage, upgradeMessage);
        }
    }

    private boolean checkForNewAttributeAPI() {
        try {
            Class.forName("org.serverct.ersha.api.AttributeAPI");
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    private void processPlayerLevels(Player player, boolean shouldSync, String inheritedLevel, boolean hasNewApi, boolean shieldMessage, String upgradeMessage) {
        String playerUuid = player.getUniqueId().toString();
        PlayerObject playerObject = PlayerManager.getPlayerObject(playerUuid);

        if (playerObject == null) {
            return;
        }

        for (String uuid : Config.grade.keySet()) {
            LevelObject levelObject = playerObject.getLevelObject(playerUuid, uuid);

            if (levelObject == null) {
                continue;
            }

            if (Config.grade.get(uuid).getBoolean("functionSwitch")) {
                processFunctionLevelUpgrade(player, levelObject, uuid, shieldMessage, upgradeMessage);
            } else {
                processLevelUpgrade(player, levelObject, uuid, shieldMessage, upgradeMessage);
            }

            if (shouldSync && uuid.equals(inheritedLevel)) {
                syncPlayerLevel(player, levelObject);
            }

            if (hasNewApi) {
                applyLevelAttributes(player, levelObject, uuid);
            }

            processTitle(player, levelObject, uuid);
        }
    }

    private void processFunctionLevelUpgrade(Player player, LevelObject levelObject, String gradeUuid, boolean shieldMessage, String upgradeMessage) {
        ConfigurationSection gradeConfig = Config.grade.get(gradeUuid);
        if (gradeConfig == null) {
            return;
        }

        ConfigurationSection functionSection = gradeConfig.getConfigurationSection("function");
        if (functionSection == null) {
            return;
        }

        if (levelObject.getLevel() >= functionSection.getInt("level")) {
            return;
        }

        double expMax = ComputeApi.calculateCustom(PlaceholderAPI.setPlaceholders(player, functionSection.getString("exp")));

        processSingleLevel(player, levelObject, gradeConfig, expMax, shieldMessage, upgradeMessage);

        // 设置最大经验值并跳出
        levelObject.setExpMax(expMax);
    }

    private void processLevelUpgrade(Player player, LevelObject levelObject, String gradeUuid, boolean shieldMessage, String upgradeMessage) {
        ConfigurationSection gradeConfig = Config.grade.get(gradeUuid);
        if (gradeConfig == null) {
            return;
        }

        ConfigurationSection levelSection = gradeConfig.getConfigurationSection("level");
        if (levelSection == null) {
            return;
        }

        for (String levelStr : levelSection.getKeys(false)) {
            if (!levelStr.contains(".")) {
                int targetLevel = Integer.parseInt(levelStr);

                ConfigurationSection currentLevelSection = levelSection.getConfigurationSection(levelStr);

                if (currentLevelSection == null) {
                    continue;
                }

                // 检查权限要求
                String permission = currentLevelSection.getString("permission");
                if (permission != null) {
                    if (levelObject.getLevel() == targetLevel) {
                        levelObject.setPermission(permission);

                        if (!player.hasPermission(permission)) {
                            break;
                        }
                    }
                }

                if (levelObject.getLevel() >= targetLevel) {
                    continue;
                }

                double expMax = currentLevelSection.getDouble("exp", 0);

                processSingleLevel(player, levelObject, gradeConfig, expMax, shieldMessage, upgradeMessage);

                // 设置最大经验值并跳出
                levelObject.setExpMax(expMax);
                break;
            }
        }
    }

    private void processSingleLevel(Player player, LevelObject levelObject, ConfigurationSection gradeConfig, double requiredExp, boolean shieldMessage, String upgradeMessage) {
        // 检查经验是否足够升级
        if (levelObject.getExp() < requiredExp) {
            return;
        }

        // 执行升级
        levelObject.setExp(levelObject.getExp() - requiredExp);
        levelObject.setLevel(levelObject.getLevel() + 1);

        // 执行升级命令
        executeUpgradeCommands(player, gradeConfig, levelObject.getLevel());

        // 发送升级消息
        if (shieldMessage && upgradeMessage != null) {
            MessageUtil.sendRawMessage(player, upgradeMessage);
        }
    }

    private void executeUpgradeCommands(Player player, ConfigurationSection gradeConfig, int newLevel) {
        ConfigurationSection commandSection = gradeConfig.getConfigurationSection("command");
        if (commandSection == null) {
            return;
        }

        List<String> commands = commandSection.getStringList(String.valueOf(newLevel));
        if (commands == null || commands.isEmpty()) {
            return;
        }

        QNLevel.main.getServer().getScheduler().runTask(QNLevel.main, () -> {
            for (String command : commands) {
                CommandUtil.executeCommand(player, command);
            }
        });
    }

    private void syncPlayerLevel(Player player, LevelObject levelObject) {
        Player bukkitPlayer = Bukkit.getPlayer(player.getUniqueId());
        if (bukkitPlayer != null) {
            bukkitPlayer.setLevel(levelObject.getLevel());
        }
    }

    private void applyLevelAttributes(Player player, LevelObject levelObject, String gradeUuid) {
        ConfigurationSection gradeConfig = Config.grade.get(gradeUuid);
        if (gradeConfig == null) {
            return;
        }

        ConfigurationSection attributeSection = gradeConfig.getConfigurationSection("attribute");
        if (attributeSection == null) {
            return;
        }

        AttributeData attrData = org.serverct.ersha.api.AttributeAPI.getAttrData(player);

        for (String levelStr : attributeSection.getKeys(false)) {
            if (!levelStr.contains(".")) {
                int levelValue = Integer.parseInt(levelStr);
                String attributeKey = gradeUuid + levelStr;
                List<String> attributes = attributeSection.getStringList(levelStr);

                if (attributes != null && !attributes.isEmpty()) {
                    if (levelObject.getLevel() >= levelValue) {
                        org.serverct.ersha.api.AttributeAPI.addSourceAttribute(attrData, attributeKey, attributes);
                    } else {
                        org.serverct.ersha.api.AttributeAPI.takeSourceAttribute(attrData, attributeKey);
                    }
                }
            }
        }
    }

    private void processTitle(Player player, LevelObject levelObject, String gradeUuid) {
        ConfigurationSection gradeConfig = Config.grade.get(gradeUuid);
        if (gradeConfig == null) {
            return;
        }

        ConfigurationSection titleSection = gradeConfig.getConfigurationSection("title");
        if (titleSection == null) {
            return;
        }

        boolean b = true;
        for (String levelStr : titleSection.getKeys(false)) {
            if (!levelStr.contains(".")) {
                int levelValue = Integer.parseInt(levelStr);
                if (levelObject.getLevel() >= levelValue) {
                    levelObject.setTitle(titleSection.getString(levelStr));
                    b = false;
                }
            }
        }
        if (b) {
            levelObject.setTitle("无");
        }
    }

    @Override
    public void onDisable() {
        CirculateApi.unloadedTimeRun(main);
        LinkUtil.cancelCyclicStorage(main);
        LinkUtil.storeData(main);
    }

    public void loadCommand() {
        main.getServer().getPluginCommand("Level").setExecutor(new Commands());
    }

    public void loadListener() {
        main.getServer().getPluginManager().registerEvents(new PlayerListener(), main);
        main.getServer().getPluginManager().registerEvents(new MythicLowerVersionListener(), main);
    }

    public void loadPapi() {
        new LevelPapi().register();
    }
}

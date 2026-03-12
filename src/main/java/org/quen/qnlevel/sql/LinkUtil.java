package org.quen.qnlevel.sql;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitScheduler;
import org.quen.qnlevel.Config;
import org.quen.qnlevel.manager.PlayerManager;
import org.quen.qnlevel.object.PlayerObject;
import org.quen.qnlevel.util.JsonUtil;
import org.quen.redis.RedisUtil;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class LinkUtil {
    private static final BukkitScheduler bukkitScheduler = Bukkit.getScheduler();

    private static final Map<String, Boolean> login = new ConcurrentHashMap<>();

    public static PlayerObject implementData(Plugin plugin, Player player) {
        String playerUuid = player.getUniqueId().toString();

        login.put(playerUuid, false);

        try {
            Thread.sleep(Config.database.getLong("getDelay", 1000));
        } catch (InterruptedException ignored) {
        }

        String selectTheType = Config.database.getString("selectTheType", "SQLite");

        String table = Config.database.getString("table");

        if (selectTheType.equalsIgnoreCase("SQLite")) {
            String dbData = SqlLinkUtil.loadData(playerUuid, table, Config.sql);
            login.put(playerUuid, true);
            return processingPlayerObject(playerUuid, dbData);
        } else {
            if (Bukkit.getPluginManager().isPluginEnabled("Redis")) {
                String dbData = RedisUtil.get(plugin, "data|" + playerUuid);
                if(dbData != null) {
                    login.put(playerUuid, true);
                    return processingPlayerObject(playerUuid, dbData);
                }
            }
            String dbData = SqlLinkUtil.loadData(playerUuid, table, selectTheType);
            login.put(playerUuid, true);
            return processingPlayerObject(playerUuid, dbData);
        }
    }

    public static PlayerObject processingPlayerObject(String playerUuid, String dbData) {
        if (dbData != null) {
            PlayerObject playerObject = JsonUtil.fromJson(dbData, PlayerObject.class);
            if (playerObject != null) {
                return playerObject;
            }
        }
        return new PlayerObject(playerUuid);
    }

    // 这个是在插件加载时触发一次的
    public static void cyclicStorage(Plugin plugin) {
        String selectTheType = Config.database.getString("selectTheType", "SQLite");
        if (selectTheType.equalsIgnoreCase("MySQL")) {
            String host = Config.database.getString("MySQL.host");
            String port = Config.database.getString("MySQL.port");
            String database = Config.database.getString("MySQL.database");
            String setUrl = Config.database.getString("MySQL.setUrl");
            String user = Config.database.getString("MySQL.user");
            String password = Config.database.getString("MySQL.password");
            SqlUtil.init(host, port, database, setUrl, user, password, SqlUtil.DatabaseType.MYSQL);
        } else if (selectTheType.equalsIgnoreCase("PostgreSQL")) {
            String host = Config.database.getString("PostgreSQL.host");
            String port = Config.database.getString("PostgreSQL.port");
            String database = Config.database.getString("PostgreSQL.database");
            String setUrl = Config.database.getString("PostgreSQL.setUrl");
            String user = Config.database.getString("PostgreSQL.user");
            String password = Config.database.getString("PostgreSQL.password");
            SqlUtil.init(host, port, database, setUrl, user, password, SqlUtil.DatabaseType.POSTGRESQL);
        } else if (selectTheType.equalsIgnoreCase("Oracle")) {
            String host = Config.database.getString("Oracle.host");
            String port = Config.database.getString("Oracle.port");
            String database = Config.database.getString("Oracle.database");
            String setUrl = Config.database.getString("Oracle.setUrl");
            String user = Config.database.getString("Oracle.user");
            String password = Config.database.getString("Oracle.password");
            SqlUtil.init(host, port, database, setUrl, user, password, SqlUtil.DatabaseType.ORACLE);
        } else if (selectTheType.equalsIgnoreCase("SQLServer")) {
            String host = Config.database.getString("SQLServer.host");
            String port = Config.database.getString("SQLServer.port");
            String database = Config.database.getString("SQLServer.database");
            String setUrl = Config.database.getString("SQLServer.setUrl");
            String user = Config.database.getString("SQLServer.user");
            String password = Config.database.getString("SQLServer.password");
            SqlUtil.init(host, port, database, setUrl, user, password, SqlUtil.DatabaseType.SQLSERVER);
        } else if (selectTheType.equalsIgnoreCase("MariaDB")) {
            String host = Config.database.getString("MariaDB.host");
            String port = Config.database.getString("MariaDB.port");
            String database = Config.database.getString("MariaDB.database");
            String setUrl = Config.database.getString("MariaDB.setUrl");
            String user = Config.database.getString("MariaDB.user");
            String password = Config.database.getString("MariaDB.password");
            SqlUtil.init(host, port, database, setUrl, user, password, SqlUtil.DatabaseType.MARIADB);
        }
        bukkitScheduler.runTaskTimerAsynchronously(plugin, () -> storeData(plugin), 0L, Config.database.getLong("delay"));
    }

    public static void cancelCyclicStorage(Plugin plugin) {
        bukkitScheduler.cancelTasks(plugin);
    }

    public static void storeData(Plugin plugin) {
        for (Player player : Bukkit.getServer().getOnlinePlayers()) {
            String playerUuid = player.getUniqueId().toString();
            PlayerObject playerObject = PlayerManager.getPlayerObject(playerUuid);
            storeData(plugin, playerObject);
        }
    }

    public static void storeData(Plugin plugin, PlayerObject playerObject) {
        if (playerObject == null) return;

        String playerUuid = playerObject.getPlayerUuid();

        String selectTheType = Config.database.getString("selectTheType", "SQLite");

        String table = Config.database.getString("table");

        String dbData = JsonUtil.toJson(playerObject);

        if (login.computeIfAbsent(playerUuid, main -> false)) {
            if (selectTheType.equalsIgnoreCase("SQLite")) {
                SqlLinkUtil.storeData(playerUuid, table, dbData, Config.sql);
            } else {
                if (Bukkit.getPluginManager().isPluginEnabled("Redis")) {
                    RedisUtil.setex(plugin, "data|" + playerUuid, RedisUtil.getCacheExpire(), dbData);
                }
                SqlLinkUtil.storeData(playerUuid, table, dbData, selectTheType);
            }
        }
    }
}

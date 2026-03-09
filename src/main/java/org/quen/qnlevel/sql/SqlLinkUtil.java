package org.quen.qnlevel.sql;

import java.io.File;

public class SqlLinkUtil {
    public static String loadData(String key, String table, File file) {
        return SqlUtil.getSQLiteData(file, table, key);
    }

    public static String loadData(String key, String table, String selectTheType) {
        if (selectTheType.equalsIgnoreCase("MySQL")) {
            return SqlUtil.getMySQLData(table, key);
        } else if (selectTheType.equalsIgnoreCase("PostgreSQL")) {
            return SqlUtil.getPostgreSQLData(table, key);
        } else if (selectTheType.equalsIgnoreCase("Oracle")) {
            return SqlUtil.getOracleData(table, key);
        } else if (selectTheType.equalsIgnoreCase("SQLServer")) {
            return SqlUtil.getSQLServerData(table, key);
        } else if (selectTheType.equalsIgnoreCase("MariaDB")) {
            return SqlUtil.getMariaDBData(table, key);
        }
        return null;
    }

    public static void storeData(String key, String table, String data, File file) {
        SqlUtil.setSQLiteDatabase(file, table, key, data);
    }

    public static void storeData(String key, String table, String data, String selectTheType) {
        if (selectTheType.equalsIgnoreCase("MySQL")) {
            SqlUtil.setMySQLDatabase(table, key, data);
        } else if (selectTheType.equalsIgnoreCase("PostgreSQL")) {
            SqlUtil.setPostgreSQLDatabase(table, key, data);
        } else if (selectTheType.equalsIgnoreCase("Oracle")) {
            SqlUtil.setOracleDatabase(table, key, data);
        } else if (selectTheType.equalsIgnoreCase("SQLServer")) {
            SqlUtil.setSQLServerDatabase(table, key, data);
        } else if (selectTheType.equalsIgnoreCase("MariaDB")) {
            SqlUtil.setMariaDBDatabase(table, key, data);
        }
    }
}

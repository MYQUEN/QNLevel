package org.quen.qnlevel.sql;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.io.File;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 数据库工具类（支持大文本分块存储）
 * 支持数据库：SQLite, MySQL, PostgreSQL, Oracle, SQLServer, MariaDB
 */
public final class SqlUtil {
    // 分块大小（单位：字符），可根据需要调整（建议8KB-1MB之间）
    private static final int CHUNK_SIZE = 65536; // 64KB

    // ==================== 连接池 ====================

    private static HikariDataSource dataSource;
    private static DatabaseType currentDbType = DatabaseType.MYSQL; // 默认MySQL

    public enum DatabaseType {
        MYSQL,
        POSTGRESQL,
        ORACLE,
        SQLSERVER,
        MARIADB
    }

    // 默认创建连接池
    public static void init(String host, String port, String database, String setUrl, String user, String password) {
        init(host, port, database, setUrl, user, password, DatabaseType.MYSQL);
    }

    // 选择创建连接池
    public static void init(String host, String port, String database, String setUrl, String user, String password, DatabaseType dbType) {
        if (dataSource != null) return;

        String url = String.format(setUrl, host, port, database);
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(url);
        config.setUsername(user);
        config.setPassword(password);

        // 根据数据库类型设置特定配置
        configureByDatabaseType(config, dbType);

        dataSource = new HikariDataSource(config);
        currentDbType = dbType;
    }

    // 根据数据库类型设置特定配置
    private static void configureByDatabaseType(HikariConfig config, DatabaseType dbType) {
        // 基础配置
        config.setMaximumPoolSize(20);
        config.setMinimumIdle(5);
        config.setConnectionTimeout(30000);
        config.setIdleTimeout(600000);
        config.setMaxLifetime(1800000);

        // 连接池优化配置
        config.addDataSourceProperty("cachePrepStmts", "true");
        config.addDataSourceProperty("prepStmtCacheSize", "250");
        config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");

        // 数据库特定配置
        switch (dbType) {
            case POSTGRESQL:
                config.addDataSourceProperty("prepareThreshold", "3");
                config.addDataSourceProperty("preparedStatementCacheQueries", "250");
                config.addDataSourceProperty("preparedStatementCacheSizeMiB", "5");
                config.setConnectionTestQuery("SELECT 1");
                break;

            case ORACLE:
                config.addDataSourceProperty("oracle.jdbc.defaultNChar", "true");
                config.addDataSourceProperty("oracle.jdbc.defaultNCharForCharColumns", "true");
                config.setConnectionTestQuery("SELECT 1 FROM DUAL");
                // Oracle 特定连接池配置
                config.addDataSourceProperty("implicitCachingEnabled", "true");
                config.addDataSourceProperty("maxStatements", "250");
                break;

            case SQLSERVER:
                config.addDataSourceProperty("sendStringParametersAsUnicode", "true");
                config.addDataSourceProperty("selectMethod", "cursor");
                config.addDataSourceProperty("responseBuffering", "adaptive");
                config.setConnectionTestQuery("SELECT 1");
                break;

            case MARIADB:
                config.addDataSourceProperty("useServerPrepStmts", "true");
                config.addDataSourceProperty("useCursorFetch", "true");
                config.addDataSourceProperty("defaultFetchSize", "100");
                config.setConnectionTestQuery("SELECT 1");
                break;

            case MYSQL:
            default:
                config.addDataSourceProperty("useServerPrepStmts", "true");
                config.addDataSourceProperty("rewriteBatchedStatements", "true");
                config.addDataSourceProperty("useCompression", "true");
                config.setConnectionTestQuery("SELECT 1");
                break;
        }
    }

    public static Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }

    public static void close() {
        if (dataSource != null) {
            dataSource.close();
        }
    }

    // ==================== SQLite 实现 ====================

    public static void setSQLiteDatabase(File dbFile, String table, String key, String content) {
        String url = "jdbc:sqlite:" + dbFile.getPath().replace("\\", "/");
        Connection conn = null;
        Statement stmt = null;
        PreparedStatement ps = null;

        try {
            conn = DriverManager.getConnection(url);

            stmt = conn.createStatement();
            String CREATE_CHUNKS_TABLE_SQLITE = "CREATE TABLE IF NOT EXISTS `" + table + "` (" +
                    "`key` TEXT NOT NULL, " +
                    "`chunkIndex` INTEGER NOT NULL, " +
                    "`content` TEXT NOT NULL, " +
                    "PRIMARY KEY (`key`, `chunkIndex`))";
            stmt.execute(CREATE_CHUNKS_TABLE_SQLITE);
            closeQuietly(stmt);

            ps = conn.prepareStatement("DELETE FROM `" + table + "` WHERE `key` = ?");
            ps.setString(1, key);
            ps.executeUpdate();
            closeQuietly(ps);

            List<String> chunks = splitIntoChunks(content);
            ps = conn.prepareStatement("REPLACE INTO `" + table + "` (`key`, `chunkIndex`, `content`) VALUES (?, ?, ?)");

            conn.setAutoCommit(false);
            for (int i = 0; i < chunks.size(); i++) {
                ps.setString(1, key);
                ps.setInt(2, i);
                ps.setString(3, chunks.get(i));
                ps.addBatch();
            }
            ps.executeBatch();
            conn.commit();

        } catch (SQLException e) {
            rollbackQuietly(conn);
            System.err.println("SQLite存储失败: " + e.getMessage());
            e.printStackTrace();
        } finally {
            closeQuietly(ps);
            closeQuietly(stmt);
            closeQuietly(conn);
        }
    }

    public static String getSQLiteData(File dbFile, String table, String key) {
        String url = "jdbc:sqlite:" + dbFile.getPath().replace("\\", "/");

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = DriverManager.getConnection(url);
            ps = conn.prepareStatement("SELECT `content` FROM `" + table + "` " +
                    "WHERE `key` = ? ORDER BY `chunkIndex` ASC");

            ps.setString(1, key);
            rs = ps.executeQuery();

            StringBuilder sb = new StringBuilder();
            while (rs.next()) {
                sb.append(rs.getString("content"));
            }
            return sb.toString();
        } catch (SQLException e) {
            return null;
        } finally {
            closeQuietly(rs);
            closeQuietly(ps);
            closeQuietly(conn);
        }
    }

    // ==================== MySQL 实现 ====================

    public static void setMySQLDatabase(String table, String key, String content) {
        executeDatabaseOperation(table, key, content, DatabaseType.MYSQL);
    }

    public static String getMySQLData(String table, String key) {
        return getDatabaseData(table, key, DatabaseType.MYSQL);
    }

    // ==================== PostgreSQL 实现 ====================

    public static void setPostgreSQLDatabase(String table, String key, String content) {
        executeDatabaseOperation(table, key, content, DatabaseType.POSTGRESQL);
    }

    public static String getPostgreSQLData(String table, String key) {
        return getDatabaseData(table, key, DatabaseType.POSTGRESQL);
    }

    // ==================== Oracle 实现 ====================

    public static void setOracleDatabase(String table, String key, String content) {
        executeDatabaseOperation(table, key, content, DatabaseType.ORACLE);
    }

    public static String getOracleData(String table, String key) {
        return getDatabaseData(table, key, DatabaseType.ORACLE);
    }

    // ==================== SQL Server 实现 ====================

    public static void setSQLServerDatabase(String table, String key, String content) {
        executeDatabaseOperation(table, key, content, DatabaseType.SQLSERVER);
    }

    public static String getSQLServerData(String table, String key) {
        return getDatabaseData(table, key, DatabaseType.SQLSERVER);
    }

    // ==================== MariaDB 实现 ====================

    public static void setMariaDBDatabase(String table, String key, String content) {
        executeDatabaseOperation(table, key, content, DatabaseType.MARIADB);
    }

    public static String getMariaDBData(String table, String key) {
        return getDatabaseData(table, key, DatabaseType.MARIADB);
    }

    // ==================== 通用数据库操作 ====================

    /**
     * 通用的数据库写入操作
     */
    private static void executeDatabaseOperation(String table, String key, String content, DatabaseType dbType) {
        Connection conn = null;
        Statement stmt = null;
        PreparedStatement ps = null;

        try {
            conn = getConnection();

            // 创建表（根据数据库类型使用不同的语法）
            stmt = conn.createStatement();
            String createTableSQL = getCreateTableSQL(table, dbType);
            stmt.execute(createTableSQL);
            closeQuietly(stmt);

            // 删除旧数据
            ps = conn.prepareStatement(getDeleteSQL(table, dbType));
            ps.setString(1, key);
            ps.executeUpdate();
            closeQuietly(ps);

            // 分块写入
            List<String> chunks = splitIntoChunks(content);
            ps = conn.prepareStatement(getInsertSQL(table, dbType));

            conn.setAutoCommit(false);
            for (int i = 0; i < chunks.size(); i++) {
                ps.setString(1, key);
                ps.setInt(2, i);
                ps.setString(3, chunks.get(i));
                ps.addBatch();

                // Oracle 批处理优化
                if (dbType == DatabaseType.ORACLE && (i + 1) % 100 == 0) {
                    ps.executeBatch();
                }
            }
            ps.executeBatch();
            conn.commit();

        } catch (SQLException e) {
            rollbackQuietly(conn);
            System.err.println(dbType + " 存储失败: " + e.getMessage());
            e.printStackTrace();
        } finally {
            closeQuietly(ps);
            closeQuietly(stmt);
            closeQuietly(conn);
        }
    }

    /**
     * 通用的数据库读取操作
     */
    private static String getDatabaseData(String table, String key, DatabaseType dbType) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = getConnection();
            ps = conn.prepareStatement(getSelectSQL(table, dbType));

            ps.setString(1, key);
            rs = ps.executeQuery();

            // Oracle CLOB 特殊处理
            if (dbType == DatabaseType.ORACLE) {
                return readOracleClob(rs);
            }

            StringBuilder sb = new StringBuilder();
            while (rs.next()) {
                sb.append(rs.getString("content"));
            }
            return sb.toString();

        } catch (SQLException e) {
            System.err.println(dbType + " 读取失败: " + e.getMessage());
            return null;
        } finally {
            closeQuietly(rs);
            closeQuietly(ps);
            closeQuietly(conn);
        }
    }

    /**
     * 获取创建表的SQL语句（根据数据库类型）
     */
    private static String getCreateTableSQL(String table, DatabaseType dbType) {
        switch (dbType) {
            case POSTGRESQL:
                return "CREATE TABLE IF NOT EXISTS \"" + table + "\" (" +
                        "\"key\" VARCHAR(36) NOT NULL, " +
                        "\"chunkIndex\" INTEGER NOT NULL, " +
                        "\"content\" TEXT NOT NULL, " +
                        "PRIMARY KEY (\"key\", \"chunkIndex\"))";

            case ORACLE:
                return "BEGIN " +
                        "EXECUTE IMMEDIATE 'CREATE TABLE \"" + table + "\" (" +
                        "\"key\" VARCHAR2(36) NOT NULL, " +
                        "\"chunkIndex\" NUMBER(10) NOT NULL, " +
                        "\"content\" CLOB NOT NULL, " +
                        "PRIMARY KEY (\"key\", \"chunkIndex\"))'; " +
                        "EXCEPTION WHEN OTHERS THEN " +
                        "IF SQLCODE != -955 THEN RAISE; END IF; " +
                        "END;";

            case SQLSERVER:
                return "IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='" + table + "') " +
                        "CREATE TABLE [" + table + "] (" +
                        "[key] NVARCHAR(36) NOT NULL, " +
                        "[chunkIndex] INT NOT NULL, " +
                        "[content] NVARCHAR(MAX) NOT NULL, " +
                        "PRIMARY KEY ([key], [chunkIndex]))";

            case MARIADB:
            case MYSQL:
            default:
                return "CREATE TABLE IF NOT EXISTS `" + table + "` (" +
                        "`key` VARCHAR(36) NOT NULL, " +
                        "`chunkIndex` INT NOT NULL, " +
                        "`content` LONGTEXT NOT NULL, " +
                        "PRIMARY KEY (`key`, `chunkIndex`)) " +
                        "ENGINE=InnoDB DEFAULT CHARSET=utf8mb4";
        }
    }

    /**
     * 获取删除SQL语句
     */
    private static String getDeleteSQL(String table, DatabaseType dbType) {
        switch (dbType) {
            case POSTGRESQL:
                return "DELETE FROM \"" + table + "\" WHERE \"key\" = ?";
            case ORACLE:
                return "DELETE FROM \"" + table + "\" WHERE \"key\" = ?";
            case SQLSERVER:
                return "DELETE FROM [" + table + "] WHERE [key] = ?";
            case MARIADB:
            case MYSQL:
            default:
                return "DELETE FROM `" + table + "` WHERE `key` = ?";
        }
    }

    /**
     * 获取插入SQL语句
     */
    private static String getInsertSQL(String table, DatabaseType dbType) {
        switch (dbType) {
            case POSTGRESQL:
                return "INSERT INTO \"" + table + "\" (\"key\", \"chunkIndex\", \"content\") VALUES (?, ?, ?) " +
                        "ON CONFLICT (\"key\", \"chunkIndex\") DO UPDATE SET \"content\" = EXCLUDED.\"content\"";

            case ORACLE:
                return "MERGE INTO \"" + table + "\" t " +
                        "USING (SELECT ? as \"key\", ? as \"chunkIndex\", ? as \"content\" FROM DUAL) s " +
                        "ON (t.\"key\" = s.\"key\" AND t.\"chunkIndex\" = s.\"chunkIndex\") " +
                        "WHEN MATCHED THEN UPDATE SET t.\"content\" = s.\"content\" " +
                        "WHEN NOT MATCHED THEN INSERT (\"key\", \"chunkIndex\", \"content\") " +
                        "VALUES (s.\"key\", s.\"chunkIndex\", s.\"content\")";

            case SQLSERVER:
                return "MERGE INTO [" + table + "] AS t " +
                        "USING (VALUES (?, ?, ?)) AS s ([key], [chunkIndex], [content]) " +
                        "ON t.[key] = s.[key] AND t.[chunkIndex] = s.[chunkIndex] " +
                        "WHEN MATCHED THEN UPDATE SET t.[content] = s.[content] " +
                        "WHEN NOT MATCHED THEN INSERT ([key], [chunkIndex], [content]) " +
                        "VALUES (s.[key], s.[chunkIndex], s.[content]);";

            case MARIADB:
            case MYSQL:
            default:
                return "REPLACE INTO `" + table + "` (`key`, `chunkIndex`, `content`) VALUES (?, ?, ?)";
        }
    }

    /**
     * 获取查询SQL语句
     */
    private static String getSelectSQL(String table, DatabaseType dbType) {
        switch (dbType) {
            case POSTGRESQL:
                return "SELECT \"content\" FROM \"" + table + "\" WHERE \"key\" = ? ORDER BY \"chunkIndex\" ASC";
            case ORACLE:
                return "SELECT \"content\" FROM \"" + table + "\" WHERE \"key\" = ? ORDER BY \"chunkIndex\" ASC";
            case SQLSERVER:
                return "SELECT [content] FROM [" + table + "] WHERE [key] = ? ORDER BY [chunkIndex] ASC";
            case MARIADB:
            case MYSQL:
            default:
                return "SELECT `content` FROM `" + table + "` WHERE `key` = ? ORDER BY `chunkIndex` ASC";
        }
    }

    /**
     * 读取Oracle CLOB数据
     */
    private static String readOracleClob(ResultSet rs) throws SQLException {
        StringBuilder sb = new StringBuilder();
        while (rs.next()) {
            Clob clob = rs.getClob("content");
            if (clob != null) {
                java.io.Reader reader = clob.getCharacterStream();
                char[] buffer = new char[CHUNK_SIZE];
                int length;
                try {
                    while ((length = reader.read(buffer)) != -1) {
                        sb.append(buffer, 0, length);
                    }
                } catch (java.io.IOException e) {
                    throw new SQLException("读取CLOB失败", e);
                }
            }
        }
        return sb.toString();
    }

    // ==================== 工具方法 ====================

    private static List<String> splitIntoChunks(String content) {
        List<String> chunks = new ArrayList<>();
        int length = content.length();

        for (int i = 0; i < length; i += CHUNK_SIZE) {
            int end = Math.min(i + CHUNK_SIZE, length);
            chunks.add(content.substring(i, end));
        }

        return chunks;
    }

    private static void closeQuietly(ResultSet rs) {
        if (rs != null) {
            try {
                rs.close();
            } catch (SQLException e) {
                // 静默关闭
            }
        }
    }

    private static void closeQuietly(Statement stmt) {
        if (stmt != null) {
            try {
                stmt.close();
            } catch (SQLException e) {
                // 静默关闭
            }
        }
    }

    private static void closeQuietly(PreparedStatement ps) {
        if (ps != null) {
            try {
                ps.close();
            } catch (SQLException e) {
                // 静默关闭
            }
        }
    }

    private static void closeQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                // 静默关闭
            }
        }
    }

    private static void rollbackQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException e) {
                // 静默回滚
            }
        }
    }

    /**
     * 获取当前数据库类型
     */
    public static DatabaseType getCurrentDbType() {
        return currentDbType;
    }

    /**
     * 测试连接
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }
}
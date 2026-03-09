package org.quen.qnlevel;

import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import static org.quen.qnlevel.QNLevel.main;

public final class Config {
    public static Map<String, YamlConfiguration> grade = new HashMap<>();
    public static File sql = new File(main.getDataFolder(), "data.db");

    public static YamlConfiguration config;
    public static YamlConfiguration database;
    public static YamlConfiguration message;

    public static void reload() {
        if (!new File(main.getDataFolder(), "grade").exists()) {
            main.saveResource("grade/等级1.yml", false);
            main.saveResource("grade/等级2.yml", false);
        }
        grade.clear();
        getAllFile("uuid", new File(main.getDataFolder(), "grade"), grade);
        if (!new File(main.getDataFolder(), "config.yml").exists()) main.saveResource("config.yml", false);
        config = YamlConfiguration.loadConfiguration(new File(main.getDataFolder(), "config.yml"));
        if (!new File(main.getDataFolder(), "database.yml").exists()) main.saveResource("database.yml", false);
        database = YamlConfiguration.loadConfiguration(new File(main.getDataFolder(), "database.yml"));
        if (!new File(main.getDataFolder(), "message.yml").exists()) main.saveResource("message.yml", false);
        message = YamlConfiguration.loadConfiguration(new File(main.getDataFolder(), "message.yml"));
    }

    public static void getAllFile(String logo, File fileInput, Map<String, YamlConfiguration> allFileMap) throws IllegalArgumentException {
        for (File file : Objects.requireNonNull(fileInput.listFiles())) {
            if (file.isDirectory()) {
                getAllFile(logo, file, allFileMap);
            } else {
                if (file.getName().contains(".yml")) {
                    YamlConfiguration config = YamlConfiguration.loadConfiguration(file);
                    allFileMap.put(config.getString(logo), config);
                }
            }
        }
    }
}

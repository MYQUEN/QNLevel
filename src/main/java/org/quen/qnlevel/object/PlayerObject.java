package org.quen.qnlevel.object;

import java.util.HashMap;
import java.util.Map;

public class PlayerObject {
    private String playerUuid;
    private Map<String, LevelObject> levelObjectMap;

    public PlayerObject(String playerUuid) {
        this.playerUuid = playerUuid;
        this.levelObjectMap = new HashMap<>();
    }

    public String getPlayerUuid() {
        return playerUuid;
    }

    public void setPlayerUuid(String playerUuid) {
        this.playerUuid = playerUuid;
    }

    public Map<String, LevelObject> getLevelObjectMap() {
        return levelObjectMap;
    }

    public void setLevelObjectMap(Map<String, LevelObject> levelObjectMap) {
        this.levelObjectMap = levelObjectMap;
    }

    public LevelObject getLevelObject(String playerUuid, String uuid) {
        return levelObjectMap.computeIfAbsent(uuid, main -> new LevelObject(playerUuid, uuid));
    }
}

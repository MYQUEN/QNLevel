package org.quen.qnlevel.manager;

import org.quen.qnlevel.object.PlayerObject;

import java.util.HashMap;
import java.util.Map;

public class PlayerManager {
    private static Map<String, PlayerObject> playerObjectMap = new HashMap<>();

    public static void setPlayerObjectMap(Map<String, PlayerObject> playerObjectMap) {
        PlayerManager.playerObjectMap = playerObjectMap;
    }

    public static Map<String, PlayerObject> getPlayerObjectMap() {
        return playerObjectMap;
    }

    public static void setPlayerObject(String playerUuid, PlayerObject playerObject) {
        playerObjectMap.put(playerUuid, playerObject);
    }

    public static PlayerObject getPlayerObject(String playerUuid) {
        return playerObjectMap.get(playerUuid);
    }
}

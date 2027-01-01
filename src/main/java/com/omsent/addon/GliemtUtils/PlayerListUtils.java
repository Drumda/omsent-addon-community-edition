// src/main/java/com/omsent/addon/GliemtUtils/PlayerListUtils.java
package com.omsent.addon.GliemtUtils;

import net.minecraft.client.MinecraftClient;

import java.util.ArrayList;
import java.util.List;

public final class PlayerListUtils {
    private static final MinecraftClient mc = MinecraftClient.getInstance();

    private PlayerListUtils() {}

    /**
     * 获取所有在线玩家名字（字符串列表）
     */
    public static List<String> getAllOnlinePlayerNames() {
        if (mc.player == null || mc.player.networkHandler == null) {
            return new ArrayList<>();
        }
        List<String> names = new ArrayList<>();
        for (var entry : mc.player.networkHandler.getPlayerList()) {
            names.add(entry.getProfile().getName());
        }
        return names;
    }
}

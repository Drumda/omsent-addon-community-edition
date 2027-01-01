package com.omsent.addon.GliemtUtils;

import meteordevelopment.meteorclient.systems.hud.Hud;
import meteordevelopment.meteorclient.systems.hud.HudElement;

import static meteordevelopment.meteorclient.MeteorClient.mc;

public final class GSafeUtils {
    private GSafeUtils() {}

    public static boolean nullCheck() { //Anti NPE :)
        return !(
            mc.player != null && //检测玩家
            mc.world != null && //检测世界
            mc.interactionManager != null && //检测交互管理器
            mc.getNetworkHandler() != null && //检测网络管理
            mc.player.getInventory() != null //检查玩家物品栏
        );
    }

}

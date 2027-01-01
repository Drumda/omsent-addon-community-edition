package com.omsent.addon.GliemtUtils;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.toast.SystemToast;
import net.minecraft.text.Text;

import static meteordevelopment.meteorclient.MeteorClient.mc;

public final class GMCToastUtils {
    private GMCToastUtils() {}

    public static void addToast(String title, String description, SystemToast.Type type) {
        if (mc == null) return;
        MinecraftClient client = MinecraftClient.getInstance();

        client.getToastManager().add(
            new SystemToast(
                type,
                Text.literal(title),
                Text.literal(description)
            )
        );
    }
    public static void addToast(String title, String description) {
        if (mc == null) return;
        MinecraftClient client = MinecraftClient.getInstance();

        client.getToastManager().add(
            new SystemToast(
                SystemToast.Type.NARRATOR_TOGGLE,
                Text.literal(title),
                Text.literal(description)
            )
        );
    }
}

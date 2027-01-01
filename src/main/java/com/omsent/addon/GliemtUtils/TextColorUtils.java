package com.omsent.addon.GliemtUtils;

import meteordevelopment.meteorclient.utils.render.color.Color;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;


public final class TextColorUtils {
    // HEX 颜色转换为 RGB
    public static Text hexColor(String text, String hexColor) {
        // 去掉 # 号
        String hex = hexColor.startsWith("#") ? hexColor.substring(1) : hexColor;

        // 转换为 RGB
        int rgb = Integer.parseInt(hex, 16);
        TextColor color = TextColor.fromRgb(rgb);

        return Text.literal(text).setStyle(Style.EMPTY.withColor(color));
    }
    public static Text colorToText(String text, Color color) {
        if (color == null) {
            return Text.literal(text);
        }

        int rgb = color.getPacked();
        TextColor textColor = TextColor.fromRgb(rgb);

        return Text.literal(text).setStyle(Style.EMPTY.withColor(textColor));
    }
}

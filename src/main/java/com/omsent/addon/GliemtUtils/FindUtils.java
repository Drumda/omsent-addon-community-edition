package com.omsent.addon.GliemtUtils;

import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

import static meteordevelopment.meteorclient.MeteorClient.mc;

public final class FindUtils {
    public static EndCrystalEntity findCrystalAtPosition(BlockPos pos, double range) {
        if (mc.world == null) return null;
        Vec3d centerPos = pos.toCenterPos();
        for (Entity entity : mc.world.getEntities()) {
            if (entity instanceof EndCrystalEntity crystal) {
                if (crystal.getPos().isInRange(centerPos, range)) {
                    return crystal;
                }
            }
        }
        return null;
    }
}

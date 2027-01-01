package com.omsent.addon.GliemtUtils;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector3d;

import static meteordevelopment.meteorclient.MeteorClient.mc;

public final class PosUtils {
    private PosUtils () {
        // 私有构造器，防止实例化
    }
    public static BlockPos getEyePos(double Range) {
        if (mc.player == null) return (BlockPos) BlockPos.ZERO;
        Vec3d lookVector = mc.player.getRotationVector();
        Vec3d resultVector = mc.player.getPos().add(lookVector.multiply(Range));
        BlockPos pose;
        if (resultVector == Vec3d.ZERO) return (BlockPos) BlockPos.ZERO;
        pose = BlockPos.ofFloored(resultVector.x, resultVector.y, resultVector.z);
        return pose;
    }
    public static Vec3d getEyeLookPos(double distance) {
        if (mc.player == null) return null;
        Vec3d lookVector = mc.player.getRotationVector();
        Vec3d resultVector = mc.player.getPos().add(lookVector.multiply(distance));
        if (resultVector == Vec3d.ZERO) return null;
        return resultVector;
    }
    public static BlockPos vec3dToBlockPos (Vec3d Vec3dPos) {
        return BlockPos.ofFloored(Vec3dPos.x, Vec3dPos.y, Vec3dPos.z);
    }
    public static Vec3d blockPosToVec3d (BlockPos blockpos) {
        double bx = 0.0;
        double by = 0.0;
        double bz = 0.0;
        bx = blockpos.getX();
        by = blockpos.getY();
        bz = blockpos.getZ();
        Vec3d vec3dpos = null;
        vec3dpos = new Vec3d(bx, by, bz);
        return vec3dpos;
    }
    public static double getDistance3D(double x1, double y1, double z1, double x2, double y2, double z2) {
        double dx;
        double dy;
        double dz;
        double distance;
        dx = x1 - x2;
        dy = y1 - y2;
        dz = z1 - z2;
        // √(Δx² + Δy² + Δz²)
        distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
        return distance;
    }
    public static double getDistance3D(Vec3d pos1, Vec3d pos2) {
        double dx, dy, dz;
        double distance;
        dx = pos1.x - pos2.x;
        dy = pos1.y - pos2.y;
        dz = pos1.z - pos2.z;
        // √(Δx² + Δy² + Δz²)
        distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
        return distance;
    }
    public static double getDistance2D(double x1, double y1, double x2, double y2) {
        double dx;
        double dy;
        double distance;
        dx = x1 - x2;
        dy = y1 - y2;
        distance = Math.sqrt(dx * dx + dy * dy);
        return distance;
    }
    public static Vec3d vector3dToVec3d(Vector3d pos) {
        double x;
        double y;
        double z;
        x = pos.x();
        y = pos.y();
        z = pos.z();
        return new Vec3d(x, y, z);
    }
}

package com.omsent.addon.GliemtUtils;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;

import static meteordevelopment.meteorclient.MeteorClient.mc;

public final class BlockInteractionUtils {
    private BlockInteractionUtils() {
        //1
    }
    /**
     * 检查指定玩家坐标上是否有指定方块
     * @param player 目标玩家
     * @param targetBlock 要检查的方块类型
     * @param offsetY Y轴偏移（0=玩家脚下，1=玩家站立的方块，-1=玩家下方一格）
     * @return 如果找到方块返回true，否则返回false
     */
    public static boolean isBlockAtPlayerPos(PlayerEntity player, Block targetBlock, int offsetY) {
        if (player == null || mc.world == null) return false;

        BlockPos playerPos = player.getBlockPos().add(0, offsetY, 0);
        Block currentBlock = mc.world.getBlockState(playerPos).getBlock();

        boolean result = currentBlock == targetBlock;
        DebugUtils.outputDebugLog("[isBlockAtPlayerPos] Player: " + player.getName().getString() +
            ", Position: " + playerPos.getX() + "," + playerPos.getY() + "," + playerPos.getZ() +
            ", Target Block: " + targetBlock.getName().getString() +
            ", Current Block: " + currentBlock.getName().getString() +
            ", Result: " + result);

        return result;
    }

    /**
     * 检查指定坐标上是否有指定方块
     * @param pos 目标坐标
     * @param targetBlock 要检查的方块类型
     * @return 如果找到方块返回true，否则返回false
     */
    public static boolean isBlockAtPos(BlockPos pos, Block targetBlock) {
        if (mc.world == null) return false;

        Block currentBlock = mc.world.getBlockState(pos).getBlock();
        boolean result = currentBlock == targetBlock;

        DebugUtils.outputDebugLog("[isBlockAtPos] Position: " + pos.getX() + "," + pos.getY() + "," + pos.getZ() +
            ", Target Block: " + targetBlock.getName().getString() +
            ", Current Block: " + currentBlock.getName().getString() +
            ", Result: " + result);

        return result;
    }

    public static boolean isPosHadBlock(BlockPos pos) {
        if (mc.world == null) return false;
        Block currentBlock = mc.world.getBlockState(pos).getBlock();
        return currentBlock != Blocks.AIR;
    }
}

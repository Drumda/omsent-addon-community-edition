package com.omsent.addon.GliemtUtils;

import meteordevelopment.meteorclient.utils.player.FindItemResult;
import meteordevelopment.meteorclient.utils.player.InvUtils;
import meteordevelopment.meteorclient.utils.world.BlockUtils;
import net.minecraft.block.Block;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

import static com.omsent.addon.GliemtUtils.GSafeUtils.nullCheck;
import static meteordevelopment.meteorclient.MeteorClient.mc;

public final class BlockUtilsPlus {
    private BlockUtilsPlus() {
        //1
    }

    //    private void argExample(BlockPos pos, FindItemResult result, ) {
//        BlockUtils.place(pos, result, rotate:false, rotateNumber:0, swingHand:false, CheckEntities:false, swapBack:false);
//    }

    public static boolean place(BlockPos pos, FindItemResult result, boolean rotate_None, int rotateNumber_None, boolean swingHand, boolean checkEntities_None, boolean swapBack) {
        if (nullCheck()) return false;

        if (pos.getY() >= 319 || pos.getY() <= -64) return false;
        if (!result.found()) return false;


        if (true) {
            int prevSlot = mc.player.getInventory().selectedSlot;

            if(!BlockUtils.canPlace(pos)) return false; //检测是否有方块

            // 切换到目标方块并通知服务器
            if (result.isHotbar()) {
                mc.player.getInventory().selectedSlot = result.slot();
                mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(result.slot()));
            } else {
                InvUtils.move().from(result.slot()).to(prevSlot);
                mc.player.getInventory().selectedSlot = prevSlot;
                mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(prevSlot));
            }

            // AirPlace逻辑：直接对目标位置发包，方向用玩家移动方向的反方向
            Vec3d hitPos = Vec3d.ofCenter(pos);
            Direction placeDir = mc.player.getMovementDirection().getOpposite();
            BlockHitResult hitResult = new BlockHitResult(hitPos, placeDir, pos, false);

            // 发送放置方块数据包
            try {
                mc.player.networkHandler.sendPacket(new PlayerInteractBlockC2SPacket(
                    Hand.MAIN_HAND,
                    hitResult,
                    0
                ));

                if (swingHand) {
                    mc.player.swingHand(Hand.MAIN_HAND);
                }
            } catch (Exception e) {
                DebugUtils.outputDebugLog("ERROR! Running -> BlockUtilsPlus.place " + e.getMessage());
            }

            // 切回原物品并通知服务器
            if (swapBack) {
                if (result.isHotbar()) {
                    mc.player.getInventory().selectedSlot = prevSlot;
                    mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(prevSlot));
                } else {
                    InvUtils.move().from(prevSlot).to(result.slot());
                }
            }

            if (!BlockInteractionUtils.isBlockAtPos(pos, Block.getBlockFromItem(mc.player.getInventory().getStack(result.slot()).getItem()))) {
                return true;
            }
            return false;
        } else {
            boolean runnable = false;
            runnable = BlockUtils.place(pos, result, rotate_None, rotateNumber_None, swingHand, checkEntities_None, swapBack);
            return runnable;
        }
    }
    public static boolean place(BlockPos pos, FindItemResult result, boolean rotate_None, int rotateNumber_None, boolean swingHand, boolean checkEntities_None) {
        return place(pos, result, rotate_None, rotateNumber_None, swingHand, checkEntities_None, true);
    }
    public static boolean interact(BlockHitResult blockHitResult, Hand hand, boolean swingHand) {
        if (nullCheck()) return false;

        try {
            mc.player.networkHandler.sendPacket(new net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket(
                hand,
                blockHitResult,
                0  // sequence number
            ));

            if (swingHand) {
                mc.player.swingHand(hand);
            }
        } catch (Exception e) {
            DebugUtils.outputDebugLog("ERROR! Running -> BlockUtilsPlus.interact " + e.getMessage());
        }

        if (!BlockInteractionUtils.isBlockAtPos(blockHitResult.getBlockPos(), Block.getBlockFromItem(mc.player.getInventory().getStack(mc.player.getInventory().selectedSlot).getItem()))) {
            return true;
        }
        return false;
    }

}

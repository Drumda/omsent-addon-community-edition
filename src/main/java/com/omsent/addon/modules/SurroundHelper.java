package com.omsent.addon.modules;

import com.omsent.addon.GliemtUtils.BlockInteractionUtils;
import com.omsent.addon.GliemtUtils.DebugUtils;
import com.omsent.addon.GliemtUtils.PosUtils;
import com.omsent.addon.NModule;
import meteordevelopment.meteorclient.events.packets.PacketEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.renderer.ShapeMode;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.utils.player.FindItemResult;
import meteordevelopment.meteorclient.utils.player.InvUtils;
import meteordevelopment.meteorclient.utils.render.RenderUtils;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import meteordevelopment.meteorclient.utils.world.BlockUtils;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.s2c.play.BlockBreakingProgressS2CPacket;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.property.Properties;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static meteordevelopment.meteorclient.MeteorClient.mc;
import static meteordevelopment.meteorclient.utils.entity.DamageUtils.anchorDamage;

public class SurroundHelper extends NModule {
    public SurroundHelper() {
        super("Surround Helper", "?");
    }

    private final SettingGroup sgGeneral = settings.getDefaultGroup();
    private final SettingGroup sgRender = settings.createGroup("Render");

    private final Setting<Boolean> detectMine = sgGeneral.add(new BoolSetting.Builder()
        .name("Detect mine")
        .description("?")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> detectMine_FeedBack = sgGeneral.add(new BoolSetting.Builder()
        .name("Detect mine / Mining feed back")
        .description("?")
        .defaultValue(true)
        .visible(detectMine::get)
        .build()
    );

    private final Setting<Boolean> detectMine_Sound = sgGeneral.add(new BoolSetting.Builder()
        .name("Detect mine / Sound")
        .description("?")
        .defaultValue(false)
        .visible(detectMine::get)
        .build()
    );

    private final Setting<Double> sound_pitch = sgGeneral.add(new DoubleSetting.Builder()
        .name("Pitch")
        .description("?")
        .defaultValue(1.0f)
        .min(0.1f)
        .max(1.0f)
        .sliderRange(-0.1f, 1.0f)
        .visible(() -> detectMine_Sound.get() && detectMine.get())
        .build()
    );

    private final Setting<Double> sound_volume = sgGeneral.add(new DoubleSetting.Builder()
        .name("Volume")
        .description("?")
        .defaultValue(0.5f)
        .min(-0.1f)
        .max(1.0f)
        .sliderRange(-0., 1.0f)
        .visible(() -> detectMine_Sound.get() && detectMine.get())
        .build()
    );

    private final Setting<Boolean> top = sgGeneral.add(new BoolSetting.Builder()
        .name("Top protect")
        .description("?")
        .defaultValue(false)
        .build()
    );

    private final Setting<Integer> preBlockPlace_TopProtect = sgGeneral.add(new IntSetting.Builder()
        .name("Top protect / Pre block place")
        .description("?")
        .defaultValue(1)
        .min(1)
        .max(20)
        .sliderRange(1, 20)
        .visible(top::get)
        .build()
    );

    private final Setting<Boolean> doubleHeight = sgGeneral.add(new BoolSetting.Builder()
        .name("Double height")
        .description("?")
        .defaultValue(false)
        .build()
    );

    private final Setting<Integer> preBlockPlace_doubleHeight = sgGeneral.add(new IntSetting.Builder()
        .name("Double height / Pre block place")
        .description("?")
        .defaultValue(1)
        .min(1)
        .max(20)
        .sliderRange(1, 20)
        .visible(doubleHeight::get)
        .build()
    );

    private final Setting<Boolean> enderChest = sgGeneral.add(new BoolSetting.Builder()
        .name("Ender chest")
        .description("?")
        .defaultValue(false)
        .build()
    );


    private final Setting<Boolean> noBlockDisable = sgGeneral.add(new BoolSetting.Builder()
        .name("No block disable")
        .description("?")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> feedBack = sgGeneral.add(new BoolSetting.Builder()
        .name("Feed back")
        .description("?")
        .defaultValue(true)
        .visible(() -> noBlockDisable.get() || enderChest.get())
        .build()
    );

    private final Setting<Boolean> antiAnchor = sgGeneral.add(new BoolSetting.Builder()
        .name("Anti Anchor")
        .description("?")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> antiAnchor_Break = sgGeneral.add(new BoolSetting.Builder()
        .name("Auto break")
        .description("?")
        .defaultValue(true)
        .visible(antiAnchor::get)
        .build()
    );

    private final Setting<Boolean> autoCharge = sgGeneral.add(new BoolSetting.Builder()
        .name("[WARN] Auto charge")
        .description("This feature might cause you to accidentally die or pop")
        .defaultValue(false)
        .build()
    );

    private final Setting<Boolean> autoCharge_Safe = sgGeneral.add(new BoolSetting.Builder()
        .name("Safe")
        .description("?")
        .defaultValue(true)
        .visible(() -> antiAnchor.get() && autoCharge.get())
        .build()
    );

    private final Setting<Boolean> glowStoneBlocker = sgGeneral.add(new BoolSetting.Builder()
        .name("Glow stone blocker")
        .description("?")
        .defaultValue(true)
        .visible(antiAnchor::get)
        .build()
    );

    private final Setting<Boolean> antiAnchor_AntiSecondAnchor = sgGeneral.add(new BoolSetting.Builder()
        .name("Anti second anchor")
        .description("?")
        .defaultValue(true)
        .visible(antiAnchor::get)
        .build()
    );

    private final Setting<Integer> antiAnchor_preBlockPlace = sgGeneral.add(new IntSetting.Builder()
        .name("Pre block place")
        .description("?")
        .defaultValue(1)
        .min(1)
        .max(20)
        .sliderRange(1, 20)
        .visible(antiAnchor::get)
        .build()
    );

    private final Setting<Boolean> antiCrystal = sgGeneral.add(new BoolSetting.Builder()
        .name("Anti crystal")
        .description("?")
        .defaultValue(true)
        .build()
    );

    private final Setting<Integer> antiCrystal_BreakCount = sgGeneral.add(new IntSetting.Builder()
        .name("Break count")
        .description("?")
        .defaultValue(1)
        .min(1)
        .max(30)
        .sliderRange(1, 30)
        .visible(antiCrystal::get)
        .build()
    );

    private final Setting<Boolean> antiCrystal_AntiSecondCrystal = sgGeneral.add(new BoolSetting.Builder()
        .name("Anti second crystal")
        .description("?")
        .defaultValue(true)
        .visible(antiCrystal::get)
        .build()
    );

    private final Setting<Integer> antiCrystal_preBlockPlace = sgGeneral.add(new IntSetting.Builder()
        .name("Pre block place")
        .description("?")
        .defaultValue(1)
        .min(1)
        .max(20)
        .sliderRange(1, 20)
        .visible(antiCrystal::get)
        .build()
    );

    private final Setting<Boolean> down = sgGeneral.add(new BoolSetting.Builder()
        .name("Down protect")
        .description("?")
        .defaultValue(true)
        .build()
    );

    private final Setting<Integer> preBlockPlace = sgGeneral.add(new IntSetting.Builder()
        .name("Pre block place")
        .description("?")
        .defaultValue(1)
        .min(1)
        .max(20)
        .sliderRange(1, 20)
        .visible(down::get)
        .build()
    );

    private final Setting<Boolean> render = sgRender.add(new BoolSetting.Builder()
        .name("Render")
        .description("?")
        .defaultValue(true)
        .build()
    );
    private final Setting<SettingColor> sideColor = sgRender.add(new ColorSetting.Builder()
        .name("side-color")
        .description("Color of the sides")
        .defaultValue(new SettingColor(255, 0, 0, 50))
        .visible(render::get)
        .build()
    );

    private final Setting<SettingColor> lineColor = sgRender.add(new ColorSetting.Builder()
        .name("line-color")
        .description("Color of the outline")
        .defaultValue(new SettingColor(255, 0, 0, 200))
        .visible(render::get)
        .build()
    );

    private final Setting<Integer> fadeSpeed = sgRender.add(new IntSetting.Builder()
        .name("Fade speed")
        .description("?")
        .defaultValue(15)
        .min(1)
        .max(200)
        .sliderRange(1, 200)
        .visible(render::get)
        .build()
    );

    private final List<BlockPos> feetPosList = new ArrayList<>();
    private final List<Integer> pendingMinerIds = new ArrayList<>();

    boolean notified_enderChest;
    boolean notified_obsidian;
    int lastID; // For outputMiningInfo
    String lastMinerName = ""; // 上一个挖掘者名称，用于去重

    @Override
    public void onActivate() {
        notified_enderChest = false;
        notified_obsidian = false;
        lastID = 0;
    }

    @Override
    public void onDeactivate() {
        notified_enderChest = false;
        notified_obsidian = false;
        lastID = 0;
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (!Main.enable) toggle();
    }

    private void placeBlock(BlockPos pos, FindItemResult result) {
        if (mc.interactionManager == null || mc.player == null || mc.world == null) return;

        int charges;
        int pastSelect;

        BlockState blockState;
        ItemStack stack;

        FindItemResult respawnAnchorResult;
        FindItemResult obsidianResult;

        if (BlockInteractionUtils.isBlockAtPos(pos, Blocks.ENDER_CHEST)) return;

        if (BlockUtils.place(pos, result, false, 0, false, true)) {
            if (render.get()) RenderUtils.renderTickingBlock(pos, sideColor.get(), lineColor.get(), ShapeMode.Both, 0, fadeSpeed.get(), true, false);
        } else if (!BlockUtils.canPlace(pos)){
            if (antiCrystal.get() && BlockInteractionUtils.isBlockAtPos(pos, Blocks.AIR)) {
                for (int i = 1; i <= antiCrystal_BreakCount.get(); i++) mc.interactionManager.attackBlock(pos, Direction.UP);
                obsidianResult = InvUtils.findInHotbar(Items.OBSIDIAN);
                if (obsidianResult.slot() == -1) return;
                if (antiCrystal_AntiSecondCrystal.get()) {
                    for (int i = 1;i <= antiCrystal_preBlockPlace.get();i++) {
                        if (BlockUtils.place(pos, obsidianResult, false, 0, false, false)) {
                            if (render.get())
                                RenderUtils.renderTickingBlock(pos, sideColor.get(), lineColor.get(), ShapeMode.Both, 0, fadeSpeed.get(), true, false);
                        }
                    }
                }
            }
            if (antiAnchor.get() && antiAnchor_Break.get() && BlockInteractionUtils.isBlockAtPos(pos, Blocks.RESPAWN_ANCHOR)) {
                blockState = mc.world.getBlockState(pos);
                charges = blockState.get(Properties.CHARGES);
                if (BlockInteractionUtils.isBlockAtPos(pos, Blocks.RESPAWN_ANCHOR) && charges > 0) {
                    stack = mc.player.getInventory().getStack(mc.player.getInventory().selectedSlot);
                    if (stack.getItem() == Items.GLOWSTONE) {
                        respawnAnchorResult = InvUtils.findInHotbar(Items.RESPAWN_ANCHOR);
                        if (respawnAnchorResult.slot() == -1) return;
                        pastSelect = mc.player.getInventory().selectedSlot;
                        mc.player.getInventory().selectedSlot = respawnAnchorResult.slot();
                        BlockUtils.interact(new BlockHitResult(PosUtils.blockPosToVec3d(pos), Direction.DOWN, pos, false), Hand.MAIN_HAND, false);
                        mc.player.getInventory().selectedSlot = pastSelect;
                        obsidianResult = InvUtils.findInHotbar(Items.OBSIDIAN);
                        if (obsidianResult.slot() == -1) return;
                        if (antiAnchor_AntiSecondAnchor.get()) {
                            for (int i = 1;i <= antiAnchor_preBlockPlace.get();i++) {
                                if (BlockUtils.place(pos, obsidianResult, false, 0, false, false)) {
                                    if (render.get()) RenderUtils.renderTickingBlock(pos, sideColor.get(), lineColor.get(), ShapeMode.Both, 0, fadeSpeed.get(), true, false);
                                }
                            }
                        }
                    } else {
                        BlockUtils.interact(new BlockHitResult(PosUtils.blockPosToVec3d(pos), Direction.DOWN, pos, false), Hand.MAIN_HAND, false);
                        obsidianResult = InvUtils.findInHotbar(Items.OBSIDIAN);

                        if (glowStoneBlocker.get()) { // Glow stone blocker
                            for (int i = 1;i <= 6;i++) {
                                FindItemResult glowStone;
                                glowStone = InvUtils.findInHotbar(Items.GLOWSTONE);
                                if (glowStone.slot() == -1) break; // 不要移除if语句！！！ 这个是有效判断！
                                BlockUtils.place(pos, glowStone, false, 0, false, false);
                            }
                        }

                        if (obsidianResult.slot() == -1) return;
                        if (antiAnchor_AntiSecondAnchor.get()) {
                            for (int i = 1;i <= antiAnchor_preBlockPlace.get();i++) {
                                if (BlockUtils.place(pos, obsidianResult, false, 0, false, false)) {
                                    if (render.get()) RenderUtils.renderTickingBlock(pos, sideColor.get(), lineColor.get(), ShapeMode.Both, 0, fadeSpeed.get(), true, false);
                                }
                            }
                        }
                    }
                } else {
                    if (autoCharge.get()) {
                        float anchorDamage_calc;
                        float playerHealth;
                        int pastSlot;

                        FindItemResult glowStoneResult;
                        FindItemResult obsidian;

                        if (autoCharge_Safe.get()) {
                            anchorDamage_calc = anchorDamage(mc.player, PosUtils.blockPosToVec3d(pos));
                            playerHealth = mc.player.getHealth();
                            if (playerHealth - anchorDamage_calc <= 0) return; //要是会导致玩家pop或者死亡就停止操作否则将继续
                        }

                        glowStoneResult = InvUtils.findInHotbar(Items.GLOWSTONE);
                        obsidian = InvUtils.findInHotbar(Items.OBSIDIAN);

                        if (glowStoneResult.slot() == -1) return;

                        pastSlot = mc.player.getInventory().selectedSlot;

                        mc.player.getInventory().selectedSlot = glowStoneResult.slot();
                        BlockUtils.interact(new BlockHitResult(PosUtils.blockPosToVec3d(pos), Direction.DOWN, pos, false), Hand.MAIN_HAND, false);

                        mc.player.getInventory().selectedSlot = pastSlot;

                        if (glowStoneBlocker.get()) { // Glow stone blocker
                            for (int i = 1;i <= 4;i++) {
                                FindItemResult glowStone;
                                glowStone = InvUtils.findInHotbar(Items.GLOWSTONE);
                                if (glowStone.slot() == -1) break; // 不要移除if语句！！！ 这个是有效判断！
                                BlockUtils.place(pos, glowStone, false, 0, false, false);
                            }
                        }

                        if (antiAnchor_AntiSecondAnchor.get()) {
                            for (int i = 1;i <= antiAnchor_preBlockPlace.get();i++) {
                                if (obsidian.slot() == -1) return;
                                BlockUtils.place(pos, obsidian, false, 0, false, false);
                            }
                        }
                    }
                }
            }
        }
    }

    private void processPendingMiners() {
        if (pendingMinerIds.isEmpty()) return;

        List<Integer> idsToProcess = new ArrayList<>(pendingMinerIds);

        for (Integer id : idsToProcess) {
            outputMiningInfo(id);
        }

        pendingMinerIds.clear();
    }
    private void outputMiningInfo(int id) {
        if (mc.world == null || mc.player == null) return;


        Entity entity = mc.world.getEntityById(id);

        String entityName = "Unknown";

        if (entity == null) return;

        entityName = entity.getName().getString();

        if (Objects.equals(lastMinerName, "")) {
            lastMinerName = entity.getName().getString();
            if (detectMine_FeedBack.get()) info(entityName + " is mining you!");
            if (detectMine_Sound.get()) {
                mc.player.playSound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP,
                    sound_volume.get().floatValue(),
                    sound_pitch.get().floatValue());
            }
        } else if (!Objects.equals(lastMinerName, entityName)) {
            lastMinerName = entity.getName().getString();
            if (detectMine_FeedBack.get()) info(entityName + " is mining you!");
            if (detectMine_Sound.get()) {
                mc.player.playSound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP,
                    sound_volume.get().floatValue(),
                    sound_pitch.get().floatValue());
            }
        }
    }

    @EventHandler
    private void onReceive(PacketEvent.Receive event) { //挖掘检测
        if (detectMine.get() == false) return;

        FindItemResult result;
        BlockPos breakingPos;

        if (event.packet instanceof BlockBreakingProgressS2CPacket packet) {
            // 将挖掘者ID添加到待处理列表，避免在网络线程中直接访问游戏世界
            if (isFeetPos(packet.getPos())) {
                pendingMinerIds.add(packet.getEntityId());
            }


            breakingPos = packet.getPos();
            result = InvUtils.findInHotbar(Items.OBSIDIAN);
            if (result.slot() == -1) return;

            if (isFeetPos(breakingPos)) {
                for (int i = 1;i <= preBlockPlace.get();i++) {
                    placeBlock(breakingPos, result);
                }
            }
        }
    }

    @EventHandler
    private void onTick(TickEvent.Pre event) {
        if (mc.player == null) return;

        // 在主线程中处理待处理的挖掘者ID
        processPendingMiners();

        FindItemResult obsidianResult;
        FindItemResult enderChestResult;

        BlockPos playerPos = mc.player.getBlockPos();

        obsidianResult = InvUtils.findInHotbar(Items.OBSIDIAN);
        DebugUtils.outputDebugLog("Obsidian result = " + obsidianResult.slot());
        enderChestResult = InvUtils.findInHotbar(Items.ENDER_CHEST);

        if (obsidianResult.slot() == -1) {
            if (!notified_obsidian) {
                error("No obsidian found!");
                notified_obsidian = true;
            }
            if (enderChest.get() == false) {
                if (noBlockDisable.get()) {
                    toggle();
                    return;
                }
            }
            if (enderChest.get()) {
                if (enderChestResult.slot() == -1) {
                    if (feedBack.get()) error("No Ender Chest and Obsidian found!");
                    if (noBlockDisable.get()) {
                        toggle();
                        return;
                    }
                } else {
                    obsidianResult = enderChestResult;
                    if (feedBack.get() && !notified_enderChest) {
                        info("Now we’ll use the Ender Chest to operate!");
                        notified_enderChest = true;
                    }
                }
            }
        }
        for (int i = 1; i <= preBlockPlace.get(); i++) {
            placeBlock(playerPos.add(1, 0, 0), obsidianResult);
            placeBlock(playerPos.add(-1, 0, 0), obsidianResult);
            placeBlock(playerPos.add(0, 0, 1), obsidianResult);
            placeBlock(playerPos.add(0, 0, -1), obsidianResult);
            for (int x = 1; x <= preBlockPlace.get(); x++) {
                if (down.get()) placeBlock(playerPos.add(0, -1, 0), obsidianResult);
            }
            for (int x = 1; x <= preBlockPlace_TopProtect.get(); x++) {
                if (top.get()) placeBlock(playerPos.add(0, 2, 0), obsidianResult);
            }
        }
        for (int i = 1; i <= preBlockPlace_doubleHeight.get(); i++) {
            if (doubleHeight.get()) {
                placeBlock(playerPos.add(1, 1, 0), obsidianResult);
                placeBlock(playerPos.add(-1, 1, 0), obsidianResult);
                placeBlock(playerPos.add(0, 1, 1), obsidianResult);
                placeBlock(playerPos.add(0, 1, -1), obsidianResult);
            }
        }
    }

    private boolean isFeetPos(BlockPos pos) {
        if (mc.player == null) return false;
        BlockPos playerPos;
        playerPos = mc.player.getBlockPos();
        feetPosList.clear();
        feetPosList.add(new BlockPos (1, 0, 0));
        feetPosList.add(new BlockPos (-1, 0, 0));
        feetPosList.add(new BlockPos (0, 0, 1));
        feetPosList.add(new BlockPos (0, 0, -1));

        if (doubleHeight.get()) {
            feetPosList.add(new BlockPos (1, 2, 0));
            feetPosList.add(new BlockPos (-1, 2, 0));
            feetPosList.add(new BlockPos (0, 2, 1));
            feetPosList.add(new BlockPos (0, 2, -1));
        }

        if (top.get()) feetPosList.add(new BlockPos(0, 2, 0));
        if (down.get()) feetPosList.add(new BlockPos (0, -1, 0));

        for (BlockPos blockPos : feetPosList) {
            if (pos == playerPos.add(blockPos.getX(), blockPos.getY(), blockPos.getZ())) {
                return true;
            }
        }
        return false;
    }
}


package com.omsent.addon.GliemtUtils;

import com.omsent.addon.modules.Setting_TargetSearchSetting;
import meteordevelopment.meteorclient.systems.friends.Friends;
import meteordevelopment.meteorclient.systems.modules.Modules;
import meteordevelopment.meteorclient.utils.entity.SortPriority;
import meteordevelopment.meteorclient.utils.entity.TargetUtils;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;

import java.util.Objects;

import static com.omsent.addon.GliemtUtils.GSafeUtils.nullCheck;
import static meteordevelopment.meteorclient.MeteorClient.mc;

public final class GTargetUtils {

    /**
     * 实体过滤 —— 两阶段 regarding 逻辑
     * @param entity 要检查的实体
     * @param rg     距离范围
     * @param ig     true=忽略好友(过滤好友) false=不过滤好友
     * @param forceRegarding  true=强制 regarding 模式（名单外一律拦截）
     * @param bypassRegarding true=跳过 regarding（用于 fallback 阶段）
     */
    private static boolean getEntityFiltering(Entity entity, double rg, boolean ig, boolean forceRegarding, boolean bypassRegarding) {
        Setting_TargetSearchSetting setting = Modules.get().get(Setting_TargetSearchSetting.class);
        String en = entity.getName().getString();

        if (entity == mc.player || entity.getType() != EntityType.PLAYER) return false;
        if ((entity instanceof LivingEntity && ((LivingEntity) entity).isDead()) || !entity.isAlive()) return false;
        if (PosUtils.getDistance3D(entity.getPos(), mc.player.getPos()) > rg) return false;
        if (Objects.equals(en, "omsent")) return false;

        // regarding 逻辑：名单里的强制放行（跳过好友过滤），名单外的拦截
        if (setting != null && !bypassRegarding && (setting.regarding.get() || forceRegarding)) {
            boolean inList = setting.regardingNames.get().stream()
                .anyMatch(name -> en.equalsIgnoreCase(name));
            if (inList) return true;  // 名单里 → 强制放行
            return false;              // 名单外 → 一律拦截（让调用方决定是否 fallback）
        }

        // ig=true 时忽略好友（过滤掉好友）
        if (ig && entity instanceof PlayerEntity player) {
            if (Friends.get().isFriend(player)) return false;
        }

        return true;
    }

    // 三参数便捷方法（给不需要 regarding 控制的调用方用）
    private static boolean getEntityFiltering(Entity entity, double rg, boolean ig) {
        Setting_TargetSearchSetting setting = Modules.get().get(Setting_TargetSearchSetting.class);
        return getEntityFiltering(entity, rg, ig, false, setting == null || !setting.regarding.get());
    }

    public static PlayerEntity findTarget(double range, SortPriority sortPriority, boolean ignF) throws RuntimeException {
        if (nullCheck()) return null;

        Setting_TargetSearchSetting setting = Modules.get().get(Setting_TargetSearchSetting.class);
        boolean unify = setting != null && setting.unifySetting.get();
        final double rg = unify ? setting.unifySetting_Range.get() : range;
        final SortPriority sp = unify ? setting.unifySetting_SortPriority.get()
            : (sortPriority != null ? sortPriority : SortPriority.LowestDistance);
        boolean ig = ignF;

        Entity target;
        boolean finalIg = ig;
        boolean regardingOn = setting != null && setting.regarding.get();

        if (regardingOn) {
            // 第一阶段：只在名单里选（名单外一律拦截）
            target = TargetUtils.get(entity -> getEntityFiltering(entity, rg, finalIg, true, false), sp);
            if (target != null) return (PlayerEntity) target;
            // 名单里没人 → priorityOnly=true 则 fallback 正常所有人，false 则返回 null
            if (!setting.priorityOnly.get()) return null;
            target = TargetUtils.get(entity -> getEntityFiltering(entity, rg, finalIg, false, true), sp);
        } else {
            target = TargetUtils.get(entity -> getEntityFiltering(entity, rg, finalIg, false, false), sp);
        }

        try {
            return (PlayerEntity) target;
        } catch (Exception e) {
            if (setting != null && !setting.forceCaughtAnyException.get()) throw e;
        }
        return null;
    }
    public static PlayerEntity findTarget(double range, boolean ignF) throws RuntimeException {
        if (nullCheck()) return null;

        Setting_TargetSearchSetting setting = Modules.get().get(Setting_TargetSearchSetting.class);
        boolean unify = setting != null && setting.unifySetting.get();
        final double rg = unify ? setting.unifySetting_Range.get() : range;
        final SortPriority sp = unify ? setting.unifySetting_SortPriority.get() : SortPriority.LowestDistance;
        boolean ig = ignF;

        Entity target;
        boolean finalIg = ig;
        boolean regardingOn = setting != null && setting.regarding.get();

        if (regardingOn) {
            target = TargetUtils.get(entity -> getEntityFiltering(entity, rg, finalIg, true, false), sp);
            if (target != null) return (PlayerEntity) target;
            if (!setting.priorityOnly.get()) return null;
            target = TargetUtils.get(entity -> getEntityFiltering(entity, rg, finalIg, false, true), sp);
        } else {
            target = TargetUtils.get(entity -> getEntityFiltering(entity, rg, finalIg, false, false), sp);
        }

        try {
            return (PlayerEntity) target;
        } catch (Exception e) {
            if (setting != null && !setting.forceCaughtAnyException.get()) throw e;
        }
        return null;
    }
    public static PlayerEntity getPlayerTarget(double range, SortPriority sortPriority) throws RuntimeException {
        if (nullCheck()) return null;

        Setting_TargetSearchSetting setting = Modules.get().get(Setting_TargetSearchSetting.class);
        boolean unify = setting != null && setting.unifySetting.get();
        final double rg = unify ? setting.unifySetting_Range.get() : range;
        final SortPriority sp = unify ? setting.unifySetting_SortPriority.get()
            : (sortPriority != null ? sortPriority : SortPriority.LowestDistance);
        boolean ig = true;

        Entity target;
        boolean finalIg = ig;
        boolean regardingOn = setting != null && setting.regarding.get();

        if (regardingOn) {
            target = TargetUtils.get(entity -> getEntityFiltering(entity, rg, finalIg, true, false), sp);
            if (target != null) return (PlayerEntity) target;
            if (setting.priorityOnly.get()) {
                target = TargetUtils.get(entity -> getEntityFiltering(entity, rg, finalIg, false, true), sp);
            } else {
                return null;
            }
        } else {
            target = TargetUtils.get(entity -> getEntityFiltering(entity, rg, finalIg, false, false), sp);
        }
        try {
            return (PlayerEntity) target;
        } catch (Exception e) {
            if (!setting.forceCaughtAnyException.get()) throw new RuntimeException(e);
        }
        return null;
    }

}

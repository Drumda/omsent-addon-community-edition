package com.omsent.addon.GliemtUtils;

import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.orbit.EventHandler;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import static meteordevelopment.meteorclient.MeteorClient.mc;

public final class DelayUtils {
    private DelayUtils() {
        //ignore
    }

    private static final ScheduledExecutorService scheduler =
        Executors.newSingleThreadScheduledExecutor();

    public static void Delay(Runnable task, long ms) {
        scheduler.schedule(() -> {
            if (mc != null) {
                mc.execute(task);
            }
        }, ms, TimeUnit.MILLISECONDS);
    }

    // 添加关闭方法
    public static void shutdown() {
        scheduler.shutdown();
    }
}

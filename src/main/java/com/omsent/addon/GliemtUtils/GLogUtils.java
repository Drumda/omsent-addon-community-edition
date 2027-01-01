package com.omsent.addon.GliemtUtils;

import com.omsent.addon.Utils.ChatUtils;
import meteordevelopment.meteorclient.systems.modules.Modules;
import net.minecraft.client.MinecraftClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static com.omsent.addon.GliemtUtils.GSafeUtils.nullCheck;
import static java.lang.System.exit;

public final class GLogUtils {
    private GLogUtils() {}

    public static final Logger logger = LoggerFactory.getLogger("Eterl logger");

    public static void log_info(String s) {
        outputLog(s, 0);
    }
    public static void log_error(String s) {
        outputLog(s, 3);
    }
    public static void log_debug(String s) {
        if (!DebugUtils.isDebugMode()) return;
        outputLog(s, 3);
    }
    public static void log_warn(String s) {
        outputLog(s, 2);
    }
    public static void log_unknown(String s) {
        outputLog(s, 4);
    }
    public static void log_fatal(String errorTag, String errorType, String errMessage, int exitCode) {

        MinecraftClient client = MinecraftClient.getInstance();

        System.out.println("!------------------!FATAL!------------------!");
        System.out.println("[ERROR TAG]     " + errorTag);
        System.out.println("[ERROR TYPE]    " + errorType);
        System.out.println("[ERROR MESSAGE] " + errMessage);
        System.out.println("[FROM]          " + "Eterl");
        System.out.println("!------------------!FATAL!------------------!");
        System.out.println("[omsent addon] [FATAL] STOPPING_PROCESS (EXIT_CODE=" + exitCode + ")");
        outputLog("Stopping logger...", 0);
        if (client == null) {
            exit(exitCode);
        } else {
            client.scheduleStop();
        }
    }

    private static void outputLog(String log, int type) {
            if (type == 0) logger.info(log);
            if (type == 1) logger.warn(log);
            if (type == 2) logger.error(log);
            if (type == 3) logger.debug(log);
            if (type == 4) logger.debug("!Unknown! {}", log);
    }

    private static void outputChatHUDMessage(String msg) {
        if (nullCheck()) return;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null) return;

        // ChatHud 的消息列表不是线程安全的。日志可能从网络线程 / 验证线程等
        // 非主线程产生，直接写入会与渲染线程竞争、破坏消息列表，导致聊天框整片
        // 不显示。这里统一切回主线程执行。
        if (client.isOnThread()) {
            ChatUtils.sendMsg("[Logger] " + msg);
        } else {
            client.execute(() -> ChatUtils.sendMsg("[Logger] " + msg));
        }
    }
}

package com.omsent.addon.GliemtUtils;

import java.awt.*;

public final class notificationUtils {
    private notificationUtils() {
        //私有构造器防止实例化
    }
    public static class Notification {
        public static void showNotification(String title, String message) {
            if (SystemTray.isSupported()) {
                SystemTray tray = SystemTray.getSystemTray();
                Image icon = Toolkit.getDefaultToolkit().getImage("path_to_icon");

                TrayIcon trayIcon = new TrayIcon(icon, "Notification");
                trayIcon.setImageAutoSize(true);

                try {
                    tray.add(trayIcon);
                } catch (AWTException e) {
                    System.out.println("TrayIcon could not be added.");
                }

                trayIcon.displayMessage(title, message, TrayIcon.MessageType.INFO);
            } else {
                System.out.println("System tray is not supported.");
            }
        }
    }
}

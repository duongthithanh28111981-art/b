package com.ducthang.headshotvip;

import java.io.File;

public class Bypass {
    public static boolean isFridaPresent() {
        if (new File("/data/local/tmp/frida-server").exists()) return true;
        if (new File("/data/local/tmp/re.frida.server").exists()) return true;
        return false;
    }

    public static boolean isDebuggable() {
        return android.os.Debug.isDebuggerConnected();
    }

    public static void cleanLogs() {
        File[] files = new File("/sdcard/").listFiles();
        if (files == null) return;
        for (File f : files) {
            String name = f.getName();
            if (name.endsWith(".log") || name.contains("Headshot")) {
                f.delete();
            }
        }
    }

    public static boolean isSafe() {
        return !isFridaPresent() && !isDebuggable();
    }
}

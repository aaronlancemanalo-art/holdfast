package com.aaron.holdfast;

import android.os.IBinder;

import java.io.BufferedReader;
import java.io.InputStreamReader;

/**
 * Run from the computer over the cable, never by the app itself:
 *
 *   adb shell "CLASSPATH=$(pm path com.aaron.holdfast | head -n1 | cut -d: -f2) \
 *       app_process /system/bin com.aaron.holdfast.KeepInstalled on"
 *
 * Android can mark a single app as "may not be uninstalled". The mark is kept in the phone's own
 * package list, so it holds after a restart and in Safe mode, where Holdfast itself can't run.
 * Only the computer's side of the cable may set or clear it. It gives Holdfast no extra rights,
 * and updates still install over it.
 *
 * "off" clears the mark, and only once tamper protection has been switched off in the app.
 */
public final class KeepInstalled {
    static final String PKG = "com.aaron.holdfast";

    private KeepInstalled() {
    }

    public static void main(String[] args) {
        int code = 1;
        try {
            code = run(args.length == 0 ? "status" : args[0]);
        } catch (Throwable t) {
            Throwable why = t.getCause() != null ? t.getCause() : t;
            System.out.println("FAILED: " + why);
        }
        System.out.flush();
        System.exit(code);
    }

    static int run(String what) throws Exception {
        if ("off".equals(what) && !mayRelease(protectionSetting())) {
            System.out.println("REFUSED: tamper protection is on. Turn it off in Holdfast first (24 hours).");
            return 2;
        }
        Object pm = packageManager();
        // The methods are looked up on the interface: the object's own class is private.
        Class<?> api = Class.forName("android.content.pm.IPackageManager");
        if ("on".equals(what) || "off".equals(what)) {
            api.getMethod("setBlockUninstallForUser", String.class, boolean.class, int.class)
                    .invoke(pm, PKG, "on".equals(what), 0);
        }
        // Said from what the phone now reports, not from what was asked for.
        boolean kept = (Boolean) api.getMethod("getBlockUninstallForUser", String.class, int.class).invoke(pm, PKG, 0);
        System.out.println(kept ? "KEPT: Holdfast can't be uninstalled." : "FREE: Holdfast can be uninstalled.");
        if ("on".equals(what)) return kept ? 0 : 1;
        if ("off".equals(what)) return kept ? 1 : 0;
        return 0;
    }

    /** Only a phone that says protection is on keeps the mark: "1" is written by Repair.apply. */
    static boolean mayRelease(String protection) {
        return protection == null || !"1".equals(protection.trim());
    }

    private static String protectionSetting() throws Exception {
        Process p = Runtime.getRuntime().exec(new String[]{"settings", "get", "global", Repair.PROTECTION_ON});
        try (BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream()))) {
            return r.readLine();
        }
    }

    private static Object packageManager() throws Exception {
        IBinder b = (IBinder) Class.forName("android.os.ServiceManager")
                .getMethod("getService", String.class).invoke(null, "package");
        return Class.forName("android.content.pm.IPackageManager$Stub")
                .getMethod("asInterface", IBinder.class).invoke(null, b);
    }
}

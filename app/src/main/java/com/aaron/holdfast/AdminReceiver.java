package com.aaron.holdfast;

import android.app.admin.DeviceAdminReceiver;
import android.app.admin.DevicePolicyManager;
import android.content.Context;
import android.content.Intent;

/**
 * Being a device admin means Android refuses to uninstall Holdfast until admin is turned off.
 * Android asks here before it lets anyone turn it off, which is the moment to step in.
 */
public class AdminReceiver extends DeviceAdminReceiver {
    static final String PROTECTED = "Holdfast's uninstall protection can't be switched off while "
            + "tamper protection is on. Turn that off in the app first (24 hours).";
    static final String WENT_OFF = "Uninstall protection was switched off. Open Holdfast and "
            + "switch it back on.";

    @Override
    public CharSequence onDisableRequested(Context context, Intent intent) {
        if (guardOn(context)) {
            interrupt(context, PROTECTED);
            return PROTECTED;
        }
        return "This removes Holdfast's uninstall protection.";
    }

    @Override
    public void onDisabled(Context context, Intent intent) {
        if (guardOn(context)) interrupt(context, WENT_OFF);
    }

    private static boolean guardOn(Context context) {
        try {
            return new Rules(context).isGuardOn();
        } catch (Throwable t) {
            return false;
        }
    }

    /** Step out, go home and lock the screen, through the blocker if it is running. */
    private static void interrupt(Context context, String reason) {
        BlockerService svc = BlockerService.instance;
        if (svc != null) {
            try {
                svc.interruptAdminChange(reason);
                return;
            } catch (Throwable ignored) {
            }
        }
        try {
            DevicePolicyManager dpm = (DevicePolicyManager) context.getSystemService(Context.DEVICE_POLICY_SERVICE);
            if (dpm != null) dpm.lockNow();
        } catch (Throwable ignored) {
            // No lock permission (uninstall protection switched on before this build) or
            // already off: nothing more can be done from here.
        }
    }
}

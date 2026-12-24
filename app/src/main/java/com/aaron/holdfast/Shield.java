package com.aaron.holdfast;

import android.accessibilityservice.AccessibilityService;
import android.content.Context;
import android.graphics.PixelFormat;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.View;
import android.view.WindowManager;

/**
 * An invisible sheet over the whole screen that swallows taps for a fraction of a second.
 * A Settings page can be tapped the moment it shows, which is sooner than it can be read. The
 * sheet covers that moment. It never takes focus, so the page under it can still be read, and
 * it always takes itself away again.
 */
final class Shield {
    /** No single stretch may last longer than this, whatever keeps asking for more. */
    static final long LONGEST_MS = 3000;

    private final AccessibilityService svc;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private View sheet;
    private long upSince;
    private long until;

    private final Runnable check = new Runnable() {
        @Override
        public void run() {
            long left = until - SystemClock.uptimeMillis();
            if (left > 0) handler.postDelayed(this, left);
            else down();
        }
    };

    Shield(AccessibilityService svc) {
        this.svc = svc;
    }

    boolean isUp() {
        return sheet != null;
    }

    /** Swallow taps for at least this long from now. */
    void up(long ms) {
        long now = SystemClock.uptimeMillis();
        if (sheet == null) {
            WindowManager wm = (WindowManager) svc.getSystemService(Context.WINDOW_SERVICE);
            if (wm == null) return;
            View v = new View(svc);
            WindowManager.LayoutParams lp = new WindowManager.LayoutParams(
                    WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                            | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                            | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                    PixelFormat.TRANSLUCENT);
            wm.addView(v, lp);
            sheet = v;
            upSince = now;
            until = 0;
        }
        until = Math.min(Math.max(until, now + ms), upSince + LONGEST_MS);
        handler.removeCallbacks(check);
        handler.postDelayed(check, Math.max(1, until - now));
    }

    void down() {
        handler.removeCallbacks(check);
        View v = sheet;
        sheet = null;
        if (v == null) return;
        try {
            ((WindowManager) svc.getSystemService(Context.WINDOW_SERVICE)).removeViewImmediate(v);
        } catch (Throwable ignored) {
            // Already gone with the service.
        }
    }
}

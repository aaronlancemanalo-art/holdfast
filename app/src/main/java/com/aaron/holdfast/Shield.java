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
    /** How long it may wait for a page that hasn't filled in yet. */
    static final long LONGEST_WAIT_MS = 1200;
    /** How long a page that is being closed is hidden as well as covered. */
    static final long DARK_MS = 700;

    /** Asked before the sheet goes away on its own: has the page under it been read and passed? */
    interface Gate {
        boolean mayDrop();
    }

    private final AccessibilityService svc;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private View sheet;
    private long upSince;
    private long until;
    private final Gate gate;

    private final Runnable lighten = new Runnable() {
        @Override
        public void run() {
            if (sheet != null) sheet.setBackgroundColor(0);
        }
    };

    private final Runnable check = new Runnable() {
        @Override
        public void run() {
            long left = until - SystemClock.uptimeMillis();
            if (left > 0) {
                handler.postDelayed(this, left);
                return;
            }
            boolean drop = true;
            if (SystemClock.uptimeMillis() - upSince < LONGEST_WAIT_MS) {
                try {
                    drop = gate.mayDrop();
                } catch (Throwable ignored) {
                    // Never keep the screen covered because of an error.
                }
            }
            if (drop && until <= SystemClock.uptimeMillis()) {
                down();
            } else if (sheet != null) {
                handler.removeCallbacks(this);
                handler.postDelayed(this, 50);
            }
        }
    };

    Shield(AccessibilityService svc, Gate gate) {
        this.svc = svc;
        this.gate = gate;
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

    /** The same, and the page can't be seen either: for a page that is being closed. */
    void upDark(long ms) {
        up(ms);
        if (sheet == null) return;
        sheet.setBackgroundColor(0xFF000000);
        handler.removeCallbacks(lighten);
        handler.postDelayed(lighten, DARK_MS);
    }

    void down() {
        handler.removeCallbacks(lighten);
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

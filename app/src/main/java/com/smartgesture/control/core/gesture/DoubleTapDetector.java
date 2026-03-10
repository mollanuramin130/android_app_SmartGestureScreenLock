package com.smartgesture.control.core.gesture;

import android.view.MotionEvent;

import com.smartgesture.control.core.constants.AppConstants;

/**
 * Detects double tap from MotionEvents.
 * Reusable for overlay or any touch source.
 */
public class DoubleTapDetector {

    private long lastTapTime = 0;
    private static final int MAX_TAP_DURATION_MS = 200;
    /** Max movement in pixels to still count as tap (approx 10dp on mdpi). */
    private static final float MAX_TAP_MOVEMENT_PX = 30f;
    private float downX;
    private float downY;

    /**
     * Call on every touch event. Returns true when a valid double tap is detected.
     */
    public boolean detectTap(MotionEvent event) {
        if (event == null) return false;

        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                downX = event.getX();
                downY = event.getY();
                return false;

            case MotionEvent.ACTION_UP: {
                long currentTime = System.currentTimeMillis();
                long downTime = event.getDownTime();
                long pressDuration = currentTime - downTime;

                if (pressDuration > MAX_TAP_DURATION_MS) {
                    return false;
                }

                float dx = event.getX() - downX;
                float dy = event.getY() - downY;
                if (dx * dx + dy * dy > MAX_TAP_MOVEMENT_PX * MAX_TAP_MOVEMENT_PX) {
                    return false;
                }

                if (currentTime - lastTapTime < AppConstants.DOUBLE_TAP_DELAY) {
                    lastTapTime = 0;
                    return true;
                }
                lastTapTime = currentTime;
                return false;
            }
            default:
                return false;
        }
    }

    /** Reset state (e.g. after cooldown or when disabling). */
    public void reset() {
        lastTapTime = 0;
    }
}

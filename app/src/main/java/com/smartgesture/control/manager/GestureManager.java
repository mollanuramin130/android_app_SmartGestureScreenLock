package com.smartgesture.control.manager;

import android.view.MotionEvent;

import com.smartgesture.control.core.constants.AppConstants;
import com.smartgesture.control.core.event.EventManager;
import com.smartgesture.control.core.event.GestureEvent;
import com.smartgesture.control.core.gesture.DoubleTapDetector;

/**
 * Central controller for gesture processing.
 * Delegates detection to DoubleTapDetector and dispatches events via EventManager.
 */
public final class GestureManager {

    private final DoubleTapDetector doubleTapDetector;
    private long lastActionTime = 0;

    public GestureManager() {
        this.doubleTapDetector = new DoubleTapDetector();
    }

    /**
     * Process touch event from overlay or any source. Dispatches gesture event on double tap.
     */
    public void processTouchEvent(MotionEvent event) {
        if (event == null) return;

        // Throttle: avoid re-triggering immediately after an action
        long now = System.currentTimeMillis();
        if (now - lastActionTime < AppConstants.GESTURE_COOLDOWN_MS) {
            return;
        }

        if (doubleTapDetector.detectTap(event)) {
            lastActionTime = now;
            GestureEvent gestureEvent = new GestureEvent(AppConstants.ACTION_SCREEN_LOCK);
            EventManager.getInstance().dispatchEvent(gestureEvent);
        }
    }

    public void reset() {
        doubleTapDetector.reset();
        lastActionTime = 0;
    }
}

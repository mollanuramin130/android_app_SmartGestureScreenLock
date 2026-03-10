package com.smartgesture.control.services.overlay;

import android.content.Context;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;

import androidx.annotation.NonNull;

import com.smartgesture.control.manager.GestureManager;

/**
 * Transparent overlay view that captures touch events and forwards them to GestureManager.
 * Returns true so we receive the full touch sequence (DOWN + UP); otherwise the system
 * may deliver ACTION_UP to the window below and double-tap detection never sees the tap.
 */
public class OverlayTouchView extends View {

    private GestureManager gestureManager;

    public OverlayTouchView(@NonNull Context context) {
        super(context);
        setClickable(true);
        setFocusable(false);
    }

    public void setGestureManager(@NonNull GestureManager gestureManager) {
        this.gestureManager = gestureManager;
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (gestureManager != null) {
            gestureManager.processTouchEvent(event);
        }
        return true;
    }
}

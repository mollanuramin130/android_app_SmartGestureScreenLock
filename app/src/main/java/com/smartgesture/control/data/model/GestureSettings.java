package com.smartgesture.control.data.model;

/**
 * Model for gesture-related settings.
 */
public class GestureSettings {

    private final boolean gestureServiceEnabled;
    private final boolean doubleTapEnabled;

    public GestureSettings(boolean gestureServiceEnabled, boolean doubleTapEnabled) {
        this.gestureServiceEnabled = gestureServiceEnabled;
        this.doubleTapEnabled = doubleTapEnabled;
    }

    public boolean isGestureServiceEnabled() {
        return gestureServiceEnabled;
    }

    public boolean isDoubleTapEnabled() {
        return doubleTapEnabled;
    }
}

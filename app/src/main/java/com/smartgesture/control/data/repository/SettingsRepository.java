package com.smartgesture.control.data.repository;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;

import com.smartgesture.control.core.constants.AppConstants;
import com.smartgesture.control.data.model.GestureSettings;

/**
 * Repository for app settings using SharedPreferences.
 */
public final class SettingsRepository {

    private static final String PREFS_NAME = "smart_gesture_prefs";
    private final SharedPreferences prefs;

    public SettingsRepository(@NonNull Context context) {
        this.prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public boolean isGestureServiceEnabled() {
        return prefs.getBoolean(AppConstants.PREF_GESTURE_SERVICE_ENABLED, false);
    }

    public void setGestureServiceEnabled(boolean enabled) {
        prefs.edit().putBoolean(AppConstants.PREF_GESTURE_SERVICE_ENABLED, enabled).apply();
    }

    public boolean isDoubleTapEnabled() {
        return prefs.getBoolean(AppConstants.PREF_DOUBLE_TAP_ENABLED, true);
    }

    public void setDoubleTapEnabled(boolean enabled) {
        prefs.edit().putBoolean(AppConstants.PREF_DOUBLE_TAP_ENABLED, enabled).apply();
    }

    public GestureSettings getGestureSettings() {
        return new GestureSettings(isGestureServiceEnabled(), isDoubleTapEnabled());
    }
}

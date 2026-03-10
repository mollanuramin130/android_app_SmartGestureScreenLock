package com.smartgesture.control.data.repository;

import android.content.Context;

import androidx.annotation.NonNull;

import com.smartgesture.control.data.model.GestureSettings;

/**
 * Repository for gesture-related data. Delegates to SettingsRepository.
 */
public final class GestureRepository {

    private final SettingsRepository settingsRepository;

    public GestureRepository(@NonNull Context context) {
        this.settingsRepository = new SettingsRepository(context);
    }

    public GestureSettings getSettings() {
        return settingsRepository.getGestureSettings();
    }

    public void setGestureServiceEnabled(boolean enabled) {
        settingsRepository.setGestureServiceEnabled(enabled);
    }

    public void setDoubleTapEnabled(boolean enabled) {
        settingsRepository.setDoubleTapEnabled(enabled);
    }
}

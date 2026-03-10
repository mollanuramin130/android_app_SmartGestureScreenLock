package com.smartgesture.control.manager;

import android.content.Context;

import androidx.annotation.NonNull;

import com.smartgesture.control.core.constants.AppConstants;
import com.smartgesture.control.core.event.EventListener;
import com.smartgesture.control.core.event.GestureEvent;
import com.smartgesture.control.data.repository.SettingsRepository;
import com.smartgesture.control.system.actions.ScreenLockAction;

/**
 * Listens to gesture events and executes corresponding system actions.
 */
public final class ActionManager implements EventListener {

    private final ScreenLockAction screenLockAction;
    private final SettingsRepository settingsRepository;

    public ActionManager(@NonNull Context context) {
        Context app = context.getApplicationContext();
        this.screenLockAction = new ScreenLockAction(app);
        this.settingsRepository = new SettingsRepository(app);
    }

    @Override
    public void onEvent(GestureEvent event) {
        if (event == null || event.getEventType() == null) return;
        if (!settingsRepository.isDoubleTapEnabled()) return;

        if (AppConstants.ACTION_SCREEN_LOCK.equals(event.getEventType())) {
            screenLockAction.lockScreen();
        }
    }
}

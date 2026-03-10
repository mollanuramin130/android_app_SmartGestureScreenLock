package com.smartgesture.control.core.event;

import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Central event dispatcher. Allows decoupled communication between
 * gesture detection, action execution, and UI.
 */
public final class EventManager {

    private static volatile EventManager instance;
    private final List<EventListener> listeners = new CopyOnWriteArrayList<>();

    private EventManager() {
    }

    @NonNull
    public static EventManager getInstance() {
        if (instance == null) {
            synchronized (EventManager.class) {
                if (instance == null) {
                    instance = new EventManager();
                }
            }
        }
        return instance;
    }

    public void registerListener(@NonNull EventListener listener) {
        if (!listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public void unregisterListener(@NonNull EventListener listener) {
        listeners.remove(listener);
    }

    public void dispatchEvent(@NonNull GestureEvent event) {
        for (EventListener listener : listeners) {
            try {
                listener.onEvent(event);
            } catch (Exception e) {
                // Log and continue so one listener failure doesn't break others
            }
        }
    }

    /** For testing: reset singleton. */
    public static void resetInstance() {
        synchronized (EventManager.class) {
            instance = null;
        }
    }
}

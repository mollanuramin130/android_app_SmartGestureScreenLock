package com.smartgesture.control.core.event;

/**
 * Listener interface for gesture events.
 * Implement to receive events from EventManager.
 */
public interface EventListener {

    void onEvent(GestureEvent event);
}

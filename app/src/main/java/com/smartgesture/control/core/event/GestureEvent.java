package com.smartgesture.control.core.event;

/**
 * Immutable event payload for gesture-related actions.
 * Used by the event-driven architecture for decoupled communication.
 */
public class GestureEvent {

    private final String eventType;
    private final long timestamp;

    public GestureEvent(String eventType) {
        this.eventType = eventType;
        this.timestamp = System.currentTimeMillis();
    }

    public GestureEvent(String eventType, long timestamp) {
        this.eventType = eventType;
        this.timestamp = timestamp;
    }

    public String getEventType() {
        return eventType;
    }

    public long getTimestamp() {
        return timestamp;
    }
}

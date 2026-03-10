package com.smartgesture.control.core.constants;

/**
 * Application-wide constants. Reusable across modules.
 */
public final class AppConstants {

    private AppConstants() {
    }

    /** Maximum delay (ms) between two taps to count as double tap. */
    public static final int DOUBLE_TAP_DELAY = 300;

    /** Action type for screen lock gesture. */
    public static final String ACTION_SCREEN_LOCK = "ACTION_SCREEN_LOCK";

    /** Notification channel ID for gesture service. */
    public static final String CHANNEL_GESTURE_SERVICE = "gesture_service_channel";

    /** Notification ID for foreground service. */
    public static final int NOTIFICATION_GESTURE_SERVICE = 1001;

    /** Intent action: hide overlay when app UI is visible. */
    public static final String ACTION_APP_IN_FOREGROUND = "com.smartgesture.control.APP_IN_FOREGROUND";

    /** Intent action: show overlay when app goes to background. */
    public static final String ACTION_APP_IN_BACKGROUND = "com.smartgesture.control.APP_IN_BACKGROUND";

    /** Preference key: gesture service enabled. */
    public static final String PREF_GESTURE_SERVICE_ENABLED = "gesture_service_enabled";

    /** Preference key: double tap feature enabled. */
    public static final String PREF_DOUBLE_TAP_ENABLED = "double_tap_enabled";

    /** Cooldown (ms) after executing action to prevent rapid re-trigger. */
    public static final long GESTURE_COOLDOWN_MS = 500;
}

package com.smartgesture.control.services.gesture;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;
import android.view.WindowManager;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

import com.smartgesture.control.R;
import com.smartgesture.control.core.constants.AppConstants;
import com.smartgesture.control.core.event.EventManager;
import com.smartgesture.control.manager.ActionManager;
import com.smartgesture.control.manager.GestureManager;
import com.smartgesture.control.services.overlay.OverlayTouchView;
import com.smartgesture.control.ui.activity.MainActivity;

/**
 * Foreground service that shows a transparent overlay and captures touch events
 * for double-tap detection. Forwards events to GestureManager.
 */
public class GestureService extends Service {

    private WindowManager windowManager;
    private OverlayTouchView overlayView;
    private GestureManager gestureManager;
    private ActionManager actionManager;
    private WindowManager.LayoutParams overlayParams;

    @Override
    public void onCreate() {
        super.onCreate();
        gestureManager = new GestureManager();
        actionManager = new ActionManager(this);
        EventManager.getInstance().registerListener(actionManager);
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        overlayView = new OverlayTouchView(this);
        overlayView.setGestureManager(gestureManager);
        overlayParams = createOverlayLayoutParams();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null) {
            String action = intent.getAction();
            if (AppConstants.ACTION_APP_IN_FOREGROUND.equals(action)) {
                hideOverlay();
                return START_STICKY;
            }
            if (AppConstants.ACTION_APP_IN_BACKGROUND.equals(action)) {
                showOverlay();
                return START_STICKY;
            }
        }
        startForeground(AppConstants.NOTIFICATION_GESTURE_SERVICE, createNotification());
        showOverlay();
        return START_STICKY;
    }

    /** Removes overlay so touches reach our app when MainActivity is visible. */
    private void hideOverlay() {
        if (overlayView != null && overlayView.getParent() != null) {
            try {
                windowManager.removeView(overlayView);
            } catch (Exception ignored) {
            }
        }
    }

    /** Shows overlay for gesture detection when app is in background. */
    private void showOverlay() {
        if (overlayView != null && overlayView.getParent() == null) {
            try {
                windowManager.addView(overlayView, overlayParams);
            } catch (Exception e) {
                stopSelf();
            }
        }
    }

    @Override
    public void onDestroy() {
        if (actionManager != null) {
            EventManager.getInstance().unregisterListener(actionManager);
        }
        if (overlayView != null && overlayView.getParent() != null) {
            windowManager.removeView(overlayView);
        }
        if (gestureManager != null) {
            gestureManager.reset();
        }
        super.onDestroy();
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private WindowManager.LayoutParams createOverlayLayoutParams() {
        int type = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;

        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                type,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                        | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                android.graphics.PixelFormat.TRANSLUCENT
        );
        params.x = 0;
        params.y = 0;
        return params;
    }

    private Notification createNotification() {
        createChannelIfNeeded();
        Intent open = new Intent(this, MainActivity.class);
        open.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent pending = PendingIntent.getActivity(
                this, 0, open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        return new NotificationCompat.Builder(this, AppConstants.CHANNEL_GESTURE_SERVICE)
                .setContentTitle(getString(R.string.notification_title))
                .setContentText(getString(R.string.notification_text))
                .setSmallIcon(R.drawable.ic_gesture)
                .setContentIntent(pending)
                .setOngoing(true)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .setCategory(NotificationCompat.CATEGORY_SERVICE)
                .build();
    }

    private void createChannelIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    AppConstants.CHANNEL_GESTURE_SERVICE,
                    getString(R.string.channel_gesture_name),
                    NotificationManager.IMPORTANCE_LOW
            );
            channel.setShowBadge(false);
            NotificationManager nm = getSystemService(NotificationManager.class);
            if (nm != null) nm.createNotificationChannel(channel);
        }
    }
}

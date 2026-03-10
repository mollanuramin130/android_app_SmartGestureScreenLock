package com.smartgesture.control.system.actions;

import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Context;

import androidx.annotation.NonNull;

import com.smartgesture.control.system.deviceadmin.DeviceAdminReceiver;

/**
 * Executes system screen lock via DevicePolicyManager.
 * Requires device admin to be enabled.
 */
public final class ScreenLockAction {

    private final DevicePolicyManager devicePolicyManager;
    private final ComponentName adminComponent;

    public ScreenLockAction(@NonNull Context context) {
        this.devicePolicyManager = (DevicePolicyManager)
                context.getSystemService(Context.DEVICE_POLICY_SERVICE);
        this.adminComponent = new ComponentName(context, DeviceAdminReceiver.class);
    }

    /**
     * Locks the device immediately if this app is an active device admin.
     */
    public void lockScreen() {
        if (devicePolicyManager != null && devicePolicyManager.isAdminActive(adminComponent)) {
            devicePolicyManager.lockNow();
        }
    }

    public boolean isLockSupported() {
        return devicePolicyManager != null && devicePolicyManager.isAdminActive(adminComponent);
    }
}

package com.smartgesture.control.system.deviceadmin;

import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

import com.smartgesture.control.R;

/**
 * Device admin receiver for screen lock capability.
 * Declared in manifest with device_admin meta-data.
 */
public class DeviceAdminReceiver extends android.app.admin.DeviceAdminReceiver {

    @Override
    public void onEnabled(Context context, Intent intent) {
        super.onEnabled(context, intent);
        Toast.makeText(context, R.string.device_admin_enabled, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDisabled(Context context, Intent intent) {
        super.onDisabled(context, intent);
        Toast.makeText(context, R.string.device_admin_disabled, Toast.LENGTH_SHORT).show();
    }
}

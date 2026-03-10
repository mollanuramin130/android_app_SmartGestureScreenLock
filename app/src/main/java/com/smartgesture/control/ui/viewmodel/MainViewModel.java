package com.smartgesture.control.ui.viewmodel;

import android.app.Application;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.smartgesture.control.data.model.GestureSettings;
import com.smartgesture.control.data.repository.GestureRepository;
import com.smartgesture.control.system.deviceadmin.DeviceAdminReceiver;

/**
 * ViewModel for MainActivity. Handles UI state and user actions.
 */
public class MainViewModel extends AndroidViewModel {

    private final GestureRepository gestureRepository;
    private final MutableLiveData<GestureSettings> settingsLiveData = new MutableLiveData<>();
    private final MutableLiveData<Boolean> deviceAdminEnabled = new MutableLiveData<>(false);

    public MainViewModel(@NonNull Application application) {
        super(application);
        gestureRepository = new GestureRepository(application);
        loadSettings();
        refreshDeviceAdminStatus();
    }

    public LiveData<GestureSettings> getSettings() {
        return settingsLiveData;
    }

    public LiveData<Boolean> isDeviceAdminEnabled() {
        return deviceAdminEnabled;
    }

    public void loadSettings() {
        settingsLiveData.setValue(gestureRepository.getSettings());
    }

    public void setGestureServiceEnabled(boolean enabled) {
        gestureRepository.setGestureServiceEnabled(enabled);
        loadSettings();
    }

    public void setDoubleTapEnabled(boolean enabled) {
        gestureRepository.setDoubleTapEnabled(enabled);
        loadSettings();
    }

    public void refreshDeviceAdminStatus() {
        Context context = getApplication();
        DevicePolicyManager dpm = (DevicePolicyManager) context.getSystemService(Context.DEVICE_POLICY_SERVICE);
        ComponentName admin = new ComponentName(context, DeviceAdminReceiver.class);
        deviceAdminEnabled.setValue(dpm != null && dpm.isAdminActive(admin));
    }

    public Intent getEnableDeviceAdminIntent() {
        return new Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN)
                .putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, new ComponentName(getApplication(), DeviceAdminReceiver.class))
                .putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION, getApplication().getString(com.smartgesture.control.R.string.device_admin_explanation));
    }
}

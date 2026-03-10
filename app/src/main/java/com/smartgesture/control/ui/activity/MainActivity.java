package com.smartgesture.control.ui.activity;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationManagerCompat;
import androidx.lifecycle.ViewModelProvider;

import com.smartgesture.control.R;
import com.smartgesture.control.core.constants.AppConstants;
import com.smartgesture.control.core.permissions.PermissionHelper;
import com.smartgesture.control.data.repository.SettingsRepository;
import com.smartgesture.control.databinding.ActivityMainBinding;
import com.smartgesture.control.services.gesture.GestureService;
import com.smartgesture.control.ui.viewmodel.MainViewModel;

/**
 * Main screen: enable device admin, start gesture service, toggle double tap.
 */
public class MainActivity extends AppCompatActivity {

    private static final int REQUEST_OVERLAY = 1001;

    private ActivityMainBinding binding;
    private MainViewModel viewModel;
    private ActivityResultLauncher<Intent> deviceAdminLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(MainViewModel.class);

        deviceAdminLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    viewModel.refreshDeviceAdminStatus();
                    if (result.getResultCode() == RESULT_OK) {
                        Toast.makeText(this, R.string.device_admin_enabled, Toast.LENGTH_SHORT).show();
                    }
                }
        );

        viewModel.getSettings().observe(this, settings -> {
            if (settings == null) return;
            binding.switchGestureService.setChecked(settings.isGestureServiceEnabled());
            binding.switchDoubleTap.setChecked(settings.isDoubleTapEnabled());
        });

        viewModel.isDeviceAdminEnabled().observe(this, enabled -> {
            binding.btnEnableDeviceAdmin.setEnabled(!Boolean.TRUE.equals(enabled));
            binding.textDeviceAdminStatus.setText(Boolean.TRUE.equals(enabled)
                    ? getString(R.string.status_device_admin_on)
                    : getString(R.string.status_device_admin_off));
        });

        binding.btnEnableDeviceAdmin.setOnClickListener(v -> {
            if (Boolean.TRUE.equals(viewModel.isDeviceAdminEnabled().getValue())) return;
            deviceAdminLauncher.launch(viewModel.getEnableDeviceAdminIntent());
        });

        binding.switchGestureService.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                if (!PermissionHelper.canDrawOverlays(this)) {
                    PermissionHelper.requestOverlayPermission(this, REQUEST_OVERLAY);
                    buttonView.setChecked(false);
                    return;
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    if (!NotificationManagerCompat.from(this).areNotificationsEnabled()) {
                        requestNotificationPermission();
                        buttonView.setChecked(false);
                        return;
                    }
                }
                startGestureService();
                // Keep overlay hidden while user is still in the app
                sendOverlayVisibilityIntent(true);
            } else {
                stopGestureService();
            }
            viewModel.setGestureServiceEnabled(isChecked);
        });

        binding.switchDoubleTap.setOnCheckedChangeListener((buttonView, isChecked) ->
                viewModel.setDoubleTapEnabled(isChecked));
    }

    @Override
    protected void onResume() {
        super.onResume();
        viewModel.refreshDeviceAdminStatus();
        viewModel.loadSettings();
        // Hide overlay when our app is visible so touches reach Enable Device Admin, switches, etc.
        if (new SettingsRepository(this).isGestureServiceEnabled()) {
            sendOverlayVisibilityIntent(true);
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        // Show overlay again when user leaves the app (only if gesture service is enabled)
        if (new SettingsRepository(this).isGestureServiceEnabled()) {
            sendOverlayVisibilityIntent(false);
        }
    }

    private void sendOverlayVisibilityIntent(boolean appInForeground) {
        Intent intent = new Intent(this, GestureService.class);
        intent.setAction(appInForeground ? AppConstants.ACTION_APP_IN_FOREGROUND
                : AppConstants.ACTION_APP_IN_BACKGROUND);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            startForegroundService(intent);
        } else {
            startService(intent);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_OVERLAY && resultCode == RESULT_OK) {
            if (PermissionHelper.canDrawOverlays(this)) {
                binding.switchGestureService.setChecked(true);
                viewModel.setGestureServiceEnabled(true);
                startGestureService();
            }
        }
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 0);
        }
    }

    private void startGestureService() {
        Intent intent = new Intent(this, GestureService.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent);
        } else {
            startService(intent);
        }
    }

    private void stopGestureService() {
        stopService(new Intent(this, GestureService.class));
    }
}

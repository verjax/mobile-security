package com.example.securilearn;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

import java.util.Objects;

public class SecurityBroadcastReceiver extends BroadcastReceiver {
    private static final String TAG = "SecurityReceiver";

    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        Log.d(TAG, "Received broadcast: " + action);

        if (Intent.ACTION_BOOT_COMPLETED.equals(action)) {
            Log.d(TAG, "Device booted - could start malicious service here");
            // This is how malware often achieves persistence
        } else if (Intent.ACTION_BATTERY_CHANGED.equals(action)) {
            int level = intent.getIntExtra(android.os.BatteryManager.EXTRA_LEVEL, -1);
            Log.d(TAG, "Battery level changed: " + level + "%");
        } else if (Intent.ACTION_PACKAGE_ADDED.equals(action)) {
            String packageName = Objects.requireNonNull(intent.getData()).getSchemeSpecificPart();
            Log.d(TAG, "New package installed: " + packageName);
        } else if ("com.example.securilearn.CUSTOM_ACTION".equals(action)) {
            String customData = intent.getStringExtra("custom_data");
            Log.d(TAG, "Custom broadcast received: " + customData);
        }
    }
}
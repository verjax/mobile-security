package com.example.securilearn;

import android.content.Context;
import android.os.Build;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.content.Intent;
import android.content.IntentFilter;
import android.util.Log;
import android.widget.Button;

public class ComponentDemoActivity extends AppCompatActivity {
    private static final String TAG = "ComponentDemo";
    private SecurityBroadcastReceiver customReceiver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_component_demo);

        Log.d(TAG, "ComponentDemoActivity created");
        setupButtons();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerDynamicReceiver();
        }
    }

    private void setupButtons() {
        Button startServiceBtn = findViewById(R.id.btn_start_service);
        Button stopServiceBtn = findViewById(R.id.btn_stop_service);
        Button sendBroadcastBtn = findViewById(R.id.btn_send_broadcast);
        Button explicitIntentBtn = findViewById(R.id.btn_explicit_intent);
        Button implicitIntentBtn = findViewById(R.id.btn_implicit_intent);

        startServiceBtn.setOnClickListener(v -> {
            Log.d(TAG, "Starting service");
            Intent serviceIntent = new Intent(this, LearningService.class);
            serviceIntent.putExtra("action", "start_work");
            serviceIntent.putExtra("data", "important_data");
            startService(serviceIntent);
        });

        stopServiceBtn.setOnClickListener(v -> {
            Log.d(TAG, "Stopping service");
            Intent serviceIntent = new Intent(this, LearningService.class);
            stopService(serviceIntent);
        });

        sendBroadcastBtn.setOnClickListener(v -> {
            Log.d(TAG, "Sending custom broadcast");
            Intent broadcastIntent = new Intent("com.example.securilearn.CUSTOM_ACTION");
            broadcastIntent.putExtra("custom_data", "sensitive_information");
            sendBroadcast(broadcastIntent);
        });

        explicitIntentBtn.setOnClickListener(v -> {
            Log.d(TAG, "Sending explicit intent");
            Intent explicit = new Intent(this, PermissionDemoActivity.class);
            explicit.putExtra("data", "secure_data_transfer");
            startActivity(explicit);
        });

        implicitIntentBtn.setOnClickListener(v -> {
            Log.d(TAG, "Sending implicit intent - potential security risk");
            Intent implicit = new Intent();
            implicit.setAction("com.example.CUSTOM_ACTION");
            implicit.putExtra("sensitive_data", "this_could_leak");

            // Check if any app can handle this
            if (implicit.resolveActivity(getPackageManager()) != null) {
                startActivity(implicit);
            } else {
                Log.d(TAG, "No app can handle this intent");
            }
        });
    }

    @RequiresApi(api = Build.VERSION_CODES.TIRAMISU)
    private void registerDynamicReceiver() {
        // Register receiver dynamically for custom broadcasts
        customReceiver = new SecurityBroadcastReceiver();
        IntentFilter filter = new IntentFilter();
        filter.addAction("com.example.securilearn.CUSTOM_ACTION");
        registerReceiver(customReceiver, filter, Context.RECEIVER_EXPORTED);

        Log.d(TAG, "Dynamic receiver registered");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (customReceiver != null) {
            unregisterReceiver(customReceiver);
            Log.d(TAG, "Dynamic receiver unregistered");
        }
    }
}
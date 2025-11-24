package com.example.securilearn;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Environment;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class DataStorageActivity extends AppCompatActivity {
    private static final String TAG = "DataStorage";
    private TextView statusText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_data_storage);

        Log.d(TAG, "DataStorageActivity created");

        statusText = findViewById(R.id.tv_storage_status);
        setupButtons();
        showStorageInfo();
    }

    private void setupButtons() {
        Button internalBtn = findViewById(R.id.btn_internal_storage);
        Button externalBtn = findViewById(R.id.btn_external_storage);
        Button prefsBtn = findViewById(R.id.btn_shared_prefs);
        Button unsafeBtn = findViewById(R.id.btn_unsafe_storage);

        internalBtn.setOnClickListener(v -> demonstrateInternalStorage());
        externalBtn.setOnClickListener(v -> demonstrateExternalStorage());
        prefsBtn.setOnClickListener(v -> demonstrateSharedPreferences());
        unsafeBtn.setOnClickListener(v -> demonstrateUnsafeStorage());
    }

    private void demonstrateInternalStorage() {
        Log.d(TAG, "Demonstrating internal storage (secure)");
        try {
            // Private internal storage - only this app can access
            String filename = "secure_data.txt";
            String content = "Sensitive user information: password123, credit_card=4111111111111111";

            FileOutputStream fos = openFileOutput(filename, Context.MODE_PRIVATE);
            fos.write(content.getBytes());
            fos.close();

            Log.d(TAG, "Secure data written to internal storage");
            updateStatus("✓ Secure data written to internal storage");

            // Show file location
            File internalFile = new File(getFilesDir(), filename);
            Log.d(TAG, "File location: " + internalFile.getAbsolutePath());

        } catch (IOException e) {
            Log.e(TAG, "Error writing to internal storage", e);
            updateStatus("✗ Error writing to internal storage");
        }
    }

    private void demonstrateExternalStorage() {
        Log.d(TAG, "Demonstrating external storage (less secure)");

        if (Environment.getExternalStorageState().equals(Environment.MEDIA_MOUNTED)) {
            try {
                File externalDir = getExternalFilesDir(null);
                File externalFile = new File(externalDir, "less_secure_data.txt");

                FileOutputStream fos = new FileOutputStream(externalFile);
                fos.write("This data could be accessible by other apps".getBytes());
                fos.close();

                Log.d(TAG, "Data written to external storage: " + externalFile.getAbsolutePath());
                updateStatus("✓ Data written to external storage (less secure)");

            } catch (IOException e) {
                Log.e(TAG, "Error writing to external storage", e);
                updateStatus("✗ Error writing to external storage");
            }
        } else {
            Log.w(TAG, "External storage not available");
            updateStatus("✗ External storage not available");
        }
    }

    private void demonstrateSharedPreferences() {
        Log.d(TAG, "Demonstrating SharedPreferences");

        // Standard SharedPreferences (readable in root)
        SharedPreferences prefs = getSharedPreferences("app_settings", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();

        // Store sensitive data (bad practice for demo)
        editor.putString("username", "john.doe@email.com");
        editor.putString("password", "supersecretpassword123");
        editor.putString("api_key", "sk_test_1234567890abcdef");
        editor.putBoolean("remember_login", true);
        editor.apply();

        Log.d(TAG, "Credentials stored in SharedPreferences");
        updateStatus("✓ Credentials stored in SharedPreferences (check with root!)");

        // Show preferences location
        String prefsPath = "/data/data/" + getPackageName() + "/shared_prefs/app_settings.xml";
        Log.d(TAG, "Preferences location: " + prefsPath);
    }

    private void demonstrateUnsafeStorage() {
        Log.d(TAG, "Demonstrating unsafe storage practices");

        try {
            // World-readable file (very insecure - deprecated but good for learning)
            String filename = "unsafe_data.txt";
            String sensitiveData = "API_KEY=sk_live_dangerous_key_123\n" +
                    "DATABASE_PASSWORD=admin123\n" +
                    "SECRET_TOKEN=jwt_token_here";

            // This would be MODE_WORLD_READABLE in older Android versions
            FileOutputStream fos = openFileOutput(filename, Context.MODE_PRIVATE);
            fos.write(sensitiveData.getBytes());
            fos.close();

            Log.w(TAG, "Sensitive data written unsafely!");
            updateStatus("⚠ Unsafe storage demonstrated (check logs for sensitive data)");

        } catch (IOException e) {
            Log.e(TAG, "Error in unsafe storage demo", e);
        }
    }

    private void showStorageInfo() {
        StringBuilder info = new StringBuilder("Storage Locations:\n\n");

        info.append("Internal: ").append(getFilesDir().getAbsolutePath()).append("\n");
        info.append("External: ").append(getExternalFilesDir(null)).append("\n");
        info.append("Cache: ").append(getCacheDir().getAbsolutePath()).append("\n");
        info.append("SharedPrefs: /data/data/").append(getPackageName()).append("/shared_prefs/\n");

        statusText.setText(info.toString());
    }

    private void updateStatus(String message) {
        String currentText = statusText.getText().toString();
        statusText.setText(currentText + "\n" + message);
    }
}
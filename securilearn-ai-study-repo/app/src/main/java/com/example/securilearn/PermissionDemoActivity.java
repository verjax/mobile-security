package com.example.securilearn;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class PermissionDemoActivity extends AppCompatActivity {
    private static final String TAG = "PermissionDemo";
    private static final int LOCATION_PERMISSION_REQUEST = 1001;
    private static final int SMS_PERMISSION_REQUEST = 1002;
    private static final int CONTACTS_PERMISSION_REQUEST = 1003;

    private TextView statusText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_permission_demo);

        Log.d(TAG, "PermissionDemoActivity created");

        statusText = findViewById(R.id.tv_permission_status);
        setupButtons();
        displayPermissionStatus();
    }

    private void setupButtons() {
        Button locationBtn = findViewById(R.id.btn_request_location);
        Button smsBtn = findViewById(R.id.btn_request_sms);
        Button contactsBtn = findViewById(R.id.btn_request_contacts);

        locationBtn.setOnClickListener(v -> requestLocationPermission());
        smsBtn.setOnClickListener(v -> requestSmsPermission());
        contactsBtn.setOnClickListener(v -> requestContactsPermission());
    }

    private void requestLocationPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {

            Log.d(TAG, "Requesting location permission");
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_REQUEST);
        } else {
            Log.d(TAG, "Location permission already granted");
            useLocationPermission();
        }
    }

    private void requestSmsPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS)
                != PackageManager.PERMISSION_GRANTED) {

            Log.d(TAG, "Requesting SMS permission");
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.SEND_SMS, Manifest.permission.READ_SMS},
                    SMS_PERMISSION_REQUEST);
        } else {
            Log.d(TAG, "SMS permission already granted");
            useSmsPermission();
        }
    }

    private void requestContactsPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CONTACTS)
                != PackageManager.PERMISSION_GRANTED) {

            Log.d(TAG, "Requesting contacts permission");
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.READ_CONTACTS},
                    CONTACTS_PERMISSION_REQUEST);
        } else {
            Log.d(TAG, "Contacts permission already granted");
            useContactsPermission();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        Log.d(TAG, "Permission result received for request: " + requestCode);

        switch (requestCode) {
            case LOCATION_PERMISSION_REQUEST:
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    Log.d(TAG, "Location permission granted");
                    useLocationPermission();
                } else {
                    Log.d(TAG, "Location permission denied");
                    Toast.makeText(this, "Location permission denied", Toast.LENGTH_SHORT).show();
                }
                break;
            case SMS_PERMISSION_REQUEST:
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    Log.d(TAG, "SMS permission granted");
                    useSmsPermission();
                } else {
                    Log.d(TAG, "SMS permission denied");
                    Toast.makeText(this, "SMS permission denied", Toast.LENGTH_SHORT).show();
                }
                break;
            case CONTACTS_PERMISSION_REQUEST:
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    Log.d(TAG, "Contacts permission granted");
                    useContactsPermission();
                } else {
                    Log.d(TAG, "Contacts permission denied");
                    Toast.makeText(this, "Contacts permission denied", Toast.LENGTH_SHORT).show();
                }
                break;
        }
        displayPermissionStatus();
    }

    private void useLocationPermission() {
        // Demonstrate location access
        Log.d(TAG, "Using location permission");
        Toast.makeText(this, "Location permission is now available!", Toast.LENGTH_SHORT).show();
        // Implementation would get location here
    }

    private void useSmsPermission() {
        Log.d(TAG, "Using SMS permission");
        Toast.makeText(this, "SMS permission is now available!", Toast.LENGTH_SHORT).show();
        // Implementation would access SMS here
    }

    private void useContactsPermission() {
        Log.d(TAG, "Using contacts permission");
        Toast.makeText(this, "Contacts permission is now available!", Toast.LENGTH_SHORT).show();
        // Implementation would read contacts here
    }

    private void displayPermissionStatus() {
        StringBuilder status = new StringBuilder("Permission Status:\n\n");

        String locationStatus = (ContextCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED)
                ? "GRANTED" : "DENIED";
        status.append("Location: ").append(locationStatus).append("\n");

        String smsStatus = (ContextCompat.checkSelfPermission(this,
                Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED)
                ? "GRANTED" : "DENIED";
        status.append("SMS: ").append(smsStatus).append("\n");

        String contactsStatus = (ContextCompat.checkSelfPermission(this,
                Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED)
                ? "GRANTED" : "DENIED";
        status.append("Contacts: ").append(contactsStatus).append("\n");

        statusText.setText(status.toString());
    }
}
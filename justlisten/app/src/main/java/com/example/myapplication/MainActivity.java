package com.example.myapplication;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import android.content.BroadcastReceiver;
import android.content.IntentFilter;
import android.os.Bundle;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MOBIOTSEC";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        BroadcastReceiver br = new MyBroadcastReceiver();
        ContextCompat.registerReceiver(this, br, new IntentFilter("victim.app.FLAG_ANNOUNCEMENT"), ContextCompat.RECEIVER_EXPORTED);
    }
}

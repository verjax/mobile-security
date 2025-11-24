package com.example.securilearn;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Log for analysis
        android.util.Log.d("MOBILESEC", "MainActivity created");

        setupNavigationButtons();
    }

    private void setupNavigationButtons() {
        Button permissionBtn = findViewById(R.id.btn_permissions);
        Button componentBtn = findViewById(R.id.btn_components);
        Button dataBtn = findViewById(R.id.btn_data_storage);
        Button networkBtn = findViewById(R.id.btn_network);

        permissionBtn.setOnClickListener(v -> {
            startActivity(new Intent(this, PermissionDemoActivity.class));
        });

        componentBtn.setOnClickListener(v -> {
            startActivity(new Intent(this, ComponentDemoActivity.class));
        });

        dataBtn.setOnClickListener(v -> {
            startActivity(new Intent(this, DataStorageActivity.class));
        });
        networkBtn.setOnClickListener(v -> {
            startActivity(new Intent(this, NetworkSecurityActivity.class));
        });

    }
}
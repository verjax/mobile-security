package com.example.maliciousapp;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class FileHasher extends AppCompatActivity {
    private static final String TAG = "MOBIOTSEC";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_file_hasher);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        Intent intent = getIntent();
        Log.i(TAG, "Dat: " + intent.getData().toString() );
        handleFileHashing(intent);
    }


    private void handleFileHashing(Intent intent) {
        Uri fileUri = intent.getData();
        if (fileUri != null) {
            try {
                String hash = calcHash(intent.getData().toString());
                Log.i(TAG, "Hash: " + hash );

                // Return result
                Intent resultIntent = new Intent();
                resultIntent.putExtra("hash", hash);
                setResult(Activity.RESULT_OK, resultIntent);
                finish();
            } catch (Exception e) {
                setResult(Activity.RESULT_CANCELED);
                Log.i(TAG, "EXception: " + e.getMessage() );
                finish();
            }
        }
    }

    protected String calcHash(String uriString) throws NoSuchAlgorithmException {
        String hash = "";
        Uri uri = Uri.parse(uriString);

        try {
            InputStream in = getContentResolver().openInputStream(uri);
            BufferedReader r = new BufferedReader(new InputStreamReader(in));
            StringBuilder total = new StringBuilder();
            for (String line; (line = r.readLine()) != null; ) {
                total.append(line);
            }

            hash = total.toString();
            Log.i(TAG, "Hash String: " + hash);

        } catch (Exception e) {
            e.printStackTrace();
            Log.e(TAG,"InputStream Exception");
        }

        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] sha256 = md.digest(hash.getBytes(StandardCharsets.UTF_8));

        hash = bytesToHex(sha256);
        Log.i(TAG, "Hash SHA256: " + hash);

        return hash;
    }

    private String bytesToHex(byte[] bytes) {
        StringBuilder result = new StringBuilder();
        for (byte b : bytes) {
            result.append(String.format("%02x", b));
        }
        return result.toString();
    }
}
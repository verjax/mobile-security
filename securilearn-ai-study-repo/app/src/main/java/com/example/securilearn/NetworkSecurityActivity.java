package com.example.securilearn;

import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import javax.net.ssl.HttpsURLConnection;

public class NetworkSecurityActivity extends AppCompatActivity {
    private static final String TAG = "NetworkSecurity";
    private TextView responseText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_network_security);

        Log.d(TAG, "NetworkSecurityActivity created");

        responseText = findViewById(R.id.tv_network_response);
        setupButtons();
    }

    private void setupButtons() {
        Button httpBtn = findViewById(R.id.btn_http_request);
        Button httpsBtn = findViewById(R.id.btn_https_request);
        Button unsafeBtn = findViewById(R.id.btn_unsafe_request);
        Button postBtn = findViewById(R.id.btn_post_data);

        httpBtn.setOnClickListener(v -> makeHttpRequest());
        httpsBtn.setOnClickListener(v -> makeHttpsRequest());
        unsafeBtn.setOnClickListener(v -> makeUnsafeRequest());
        postBtn.setOnClickListener(v -> postSensitiveData());
    }

    private void makeHttpRequest() {
        Log.d(TAG, "Making HTTP request (insecure)");
        new NetworkTask().execute("http://httpbin.org/get", "HTTP");
    }

    private void makeHttpsRequest() {
        Log.d(TAG, "Making HTTPS request (secure)");
        new NetworkTask().execute("https://httpbin.org/get", "HTTPS");
    }

    private void makeUnsafeRequest() {
        Log.d(TAG, "Making request with sensitive data in URL (very bad practice)");
        String url = "http://httpbin.org/get?username=john.doe&password=secret123&api_key=sk_live_dangerous";
        new NetworkTask().execute(url, "UNSAFE");
    }

    private void postSensitiveData() {
        Log.d(TAG, "Posting sensitive data");
        // This would normally be a POST request with sensitive data
        String url = "https://httpbin.org/post";
        new PostTask().execute(url);
    }

    private class NetworkTask extends AsyncTask<String, Void, String> {
        private String requestType;

        @Override
        protected String doInBackground(String... params) {
            String urlString = params[0];
            requestType = params[1];

            try {
                URL url = new URL(urlString);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();

                // Add headers that might contain sensitive info
                connection.setRequestProperty("User-Agent", "SecuriLearn/1.0 (Android; API-Key: sk_test_123456)");
                connection.setRequestProperty("Authorization", "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9");
                connection.setRequestProperty("X-API-Secret", "very_secret_key_123");

                Log.d(TAG, "Request URL: " + urlString);
                Log.d(TAG, "Request headers include sensitive data!");

                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(connection.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line).append("\n");
                }
                reader.close();

                return response.toString();

            } catch (IOException e) {
                Log.e(TAG, "Network request failed", e);
                return "Error: " + e.getMessage();
            }
        }

        @Override
        protected void onPostExecute(String result) {
            Log.d(TAG, requestType + " response received");
            responseText.setText(requestType + " Response:\n" + result);
        }
    }

    private class PostTask extends AsyncTask<String, Void, String> {
        @Override
        protected String doInBackground(String... params) {
            String urlString = params[0];

            try {
                URL url = new URL(urlString);
                HttpsURLConnection connection = (HttpsURLConnection) url.openConnection();
                connection.setRequestMethod("POST");
                connection.setRequestProperty("Content-Type", "application/json");
                connection.setDoOutput(true);

                // Sensitive data in POST body
                String postData = "{\"username\":\"john.doe\"," +
                        "\"password\":\"supersecret123\"," +
                        "\"credit_card\":\"4111-1111-1111-1111\"," +
                        "\"ssn\":\"123-45-6789\"}";

                Log.d(TAG, "Sending POST data: " + postData);

                connection.getOutputStream().write(postData.getBytes());

                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(connection.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line).append("\n");
                }
                reader.close();

                return response.toString();

            } catch (IOException e) {
                Log.e(TAG, "POST request failed", e);
                return "Error: " + e.getMessage();
            }
        }

        @Override
        protected void onPostExecute(String result) {
            Log.d(TAG, "POST response received");
            responseText.setText("POST Response:\n" + result);
        }
    }
}
package com.example.securilearn;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;
import androidx.core.app.NotificationCompat;

public class LearningService extends Service {
    private static final String TAG = "LearningService";
    private static final String CHANNEL_ID = "SecuriLearnChannel";
    private static final int NOTIFICATION_ID = 1001;

    @Override
    public void onCreate() {
        super.onCreate();
        Log.d(TAG, "Service created");
        createNotificationChannel();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.d(TAG, "Service started with intent: " + intent);

        if (intent != null) {
            String action = intent.getStringExtra("action");
            String data = intent.getStringExtra("data");
            Log.d(TAG, "Received action: " + action + ", data: " + data);
        }

        // Start as foreground service
        startForeground(NOTIFICATION_ID, createNotification("Service is running"));

        // Simulate some work
        performBackgroundTask();

        // Return START_STICKY so service restarts if killed
        return START_STICKY;
    }

    @Override
    public IBinder onBind(Intent intent) {
        Log.d(TAG, "Service bound");
        return null; // We'll implement bound service later
    }

    @Override
    public void onDestroy() {
        Log.d(TAG, "Service destroyed");
        super.onDestroy();
    }

    private void createNotificationChannel() {
        NotificationChannel serviceChannel = new NotificationChannel(
                CHANNEL_ID,
                "SecuriLearn Service Channel",
                NotificationManager.IMPORTANCE_DEFAULT
        );
        NotificationManager manager = getSystemService(NotificationManager.class);
        manager.createNotificationChannel(serviceChannel);
    }

    private Notification createNotification(String contentText) {
        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("SecuriLearn Service")
                .setContentText(contentText)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .build();
    }

    private void performBackgroundTask() {
        new Thread(() -> {
            for (int i = 0; i < 10; i++) {
                try {
                    Thread.sleep(2000);
                    Log.d(TAG, "Background work iteration: " + i);

                    // Update notification
                    Notification notification = createNotification("Working... " + i + "/10");
                    NotificationManager manager = getSystemService(NotificationManager.class);
                    manager.notify(NOTIFICATION_ID, notification);

                } catch (InterruptedException e) {
                    Log.e(TAG, "Background task interrupted", e);
                    break;
                }
            }
            Log.d(TAG, "Background task completed");
            stopSelf(); // Stop the service
        }).start();
    }
}
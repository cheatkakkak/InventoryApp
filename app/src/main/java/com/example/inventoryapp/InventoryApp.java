package com.example.inventoryapp;

import android.app.Application;
import android.content.SharedPreferences;
import com.example.inventoryapp.receiver.AlarmReceiver;
import com.example.inventoryapp.utils.NotificationHelper;

public class InventoryApp extends Application {

    private static InventoryApp instance;
    private NotificationHelper notificationHelper;

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;

        // Initialize notification helper
        notificationHelper = new NotificationHelper(this);

        // Schedule daily alarm for low stock notifications
        scheduleDailyNotifications();

        // Initialize default settings
        initDefaultSettings();
    }

    public static InventoryApp getInstance() {
        return instance;
    }

    public NotificationHelper getNotificationHelper() {
        return notificationHelper;
    }

    private void scheduleDailyNotifications() {
        SharedPreferences preferences = getSharedPreferences("app_settings", MODE_PRIVATE);
        boolean notificationsEnabled = preferences.getBoolean("notifications", true);

        if (notificationsEnabled) {
            AlarmReceiver.scheduleDailyAlarm(this);
        } else {
            AlarmReceiver.cancelAlarm(this);
        }
    }

    private void initDefaultSettings() {
        SharedPreferences preferences = getSharedPreferences("app_settings", MODE_PRIVATE);

        // Set default values if not already set
        if (!preferences.contains("notifications")) {
            SharedPreferences.Editor editor = preferences.edit();
            editor.putBoolean("notifications", true);
            editor.putBoolean("dark_mode", false);
            editor.putString("language", "en");
            editor.putInt("low_stock_threshold", 10);
            editor.apply();
        }
    }

    @Override
    public void onTerminate() {
        super.onTerminate();
        // Clean up if needed
    }
}
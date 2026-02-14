package com.example.inventoryapp.receiver;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import com.example.inventoryapp.dao.ProductDao;
import com.example.inventoryapp.model.LowStockAlert;
import com.example.inventoryapp.model.Product;
import com.example.inventoryapp.utils.NotificationHelper;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class AlarmReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if ("android.intent.action.BOOT_COMPLETED".equals(intent.getAction())) {
            // Schedule alarms after device reboot
            scheduleDailyAlarm(context);
        } else {
            // Check for low stock and send notification
            checkLowStockAndNotify(context);
        }
    }

    private void checkLowStockAndNotify(Context context) {
        ProductDao productDao = new ProductDao(context);
        productDao.open();

        List<Product> lowStockProducts = productDao.getLowStockProducts();
        List<LowStockAlert> alerts = new ArrayList<>();

        for (Product product : lowStockProducts) {
            alerts.add(new LowStockAlert(product));
        }

        productDao.close();

        // Send notification if there are low stock items
        if (!alerts.isEmpty()) {
            NotificationHelper notificationHelper = new NotificationHelper(context);
            notificationHelper.showLowStockNotification(alerts);
        }
    }

    public static void scheduleDailyAlarm(Context context) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(context, AlarmReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        // Set alarm for 9:00 AM daily
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(System.currentTimeMillis());
        calendar.set(Calendar.HOUR_OF_DAY, 9);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);

        // If it's already past 9:00 AM, schedule for next day
        if (calendar.getTimeInMillis() <= System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_YEAR, 1);
        }

        alarmManager.setRepeating(
                AlarmManager.RTC_WAKEUP,
                calendar.getTimeInMillis(),
                AlarmManager.INTERVAL_DAY,
                pendingIntent
        );
    }

    public static void cancelAlarm(Context context) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(context, AlarmReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        alarmManager.cancel(pendingIntent);
    }
}
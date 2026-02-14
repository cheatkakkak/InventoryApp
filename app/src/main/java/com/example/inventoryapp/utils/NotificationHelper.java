package com.example.inventoryapp.utils;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import com.example.inventoryapp.R;
import com.example.inventoryapp.activity.DashboardActivity;
import com.example.inventoryapp.model.LowStockAlert;
import java.util.List;

public class NotificationHelper {
    private static final String CHANNEL_ID = "inventory_channel";
    private static final String CHANNEL_NAME = "Inventory Notifications";
    private static final String CHANNEL_DESCRIPTION = "Notifications for inventory management";

    private Context context;
    private NotificationManager notificationManager;

    public NotificationHelper(Context context) {
        this.context = context;
        this.notificationManager = (NotificationManager)
                context.getSystemService(Context.NOTIFICATION_SERVICE);
        createNotificationChannel();
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            channel.setDescription(CHANNEL_DESCRIPTION);
            notificationManager.createNotificationChannel(channel);
        }
    }

    public void showLowStockNotification(List<LowStockAlert> lowStockAlerts) {
        if (lowStockAlerts.isEmpty()) {
            return;
        }

        Intent intent = new Intent(context, DashboardActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_warning)
                .setContentTitle("Low Stock Alert")
                .setContentText(lowStockAlerts.size() + " products are low on stock")
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        if (lowStockAlerts.size() == 1) {
            // Single product alert
            LowStockAlert alert = lowStockAlerts.get(0);
            builder.setContentText(alert.getProductName() + " is low on stock");
        } else {
            // Multiple products alert - use expanded notification
            NotificationCompat.InboxStyle inboxStyle = new NotificationCompat.InboxStyle();
            inboxStyle.setBigContentTitle("Low Stock Alert");
            inboxStyle.setSummaryText(lowStockAlerts.size() + " products need attention");

            for (int i = 0; i < Math.min(lowStockAlerts.size(), 5); i++) {
                LowStockAlert alert = lowStockAlerts.get(i);
                inboxStyle.addLine(alert.getProductName() + " - " +
                        alert.getCurrentQuantity() + " left");
            }

            if (lowStockAlerts.size() > 5) {
                inboxStyle.addLine("... and " + (lowStockAlerts.size() - 5) + " more");
            }

            builder.setStyle(inboxStyle);
        }

        notificationManager.notify(1, builder.build());
    }

    public void showStockInNotification(String productName, int quantity) {
        Intent intent = new Intent(context, DashboardActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_stock_in)
                .setContentTitle("Stock In Completed")
                .setContentText(quantity + " units of " + productName + " added to inventory")
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        notificationManager.notify(2, builder.build());
    }

    public void showStockOutNotification(String productName, int quantity) {
        Intent intent = new Intent(context, DashboardActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_stock_out)
                .setContentTitle("Stock Out Completed")
                .setContentText(quantity + " units of " + productName + " removed from inventory")
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        notificationManager.notify(3, builder.build());
    }

    public void showDailyReportNotification(int newProducts, int lowStockItems) {
        Intent intent = new Intent(context, DashboardActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_report)
                .setContentTitle("Daily Inventory Report")
                .setContentText(newProducts + " new products, " + lowStockItems + " low stock items")
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        notificationManager.notify(4, builder.build());
    }

    public void cancelAllNotifications() {
        notificationManager.cancelAll();
    }
}
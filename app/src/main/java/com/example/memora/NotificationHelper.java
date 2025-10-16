package com.example.memora;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

public class NotificationHelper {

    private final Context context;
    private static final String CHANNEL_ID = "MemoraReminderChannel";
    private static final int DAILY_NOTIFICATION_ID = 1;
    private static final int SAVE_NOTIFICATION_ID = 2;

    public NotificationHelper(Context context) {
        this.context = context;
    }

    public void createNotificationChannel() {
        // This check is required because NotificationChannel class is new in API 26
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "Memora Reminders";
            String description = "Channel for daily journal reminders";
            int importance = NotificationManager.IMPORTANCE_DEFAULT;
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, importance);
            channel.setDescription(description);

            NotificationManager notificationManager = context.getSystemService(NotificationManager.class);
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }
    }

    public void showDailyReminderNotification() {
        // FIX: Ensure channel exists before showing notification
        createNotificationChannel();

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle("Memora Daily Reminder")
                .setContentText("Don't forget to write in your journal today!")
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true);

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(context);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                    PackageManager.PERMISSION_GRANTED) {
                notificationManager.notify(DAILY_NOTIFICATION_ID, builder.build());
            }
        } else {
            notificationManager.notify(DAILY_NOTIFICATION_ID, builder.build());
        }
    }

    public void showSaveConfirmationNotification(String entryTitle) {
        // FIX: Ensure channel exists before showing notification
        createNotificationChannel();

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle("Entry Saved!")
                .setContentText("Your entry titled '" + entryTitle + "' was saved successfully.")
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true);

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(context);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                    PackageManager.PERMISSION_GRANTED) {
                notificationManager.notify(SAVE_NOTIFICATION_ID, builder.build());
            }
        } else {
            notificationManager.notify(SAVE_NOTIFICATION_ID, builder.build());
        }
    }
}
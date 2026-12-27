package com.example.little_explorer.parent;

import android.Manifest;
import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.util.Log;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import com.example.little_explorer.R;

import java.util.Calendar;

public class ReminderReceiver extends BroadcastReceiver {

    public static final String CHANNEL_ID =
            "learning_reminders";

    public static final int NOTIFICATION_ID = 602;

    @Override
    public void onReceive(Context context, Intent intent) {

        SharedPreferences preferences =
                context.getSharedPreferences(
                        "learning_reminder_preferences",
                        Context.MODE_PRIVATE
                );

        if (!preferences.getBoolean(
                "reminder_enabled", false)) {
            return;
        }

        showNotification(context);

        // Schedule the next daily reminder.

        int hour = preferences.getInt(
                "reminder_hour", 17
        );

        int minute = preferences.getInt(
                "reminder_minute", 0
        );

        Calendar nextReminder = Calendar.getInstance();

        nextReminder.set(Calendar.HOUR_OF_DAY, hour);
        nextReminder.set(Calendar.MINUTE, minute);
        nextReminder.set(Calendar.SECOND, 0);
        nextReminder.set(Calendar.MILLISECOND, 0);

        nextReminder.add(Calendar.DAY_OF_YEAR, 1);

        AlarmManager alarmManager =
                (AlarmManager) context.getSystemService(
                        Context.ALARM_SERVICE
                );

        if (alarmManager == null) {
            return;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                && !alarmManager.canScheduleExactAlarms()) {
            return;
        }

        Intent reminderIntent = new Intent(
                context, ReminderReceiver.class
        );

        PendingIntent pendingIntent =
                PendingIntent.getBroadcast(
                        context,
                        602,
                        reminderIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT
                                | PendingIntent.FLAG_IMMUTABLE
                );

        try {

            alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    nextReminder.getTimeInMillis(),
                    pendingIntent
            );

        } catch (SecurityException e) {

            Log.e(
                    "ReminderReceiver",
                    "Unable to schedule next reminder",
                    e
            );
        }
    }

    public static void createNotificationChannel(
            Context context) {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            NotificationChannel channel =
                    new NotificationChannel(
                            CHANNEL_ID,
                            "Learning Reminders",
                            NotificationManager.IMPORTANCE_HIGH
                    );

            channel.setDescription(
                    "Daily learning reminders for Little Explorers"
            );

            NotificationManager manager =
                    context.getSystemService(
                            NotificationManager.class
                    );

            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    public static boolean showNotification(Context context) {

        createNotificationChannel(context);

        if (Build.VERSION.SDK_INT >= 33
                && ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
        ) != PackageManager.PERMISSION_GRANTED) {

            return false;
        }

        NotificationManagerCompat manager =
                NotificationManagerCompat.from(context);

        if (!manager.areNotificationsEnabled()) {
            return false;
        }

        if (Build.VERSION.SDK_INT >= 26) {

            NotificationManager systemManager =
                    context.getSystemService(
                            NotificationManager.class
                    );

            if (systemManager != null) {

                NotificationChannel channel =
                        systemManager.getNotificationChannel(
                                CHANNEL_ID
                        );

                if (channel != null
                        && channel.getImportance()
                        == NotificationManager.IMPORTANCE_NONE) {

                    return false;
                }
            }
        }

        Intent openApp = context.getPackageManager()
                .getLaunchIntentForPackage(
                        context.getPackageName()
                );

        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(
                        context, CHANNEL_ID
                )
                        .setSmallIcon(R.drawable.ic_explorer_bell)
                        .setContentTitle("Little Explorers")
                        .setContentText(
                                "It's time for a little learning adventure!"
                        )
                        .setStyle(
                                new NotificationCompat.BigTextStyle()
                                        .bigText(
                                                "It's time for a little learning adventure! "
                                                        + "Open Little Explorers and discover "
                                                        + "something new today."
                                        )
                        )
                        .setPriority(
                                NotificationCompat.PRIORITY_HIGH
                        )
                        .setDefaults(
                                NotificationCompat.DEFAULT_ALL
                        )
                        .setAutoCancel(true);

        if (openApp != null) {

            PendingIntent openPendingIntent =
                    PendingIntent.getActivity(
                            context,
                            603,
                            openApp,
                            PendingIntent.FLAG_UPDATE_CURRENT
                                    | PendingIntent.FLAG_IMMUTABLE
                    );

            builder.setContentIntent(openPendingIntent);
        }

        try {

            manager.notify(
                    NOTIFICATION_ID,
                    builder.build()
            );

            return true;

        } catch (SecurityException e) {

            return false;
        }
    }
}

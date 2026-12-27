package com.example.little_explorer.parent;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.util.Log;

import java.util.Calendar;

public class BootReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {

        if (!Intent.ACTION_BOOT_COMPLETED.equals(
                intent.getAction())) {
            return;
        }

        SharedPreferences preferences =
                context.getSharedPreferences(
                        "learning_reminder_preferences",
                        Context.MODE_PRIVATE
                );

        boolean enabled = preferences.getBoolean(
                "reminder_enabled", false
        );

        if (!enabled) {
            return;
        }

        int hour = preferences.getInt(
                "reminder_hour", 17
        );

        int minute = preferences.getInt(
                "reminder_minute", 0
        );

        Calendar reminderTime = Calendar.getInstance();

        reminderTime.set(Calendar.HOUR_OF_DAY, hour);
        reminderTime.set(Calendar.MINUTE, minute);
        reminderTime.set(Calendar.SECOND, 0);
        reminderTime.set(Calendar.MILLISECOND, 0);

        // If today's reminder time has passed,
        // schedule it for tomorrow.

        if (reminderTime.getTimeInMillis()
                <= System.currentTimeMillis()) {

            reminderTime.add(Calendar.DAY_OF_YEAR, 1);
        }

        AlarmManager alarmManager =
                (AlarmManager) context.getSystemService(
                        Context.ALARM_SERVICE
                );

        if (alarmManager == null) {
            return;
        }

        // Check exact alarm permission.

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                && !alarmManager.canScheduleExactAlarms()) {

            Log.w(
                    "BootReceiver",
                    "Exact alarm permission unavailable."
            );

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
                    reminderTime.getTimeInMillis(),
                    pendingIntent
            );

            Log.d(
                    "BootReceiver",
                    "Learning reminder restored successfully."
            );

        } catch (SecurityException e) {

            Log.e(
                    "BootReceiver",
                    "Unable to restore reminder.",
                    e
            );
        }
    }
}

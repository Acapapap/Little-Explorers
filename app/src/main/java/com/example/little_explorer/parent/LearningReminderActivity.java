package com.example.little_explorer.parent;

import android.Manifest;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import com.example.little_explorer.R;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class LearningReminderActivity
        extends AppCompatActivity {

    private SwitchCompat switchReminder;

    private TextView textReminderTime;
    private TextView textReminderStatus;

    private SharedPreferences preferences;

    private int selectedHour = 17;
    private int selectedMinute = 0;

    private static final int ALARM_REQUEST_CODE = 602;
    private static final int NOTIFICATION_REQUEST_CODE = 604;

    private static final String PREF_NAME =
            "learning_reminder_preferences";

    private static final String KEY_ENABLED =
            "reminder_enabled";

    private static final String KEY_HOUR =
            "reminder_hour";

    private static final String KEY_MINUTE =
            "reminder_minute";

    private boolean pendingTest = false;
    private boolean pendingSave = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(
                R.layout.activity_learning_reminder
        );

        switchReminder =
                findViewById(R.id.switchReminder);

        textReminderTime =
                findViewById(R.id.textReminderTime);

        textReminderStatus =
                findViewById(R.id.textReminderStatus);

        preferences = getSharedPreferences(
                PREF_NAME, MODE_PRIVATE
        );

        ReminderReceiver.createNotificationChannel(this);

        loadReminderSettings();

        findViewById(R.id.buttonBack)
                .setOnClickListener(v -> finish());

        findViewById(R.id.buttonChangeTime)
                .setOnClickListener(v -> showTimePicker());

        findViewById(R.id.buttonSaveReminder)
                .setOnClickListener(v -> saveReminder());

        findViewById(R.id.buttonTestNotification)
                .setOnClickListener(v -> testNotification());

        switchReminder.setOnCheckedChangeListener(
                (buttonView, isChecked) ->
                        textReminderStatus.setText(
                                "Press Save Reminder to apply changes."
                        )
        );
    }

    // LOAD SAVED SETTINGS

    private void loadReminderSettings() {

        selectedHour = preferences.getInt(
                KEY_HOUR, 17
        );

        selectedMinute = preferences.getInt(
                KEY_MINUTE, 0
        );

        boolean enabled = preferences.getBoolean(
                KEY_ENABLED, false
        );

        switchReminder.setChecked(enabled);

        updateTimeDisplay();

        updateReminderStatus();
    }

    // TIME PICKER

    private void showTimePicker() {

        TimePickerDialog dialog =
                new TimePickerDialog(
                        this,
                        (view, hour, minute) -> {

                            selectedHour = hour;
                            selectedMinute = minute;

                            updateTimeDisplay();

                            textReminderStatus.setText(
                                    "Press Save Reminder to apply changes."
                            );
                        },
                        selectedHour,
                        selectedMinute,
                        false
                );

        dialog.show();
    }

    private String formatTime(int hour, int minute) {

        Calendar calendar = Calendar.getInstance();

        calendar.set(Calendar.HOUR_OF_DAY, hour);
        calendar.set(Calendar.MINUTE, minute);

        SimpleDateFormat format =
                new SimpleDateFormat(
                        "h:mm a", Locale.getDefault()
                );

        return format.format(calendar.getTime());
    }

    private void updateTimeDisplay() {

        textReminderTime.setText(
                formatTime(selectedHour, selectedMinute)
        );
    }

    // SAVE REMINDER

    private void saveReminder() {

        if (!switchReminder.isChecked()) {

            cancelReminder();

            preferences.edit()
                    .putBoolean(KEY_ENABLED, false)
                    .putInt(KEY_HOUR, selectedHour)
                    .putInt(KEY_MINUTE, selectedMinute)
                    .apply();

            updateReminderStatus();

            Toast.makeText(
                    this,
                    "Learning reminder disabled.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        if (!hasNotificationPermission()) {

            pendingSave = true;

            requestNotificationPermission();

            return;
        }

        activateReminder();
    }

    private void activateReminder() {

        if (!NotificationManagerCompat.from(this)
                .areNotificationsEnabled()) {

            Toast.makeText(
                    this,
                    "Please enable notifications in Settings.",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        AlarmManager alarmManager =
                (AlarmManager) getSystemService(
                        Context.ALARM_SERVICE
                );

        if (alarmManager == null) {

            Toast.makeText(
                    this,
                    "Alarm service unavailable.",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        // Request exact alarm permission on Android 12+.

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                && !alarmManager.canScheduleExactAlarms()) {

            Intent intent = new Intent(
                    Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM
            );

            intent.setData(
                    Uri.parse("package:" + getPackageName())
            );

            textReminderStatus.setText(
                    "Allow alarms and reminders, then press Save again."
            );

            Toast.makeText(
                    this,
                    "Please allow Alarms & reminders.",
                    Toast.LENGTH_LONG
            ).show();

            try {

                startActivity(intent);

            } catch (Exception e) {

                Toast.makeText(
                        this,
                        "Enable Alarms & reminders in phone Settings.",
                        Toast.LENGTH_LONG
                ).show();
            }

            return;
        }

        if (!scheduleReminder()) {

            Toast.makeText(
                    this,
                    "Unable to schedule reminder.",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        preferences.edit()
                .putBoolean(KEY_ENABLED, true)
                .putInt(KEY_HOUR, selectedHour)
                .putInt(KEY_MINUTE, selectedMinute)
                .apply();

        updateReminderStatus();

        Toast.makeText(
                this,
                "Daily reminder saved!",
                Toast.LENGTH_SHORT
        ).show();
    }

    // EXACT ALARM MANAGER

    private boolean scheduleReminder() {

        AlarmManager alarmManager =
                (AlarmManager) getSystemService(
                        Context.ALARM_SERVICE
                );

        if (alarmManager == null) {
            return false;
        }

        Calendar reminderTime = Calendar.getInstance();

        reminderTime.set(
                Calendar.HOUR_OF_DAY, selectedHour
        );

        reminderTime.set(
                Calendar.MINUTE, selectedMinute
        );

        reminderTime.set(Calendar.SECOND, 0);
        reminderTime.set(Calendar.MILLISECOND, 0);

        // If today's selected time has passed,
        // schedule the reminder for tomorrow.

        if (reminderTime.getTimeInMillis()
                <= System.currentTimeMillis()) {

            reminderTime.add(
                    Calendar.DAY_OF_YEAR, 1
            );
        }

        PendingIntent pendingIntent =
                getReminderPendingIntent();

        try {

            alarmManager.cancel(pendingIntent);

            alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    reminderTime.getTimeInMillis(),
                    pendingIntent
            );

            return true;

        } catch (SecurityException e) {

            return false;
        }
    }

    private PendingIntent getReminderPendingIntent() {

        Intent intent = new Intent(
                this, ReminderReceiver.class
        );

        return PendingIntent.getBroadcast(
                this,
                ALARM_REQUEST_CODE,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT
                        | PendingIntent.FLAG_IMMUTABLE
        );
    }

    private void cancelReminder() {

        AlarmManager alarmManager =
                (AlarmManager) getSystemService(
                        Context.ALARM_SERVICE
                );

        if (alarmManager != null) {

            alarmManager.cancel(
                    getReminderPendingIntent()
            );
        }
    }

    // DISPLAY SAVED STATUS

    private void updateReminderStatus() {

        boolean enabled = preferences.getBoolean(
                KEY_ENABLED, false
        );

        int savedHour = preferences.getInt(
                KEY_HOUR, 17
        );

        int savedMinute = preferences.getInt(
                KEY_MINUTE, 0
        );

        if (enabled) {

            textReminderStatus.setText(
                    "Daily reminder set for "
                            + formatTime(
                            savedHour, savedMinute
                    )
            );

        } else {

            textReminderStatus.setText(
                    "No active reminder"
            );
        }
    }

    // TEST NOTIFICATION

    private void testNotification() {

        if (!hasNotificationPermission()) {

            pendingTest = true;

            requestNotificationPermission();

            return;
        }

        sendTestNotification();
    }

    private void sendTestNotification() {

        boolean sent =
                ReminderReceiver.showNotification(this);

        Toast.makeText(
                this,
                sent
                        ? "Test notification sent!"
                        : "Please enable notifications in Settings.",
                Toast.LENGTH_SHORT
        ).show();
    }

    // NOTIFICATION PERMISSION

    private boolean hasNotificationPermission() {

        return Build.VERSION.SDK_INT < 33
                || ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED;
    }

    private void requestNotificationPermission() {

        if (Build.VERSION.SDK_INT >= 33) {

            requestPermissions(
                    new String[]{
                            Manifest.permission.POST_NOTIFICATIONS
                    },
                    NOTIFICATION_REQUEST_CODE
            );
        }
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            String[] permissions,
            int[] grantResults) {

        super.onRequestPermissionsResult(
                requestCode,
                permissions,
                grantResults
        );

        if (requestCode == NOTIFICATION_REQUEST_CODE) {

            boolean granted =
                    grantResults.length > 0
                            && grantResults[0]
                            == PackageManager.PERMISSION_GRANTED;

            if (granted) {

                if (pendingSave
                        && switchReminder.isChecked()) {

                    activateReminder();
                }

                if (pendingTest) {

                    sendTestNotification();
                }

            } else {

                Toast.makeText(
                        this,
                        "Notification permission is required.",
                        Toast.LENGTH_LONG
                ).show();
            }

            pendingSave = false;
            pendingTest = false;
        }
    }
}

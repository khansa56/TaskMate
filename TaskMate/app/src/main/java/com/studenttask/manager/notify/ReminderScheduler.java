package com.studenttask.manager.notify;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Build;

import androidx.work.Data;
import androidx.work.ExistingWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import com.studenttask.manager.model.Assignment;

import java.util.concurrent.TimeUnit;

/** Schedules one local notification, 24 hours before each deadline. */
public final class ReminderScheduler {
    public static final String CHANNEL_ID = "deadlines";
    private static final String TAG = "reminder";
    private static final long LEAD = TimeUnit.HOURS.toMillis(24);

    private ReminderScheduler() { }

    public static void createChannel(Context c) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID, "Deadline reminders", NotificationManager.IMPORTANCE_DEFAULT);
            c.getSystemService(NotificationManager.class).createNotificationChannel(channel);
        }
    }

    public static void schedule(Context c, Assignment a) {
        long now = System.currentTimeMillis();
        if (a.isCompleted() || a.getDueAt() <= now) {
            cancel(c, a.getId());
            return;
        }
        Data data = new Data.Builder()
                .putString(ReminderWorker.KEY_ID, a.getId())
                .putString(ReminderWorker.KEY_TITLE, a.getTitle())
                .putLong(ReminderWorker.KEY_DUE, a.getDueAt())
                .build();
        OneTimeWorkRequest request = new OneTimeWorkRequest.Builder(ReminderWorker.class)
                .setInitialDelay(Math.max(0, a.getDueAt() - LEAD - now), TimeUnit.MILLISECONDS)
                .setInputData(data)
                .addTag(TAG)
                .build();
        WorkManager.getInstance(c)
                .enqueueUniqueWork(a.getId(), ExistingWorkPolicy.REPLACE, request);
    }

    public static void cancel(Context c, String id) {
        WorkManager.getInstance(c).cancelUniqueWork(id);
    }

    /** Used on logout so one student never sees another's reminders. */
    public static void cancelAll(Context c) {
        WorkManager.getInstance(c).cancelAllWorkByTag(TAG);
    }
}

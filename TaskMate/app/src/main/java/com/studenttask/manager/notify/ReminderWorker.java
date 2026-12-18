package com.studenttask.manager.notify;

import android.Manifest;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.studenttask.manager.R;
import com.studenttask.manager.ui.LoginActivity;
import com.studenttask.manager.util.DateUtils;

public class ReminderWorker extends Worker {
    static final String KEY_ID = "id";
    static final String KEY_TITLE = "title";
    static final String KEY_DUE = "due";

    public ReminderWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        Context c = getApplicationContext();
        String id = getInputData().getString(KEY_ID);
        long due = getInputData().getLong(KEY_DUE, 0);
        if (id == null) return Result.failure();

        // Remember what was already shown, so re-scheduling never repeats a reminder.
        SharedPreferences shown = c.getSharedPreferences("reminders", Context.MODE_PRIVATE);
        if (shown.getLong(id, 0) == due) return Result.success();

        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(
                c, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            return Result.success();
        }

        PendingIntent open = PendingIntent.getActivity(c, 0,
                new Intent(c, LoginActivity.class)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK),
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);

        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(c, ReminderScheduler.CHANNEL_ID)
                        .setSmallIcon(R.drawable.ic_notify)
                        .setContentTitle("Due soon: " + getInputData().getString(KEY_TITLE))
                        .setContentText(DateUtils.format(due))
                        .setContentIntent(open)
                        .setAutoCancel(true);

        NotificationManagerCompat.from(c).notify(id.hashCode(), builder.build());
        shown.edit().putLong(id, due).apply();
        return Result.success();
    }
}

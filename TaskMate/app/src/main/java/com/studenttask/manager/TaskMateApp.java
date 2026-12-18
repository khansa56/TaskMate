package com.studenttask.manager;

import android.app.Application;

import com.google.android.material.color.DynamicColors;
import com.studenttask.manager.notify.ReminderScheduler;
import com.studenttask.manager.util.ThemePrefs;

public class TaskMateApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        ThemePrefs.apply(this);                          // saved dark / light choice
        DynamicColors.applyToActivitiesIfAvailable(this); // Material You (Android 12+)
        ReminderScheduler.createChannel(this);
    }
}

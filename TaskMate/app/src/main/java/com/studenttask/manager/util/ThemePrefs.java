package com.studenttask.manager.util;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

public final class ThemePrefs {
    private static final String FILE = "settings";
    private static final String KEY = "night_mode";

    private ThemePrefs() { }

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    public static void apply(Context c) {
        AppCompatDelegate.setDefaultNightMode(
                prefs(c).getInt(KEY, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM));
    }

    public static void setDark(Context c, boolean dark) {
        int mode = dark ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO;
        prefs(c).edit().putInt(KEY, mode).apply();
        AppCompatDelegate.setDefaultNightMode(mode);
    }
}

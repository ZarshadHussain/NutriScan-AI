package com.example.nutriscan;

import android.content.Context;
import android.content.SharedPreferences;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

public class ThemeHelper {
    public static final int LIGHT = 0, DARK = 1, BLACK = 2;
    private static final String PREFS = "settings", KEY = "theme";

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static int get(Context c) {
        return prefs(c).getInt(KEY, LIGHT);
    }

    public static void set(Context c, int theme) {
        prefs(c).edit().putInt(KEY, theme).apply();
    }

    // Call in every Activity's onCreate, after super.onCreate and before setContentView
    public static void apply(AppCompatActivity a) {
        int t = get(a);
        int mode = t == LIGHT ? AppCompatDelegate.MODE_NIGHT_NO : AppCompatDelegate.MODE_NIGHT_YES;
        if (AppCompatDelegate.getDefaultNightMode() != mode) {
            AppCompatDelegate.setDefaultNightMode(mode);
        }
        int style = t == LIGHT ? R.style.NutriOverlayLight
                : t == DARK ? R.style.NutriOverlayDark : R.style.NutriOverlayBlack;
        a.getTheme().applyStyle(style, true);
    }
}
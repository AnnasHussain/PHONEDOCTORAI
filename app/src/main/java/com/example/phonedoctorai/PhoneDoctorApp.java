package com.example.phonedoctorai;

import android.app.Application;
import android.content.SharedPreferences;
import androidx.appcompat.app.AppCompatDelegate;

public class PhoneDoctorApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        SharedPreferences prefs = getSharedPreferences("settings", MODE_PRIVATE);
        
        // Sync with SettingsFragment's preference key "app_theme"
        // Default to "light" as per user request
        String theme = prefs.getString("app_theme", "light");
        
        int mode;
        if ("dark".equals(theme)) {
            mode = AppCompatDelegate.MODE_NIGHT_YES;
        } else if ("system".equals(theme)) {
            mode = AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;
        } else {
            mode = AppCompatDelegate.MODE_NIGHT_NO;
        }
        
        AppCompatDelegate.setDefaultNightMode(mode);
    }
}

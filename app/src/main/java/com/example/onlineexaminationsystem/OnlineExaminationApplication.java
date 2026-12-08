package com.example.onlineexaminationsystem;

import android.app.Application;

import androidx.appcompat.app.AppCompatDelegate;

public class OnlineExaminationApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        boolean darkMode = getSharedPreferences("app_preferences", MODE_PRIVATE)
                .getBoolean("dark_mode", true);
        AppCompatDelegate.setDefaultNightMode(darkMode
                ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
    }
}

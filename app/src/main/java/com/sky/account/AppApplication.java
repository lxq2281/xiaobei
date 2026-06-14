package com.sky.account;

import android.app.Application;

import com.sky.account.data.db.AppDatabase;

public class AppApplication extends Application {

    private AppDatabase database;

    @Override
    public void onCreate() {
        super.onCreate();
        database = AppDatabase.getInstance(this);
    }

    public AppDatabase getDatabase() {
        return database;
    }
}

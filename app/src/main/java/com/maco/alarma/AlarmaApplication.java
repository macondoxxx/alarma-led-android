package com.maco.alarma;
public class AlarmaApplication extends android.app.Application {
    @Override public void onCreate() {
        super.onCreate();
        AppHolder.ctx = getApplicationContext();
    }
}

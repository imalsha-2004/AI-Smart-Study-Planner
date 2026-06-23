package com.aistudyplanner.app;

import android.app.Application;
import android.content.Context;

import com.aistudyplanner.app.utils.LocaleHelper;
import com.aistudyplanner.app.utils.NotificationHelper;
import com.google.firebase.FirebaseApp;

public class StudyPlannerApp extends Application {

    private static Context context;
    private static boolean firebaseInitialized = false;

    @Override
    public void onCreate() {
        super.onCreate();
        context = this;

        try {
            FirebaseApp.initializeApp(this);
            firebaseInitialized = true;
        } catch (Exception e) {
            firebaseInitialized = false;
        }

        NotificationHelper.createChannels(this);
    }

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LocaleHelper.onAttach(base));
    }

    public static Context getContext() {
        return context;
    }

    public static boolean isFirebaseAvailable() {
        return firebaseInitialized;
    }
}

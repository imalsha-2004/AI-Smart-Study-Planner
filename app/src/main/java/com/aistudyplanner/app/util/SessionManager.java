package com.aistudyplanner.app.util;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {

    private static final String PREFS_NAME = "study_planner_session";
    private static final String KEY_LOGGED_IN = "is_logged_in";
    private static final String KEY_REMEMBER_ME = "remember_me";
    private static final String KEY_FIREBASE_UID = "firebase_uid";
    private static final String KEY_USER_ID = "local_user_id";
    private static final String KEY_USER_NAME = "user_name";
    private static final String KEY_USER_EMAIL = "user_email";
    private static final String KEY_ONBOARDING_DONE = "onboarding_done";
    private static final String KEY_LAST_LOGIN = "last_login";
    private static final String KEY_SESSION_TOKEN = "session_token";
    private static final String KEY_AUTH_METHOD = "auth_method";

    private static final long SESSION_EXPIRY_MS = 30L * 24 * 60 * 60 * 1000;
    private static final long REMEMBER_ME_EXPIRY_MS = 365L * 24 * 60 * 60 * 1000;

    private final SharedPreferences prefs;
    private final SharedPreferences.Editor editor;

    public SessionManager(Context context) {
        this.prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        this.editor = prefs.edit();
    }

    public void createLoginSession(long localUserId, String firebaseUid, String name, String email, boolean rememberMe) {
        editor.putBoolean(KEY_LOGGED_IN, true);
        editor.putBoolean(KEY_REMEMBER_ME, rememberMe);
        editor.putLong(KEY_USER_ID, localUserId);
        editor.putString(KEY_FIREBASE_UID, firebaseUid);
        editor.putString(KEY_USER_NAME, name);
        editor.putString(KEY_USER_EMAIL, email);
        editor.putLong(KEY_LAST_LOGIN, System.currentTimeMillis());
        editor.putString(KEY_SESSION_TOKEN, generateSessionToken());
        editor.putString(KEY_AUTH_METHOD, "firebase");
        editor.apply();
    }

    public void setRememberMe(boolean remember) {
        editor.putBoolean(KEY_REMEMBER_ME, remember).apply();
    }

    public boolean isRememberMe() {
        return prefs.getBoolean(KEY_REMEMBER_ME, false);
    }

    public boolean isLoggedIn() {
        if (!prefs.getBoolean(KEY_LOGGED_IN, false)) return false;

        long lastLogin = prefs.getLong(KEY_LAST_LOGIN, 0);
        long expiry = isRememberMe() ? REMEMBER_ME_EXPIRY_MS : SESSION_EXPIRY_MS;

        if (System.currentTimeMillis() - lastLogin > expiry) {
            logout();
            return false;
        }
        return true;
    }

    public boolean isSessionValid() {
        return isLoggedIn() && getFirebaseUid() != null && !getFirebaseUid().isEmpty();
    }

    public void logout() {
        boolean wasRememberMe = prefs.getBoolean(KEY_REMEMBER_ME, false);
        editor.clear();
        if (wasRememberMe) {
            editor.putBoolean(KEY_REMEMBER_ME, false);
        }
        editor.apply();
    }

    public void updateProfile(String name, String email) {
        editor.putString(KEY_USER_NAME, name);
        editor.putString(KEY_USER_EMAIL, email);
        editor.apply();
    }

    public void setOnboardingDone() {
        editor.putBoolean(KEY_ONBOARDING_DONE, true).apply();
    }

    public boolean isOnboardingDone() {
        return prefs.getBoolean(KEY_ONBOARDING_DONE, false);
    }

    public String getFirebaseUid() {
        return prefs.getString(KEY_FIREBASE_UID, null);
    }

    public long getLocalUserId() {
        return prefs.getLong(KEY_USER_ID, -1);
    }

    public String getUserName() {
        return prefs.getString(KEY_USER_NAME, "");
    }

    public String getUserEmail() {
        return prefs.getString(KEY_USER_EMAIL, "");
    }

    public long getLastLogin() {
        return prefs.getLong(KEY_LAST_LOGIN, 0);
    }

    public String getAuthMethod() {
        return prefs.getString(KEY_AUTH_METHOD, "local");
    }

    private String generateSessionToken() {
        return "session_" + System.currentTimeMillis() + "_" + Math.random();
    }
}

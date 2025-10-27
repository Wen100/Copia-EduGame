package com.example.edugameues.preferences;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {
    private static final String PREF_NAME = "edugame_session";
    private static final String KEY_USER_EMAIL = "user_email";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_REMEMBER_ME = "remember_me";

    private final SharedPreferences prefs;
    private final SharedPreferences.Editor editor;
    private static String tempUserEmail; // sesión temporal

    public SessionManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = prefs.edit();
    }

    // Guardar sesión permanente si "recordar" está activo
    public void saveUserSession(String email, boolean rememberMe) {
        if (rememberMe) {
            editor.putString(KEY_USER_EMAIL, email);
            editor.putBoolean(KEY_IS_LOGGED_IN, true);
            editor.putBoolean(KEY_REMEMBER_ME, true);
            editor.apply();
        } else {
            tempUserEmail = email; // solo dura mientras la app está viva
            editor.putBoolean(KEY_REMEMBER_ME, false);
            editor.apply();
        }
    }

    public String getUserEmail() {
        boolean rememberMe = prefs.getBoolean(KEY_REMEMBER_ME, false);
        if (rememberMe) {
            return prefs.getString(KEY_USER_EMAIL, null);
        } else {
            return tempUserEmail;
        }
    }

    public boolean isLoggedIn() {
        boolean rememberMe = prefs.getBoolean(KEY_REMEMBER_ME, false);
        if (rememberMe) {
            return prefs.getBoolean(KEY_IS_LOGGED_IN, false);
        } else {
            return tempUserEmail != null;
        }
    }

    public void logout() {
        tempUserEmail = null;
        editor.clear().apply();
    }
}

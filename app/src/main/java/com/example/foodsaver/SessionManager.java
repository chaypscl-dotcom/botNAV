package com.example.foodsaver;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {

    private static final String PREF_NAME = "foodsaver_session";
    private static final String KEY_USER_ID = "user_id";

    private static SessionManager instance;
    private SharedPreferences pref;

    private SessionManager(Context context) {
        pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public static synchronized SessionManager getInstance(Context context) {
        if (instance == null) {
            instance = new SessionManager(context.getApplicationContext());
        }
        return instance;
    }

    public void saveUserId(int userId) {
        pref.edit().putInt(KEY_USER_ID, userId).apply();
    }

    public int getUserId() {
        return pref.getInt(KEY_USER_ID, -1);
    }

    public void logout() {
        pref.edit().clear().apply();
    }
}

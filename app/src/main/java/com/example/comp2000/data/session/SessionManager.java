package com.example.comp2000.data.session;

import android.content.SharedPreferences;
import android.content.Context;

public class SessionManager {
    private static final String PREF_NAME = "user_session"; //user session filename
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_USER_ID = "user_id";

    private static SharedPreferences getPrefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    //save user login
    public static void login(Context context, String username){
        getPrefs(context).edit()
                .putBoolean(KEY_IS_LOGGED_IN, true)
                .putString(KEY_USER_ID, username)
                .apply();
    }

    public static boolean isLoggedIn(Context context) {
        return getPrefs(context).getBoolean(KEY_IS_LOGGED_IN, false);
    }

    public static String getUsername(Context context){
        return getPrefs(context).getString(KEY_USER_ID, null);
    }

    public static void logout(Context context){
        getPrefs(context).edit().clear().apply();
    }


}

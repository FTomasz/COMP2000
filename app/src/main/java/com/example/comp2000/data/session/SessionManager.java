package com.example.comp2000.data.session;

import android.content.SharedPreferences;
import android.content.Context;
import com.example.comp2000.model.Employee;
import com.google.gson.Gson;

public class SessionManager {
    private static final String PREF_NAME = "user_session"; //user session filename
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_USER_DATA = "user_data";
    private static final Gson gson = new Gson();

    private static SharedPreferences getPrefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    //save user data
    public static void login(Context context, Employee employee){
        employee.setPassword(null); //ensure their password isn't stored in temp data storage

        String employeeJson = gson.toJson(employee);

        getPrefs(context).edit()
                .putBoolean(KEY_IS_LOGGED_IN, true)
                .putString(KEY_USER_DATA, employeeJson)
                .apply();
    }

    public static boolean isLoggedIn(Context context) {
        return getPrefs(context).getBoolean(KEY_IS_LOGGED_IN, false);
    }

    public static Employee getCurrentUser(Context context){
        String employeeJson = getPrefs(context).getString(KEY_USER_DATA, null);
        if (employeeJson == null){
            return null;
        }
        return gson.fromJson(employeeJson, Employee.class);
    }

    public static void logout(Context context){
        getPrefs(context).edit().clear().apply();
    }


}

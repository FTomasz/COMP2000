package com.example.comp2000.data.api;

import android.content.Context;
import android.util.Log;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.comp2000.model.Employee;
import com.google.gson.Gson; //allows to convert the entire json response to java objects
import com.google.gson.reflect.TypeToken;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.lang.reflect.Type;
import java.util.List;
public class EmployeeService {
    static String STUDENT_ID = ApiConfig.STUDENT_ID;
    static String BASE_URL = ApiConfig.BASE_URL;
    private static RequestQueue requestQueue;
    private static final Gson gson = new Gson();

    //initialise RequestQueue
    private static void initQueue(Context context) {
        if (requestQueue == null){
            requestQueue = Volley.newRequestQueue(context.getApplicationContext());
        }
    }

    public interface EmployeesCallback {
        void onResult(List<Employee> employees);
    }
    public static void getAllEmployees(Context context, EmployeesCallback callback){
        initQueue(context);
        String url = BASE_URL + "read_all_users" + STUDENT_ID;

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {

                    try {
                        JSONArray employeesArray = response.getJSONArray("users");

                        Type listType = new TypeToken<List<Employee>>() {}.getType();
                        List<Employee> employees = gson.fromJson(employeesArray.toString(), listType);

                        callback.onResult(employees);

                    } catch (JSONException e) {
                        Log.e("EmployeeError", "JSON Parsing Error: " + e.getMessage());
                        callback.onResult(null);
                    }
                },
                error -> {
                    //onError - log error
                    Log.e("EmployeeError", "Error retrieving Employees: " + error.getMessage());
                    callback.onResult(null);
                }
        );
        requestQueue.add(request);
    }

    public interface LoginCallback {
        void onResult(Employee employee); //null if failed login
    }
    public static void getEmployeeByUsername(Context context, String username, LoginCallback callback){
        initQueue(context);
        String url = BASE_URL + "read_user" + STUDENT_ID + "/" + username;

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        JSONObject userObject = response.getJSONObject("user");
                        Employee employee = gson.fromJson(userObject.toString(), Employee.class);
                        callback.onResult(employee);
                        // onSuccess - log employee
                    } catch (JSONException e) {
                        Log.e("EmployeeError", "JSON Parsing Error: " + e.getMessage());
                        callback.onResult(null);
                    }
                },
                error -> {
                        Log.e("EmployeeError", "Error retrieving employee by username: " + error.getMessage());
                        callback.onResult(null);
                    }
        );
        requestQueue.add(request);
    }

    public interface ActionCallback {
        void onResult(boolean success, String message);
    }

    public static void createEmployee(Context context, Employee employee, ActionCallback callback) {
        initQueue(context);
        String url = BASE_URL + "create_user" + STUDENT_ID;

        try {
            JSONObject body = new JSONObject(gson.toJson(employee));
            JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, body, response -> callback.onResult(true, "User created"),
                    error -> {Log.e("EmployeeError", "Error creating employee: " + error.getMessage()); callback.onResult(false, "Failed to create user");}
                    );
            requestQueue.add(request);
        } catch (JSONException e) {
            callback.onResult(false, "JSON Error: " + e.getMessage());
        }
    }

    public static void updateEmployee(Context context, String username, Employee employee, ActionCallback callback){
        initQueue(context);
        String url = BASE_URL + "update_user" + STUDENT_ID + "/" + username;
        try{
            JSONObject body = new JSONObject(gson.toJson(employee));
            JsonObjectRequest request = new JsonObjectRequest(Request.Method.PUT, url, body, response -> callback.onResult(true, "User updated"),
                    error -> {Log.e("EmployeeError", "Error updating employee: " + error.getMessage());
                                        callback.onResult(false, "Failed to update user");}
            );
            requestQueue.add(request);
        } catch (JSONException e) {
            callback.onResult(false, "JSON error: " + e.getMessage());
        }
    }


    public static void deleteEmployee(Context context, String username, ActionCallback callback){
        initQueue(context);
        String url = BASE_URL + "delete_user" + STUDENT_ID + "/" + username;
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.DELETE, url, null, response -> callback.onResult(true, "User deleted"),
                error -> {Log.e("EmployeeError", "Error deleting employee: " + error.getMessage()); callback.onResult(false, "Failed to delete user");}
        );
        requestQueue.add(request);
    }
}

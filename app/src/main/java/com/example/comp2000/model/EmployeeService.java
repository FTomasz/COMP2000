package com.example.comp2000.model;

import android.content.Context;
import android.util.Log;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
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
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {

                        try {
                            JSONArray employeesArray = response.getJSONArray("users");

                            Type listType = new TypeToken<List<Employee>>() {}.getType();
                            List<Employee> employees = gson.fromJson(employeesArray.toString(), listType);

                            callback.onResult(employees);

                            //onSuccess - log employee details
//                            for (Employee employee :employees){
//                                Log.d("EmployeeInfo", "ID: " + employee.getId() +
//                                        "\nUsername: " + employee.getUsername() +
//                                        "\nFirstname: " + employee.getFirstname() +
//                                        "\nLastname: " + employee.getLastname() +
//                                        "\nEmail: " + employee.getEmail() +
//                                        "\nContact: " + employee.getContact() +
//                                        "\nUsertype: " + employee.getUsertype());
//                            }

                        } catch (JSONException e) {
                            Log.e("EmployeeError", "JSON Parsing Error: " + e.getMessage());
                            callback.onResult(null);
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        //onError - log error
                        Log.e("EmployeeError", "Error retrieving Employees: " + error.getMessage());
                        callback.onResult(null);
                    }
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
            new Response.Listener<JSONObject>() {
                @Override
                public void onResponse(JSONObject response) {
                    try {
                        JSONObject userObject = response.getJSONObject("user");
                        Employee employee = gson.fromJson(userObject.toString(), Employee.class);
                        callback.onResult(employee);
                        // onSuccess - log employee
                    } catch (JSONException e) {
                        Log.e("EmployeeError", "JSON Parsing Error: " + e.getMessage());
                        callback.onResult(null);
                    }
                }
            },
            new Response.ErrorListener(){
            @Override
                public void onErrorResponse(VolleyError error) {
                    Log.e("EmployeeError", "Error retrieving employee by username: " + error.getMessage());
                    callback.onResult(null);
                }
            }
        );
        requestQueue.add(request);
    }

}

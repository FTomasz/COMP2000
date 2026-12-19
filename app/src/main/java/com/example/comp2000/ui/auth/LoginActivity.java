package com.example.comp2000.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.comp2000.R;
import com.example.comp2000.data.session.SessionManager;
import com.example.comp2000.model.Employee;
import com.example.comp2000.model.EmployeeService;
import com.example.comp2000.ui.home.HomeActivity;

public class LoginActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if(SessionManager.isLoggedIn(this)){
            Intent intent = new Intent(this, HomeActivity.class);
            startActivity(intent);
            finish();
            return;
        }

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);


        EditText usernameInput = findViewById(R.id.usernameTB);
        EditText passwordInput = findViewById(R.id.passwordTB);
        Button loginButton = findViewById(R.id.loginButton);


        loginButton.setOnClickListener(v -> {
            String username = usernameInput.getText().toString().trim();
            String password = passwordInput.getText().toString();

            //check if username and password have been submitted

            if (username.isEmpty() || password.isEmpty()){
                Toast.makeText(this, "Username and password are required.", Toast.LENGTH_SHORT).show();
                return;
            }

            loginButton.setEnabled(false);

            //check username and password against the API

            EmployeeService.getEmployeeByUsername(this, username, employee -> {
                loginButton.setEnabled(true);

                if(employee != null && password.equals(employee.getPassword())) {
                    //save session and send user to home activity
                    SessionManager.login(LoginActivity.this, employee);

                    Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(this, "Invalid login credentials.", Toast.LENGTH_SHORT).show();
                }
            });
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}
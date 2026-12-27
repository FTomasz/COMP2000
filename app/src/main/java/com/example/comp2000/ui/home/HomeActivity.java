package com.example.comp2000.ui.home;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.comp2000.R;
import com.example.comp2000.data.session.SessionManager;
import com.example.comp2000.model.Employee;
import com.example.comp2000.ui.auth.LoginActivity;
import com.example.comp2000.ui.bookings.BookingsActivity;
import com.example.comp2000.ui.requests.RequestsActivity;
import com.example.comp2000.ui.rooms.RoomsActivity;

public class HomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home);

        Button viewBookingsBTN = findViewById(R.id.viewBookingsBTN);
        Button viewRequestsBTN = findViewById(R.id.viewRequestsBTN);
        Button viewRoomsBTN = findViewById(R.id.viewRoomsBTN);
        Button logoutBTN = findViewById(R.id.logout);
        TextView welcomeBanner = findViewById(R.id.welcomeBanner);

        Employee currentUser = SessionManager.getCurrentUser(this);

        if(currentUser == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        boolean isManager = "manager".equalsIgnoreCase(currentUser.getUsertype());
        welcomeBanner.setText("Welcome " + currentUser.getFirstname() + " " + currentUser.getLastname());

        if (!isManager){
            viewRequestsBTN.setVisibility(View.GONE);
        }



        viewBookingsBTN.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, BookingsActivity.class);
            startActivity(intent);
        });

        viewRequestsBTN.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, RequestsActivity.class);
            startActivity(intent);
        });

        viewRoomsBTN.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, RoomsActivity.class);
            startActivity(intent);
        });

        logoutBTN.setOnClickListener(v -> {
            SessionManager.logout(HomeActivity.this);
            Intent intent = new Intent(HomeActivity.this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}
package com.example.comp2000;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class managerHome extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_manager_home);

        Button viewBookingsBTN = findViewById(R.id.viewBookingsBTN);
        Button viewRequestsBTN = findViewById(R.id.viewRequestsBTN);
        Button viewRoomsBTN = findViewById(R.id.viewRoomsBTN);

        viewBookingsBTN.setOnClickListener(v -> {
            Intent intent = new Intent(managerHome.this, viewBookings.class);
            startActivity(intent);
            finish();
        });

        viewRequestsBTN.setOnClickListener(v -> {
            Intent intent = new Intent(managerHome.this, viewBookings.class);
            startActivity(intent);
            finish();
        });

        viewRoomsBTN.setOnClickListener(v -> {
            Intent intent = new Intent(managerHome.this, viewBookings.class);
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
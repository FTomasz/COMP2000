package com.example.comp2000.ui.bookings;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.comp2000.R;

public class CreateBookingActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_create_booking);

        Button submitBookingBTN = findViewById(R.id.submitBookingBTN);

        submitBookingBTN.setOnClickListener(v -> {
            Intent intent = new Intent(CreateBookingActivity.this, ConfirmBookingActivity.class);
            startActivity(intent);
            finish();
        });


        Spinner selectRoomSpinner = findViewById(R.id.selectRoomSpinner);
        Spinner selectEmployeeSpinner = findViewById(R.id.selectEmployeeSpinner);

//        all info will be pulled from a live database
        String[] rooms = {"Room 1", "Room 2", "Room 3", "Room 4"};
        String[] employees = {"Employee 1", "Employee 2", "Employee 3", "Employee 4"};

        ArrayAdapter<String> roomAdapter = new ArrayAdapter<>(this, R.layout.spinner_item, rooms);
        roomAdapter.setDropDownViewResource(R.layout.spinner_item);
        selectRoomSpinner.setAdapter(roomAdapter);


        ArrayAdapter<String> employeeAdapter = new ArrayAdapter<>(this, R.layout.spinner_item, employees);
        employeeAdapter.setDropDownViewResource(R.layout.spinner_item);
        selectEmployeeSpinner.setAdapter(employeeAdapter);



        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}
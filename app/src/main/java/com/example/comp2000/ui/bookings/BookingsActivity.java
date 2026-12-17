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

public class BookingsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_view_bookings);

        Button createBookingBTN = findViewById(R.id.createBookingBTN);
        Button cancelBookingBTN = findViewById(R.id.cancelBookingBTN);

        createBookingBTN.setOnClickListener(v -> {
            Intent intent = new Intent(BookingsActivity.this, CreateBookingActivity.class);
            startActivity(intent);
            finish();
        });

        cancelBookingBTN.setOnClickListener(v -> {
            Intent intent = new Intent(BookingsActivity.this, ConfirmCancellationActivity.class);
            startActivity(intent);
            finish();
        });


        Spinner employeeSpinner = findViewById(R.id.employeeSpinner);
        Spinner bookingSpinner = findViewById(R.id.bookingsSpinner);

//        all information in these arrays will be pulled from a live database where the employee has their bookings stored
        String[] rooms = {"Employee 1", "Employee 2", "Employee 3", "Employee 4"};
        String[] bookings = {"Booking 1", "Booking 2", "Booking 3", "Booking 4"};

        ArrayAdapter<String> employeeAdapter = new ArrayAdapter<>(this, R.layout.spinner_item, rooms);
        employeeAdapter.setDropDownViewResource(R.layout.spinner_item);
        employeeSpinner.setAdapter(employeeAdapter);

        ArrayAdapter<String> bookingsAdapter = new ArrayAdapter<>(this, R.layout.spinner_item, bookings);
        bookingsAdapter.setDropDownViewResource(R.layout.spinner_item);
        bookingSpinner.setAdapter(bookingsAdapter);


        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}
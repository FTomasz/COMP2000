package com.example.comp2000.ui.bookings;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.comp2000.R;
import com.example.comp2000.ui.home.HomeActivity;

public class ConfirmBookingActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_confirm_booking);


        Button confirmBookingBTN = findViewById(R.id.confirmBookingBTN);
        Button amendBookingBTN = findViewById(R.id.amendBookingBTN);


        //TODO-update bookingDetailsConfirmation with actual data from CreateBookingActivity

        TextView bookingDetails = findViewById(R.id.bookingDetailsConfirmation);

        Intent incomingIntent = getIntent();
        int roomId = incomingIntent.getIntExtra("ROOM_ID", -1);
        String roomName = incomingIntent.getStringExtra("ROOM_NAME");
        String roomType = incomingIntent.getStringExtra("ROOM_TYPE");
        int roomCapacity = incomingIntent.getIntExtra("ROOM_CAPACITY", 0);
        String date = incomingIntent.getStringExtra("DATE");
        String startTime = incomingIntent.getStringExtra("START_TIME");
        String endTime = incomingIntent.getStringExtra("END_TIME");
        String bookedForId = incomingIntent.getStringExtra("BOOKED_FOR_ID");
        String bookedForName = incomingIntent.getStringExtra("BOOKED_FOR_NAME");

        String bookingSummary = "Booking summary:\n\n" +
                roomType + " room: " + roomName + "(" + roomCapacity + ")\n" +
                "Date: " + date + "\n(" + startTime + "-" + endTime + ")\n" +
                "Booking for: " + bookedForName;

        bookingDetails.setText(bookingSummary);


        confirmBookingBTN.setOnClickListener(v -> {
            //TODO - add booking to database

            Intent intent = new Intent(ConfirmBookingActivity.this, HomeActivity.class);
            startActivity(intent);
            finish();
        });

        amendBookingBTN.setOnClickListener(v -> {
            //return user to the booking so they can amend it
            Intent intent = new Intent(ConfirmBookingActivity.this, CreateBookingActivity.class);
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
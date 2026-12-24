package com.example.comp2000.ui.bookings;

import android.content.Intent;
import android.os.Bundle;

import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.comp2000.R;
import com.example.comp2000.data.local.DatabaseManager;
import com.example.comp2000.model.Booking;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class BookingsActivity extends AppCompatActivity {


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_view_bookings);


        List<Booking> bookings;
        try (DatabaseManager db = new DatabaseManager(this)){
            bookings = db.getAllBookings();
        }





        List<String> bookingTitles = new ArrayList<>();
        Spinner bookingSpinner = findViewById(R.id.bookingsSpinner);
        Button createBookingBTN = findViewById(R.id.createBookingBTN);
        Button amendBookingBTN = findViewById(R.id.amendBooking);
        Button cancelBookingBTN = findViewById(R.id.cancelBookingBTN);
        TextView bookingPreview = findViewById(R.id.bookingPreview);
        SimpleDateFormat dateTimeFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.UK);

        for(Booking boo : bookings){
            String startTime = dateTimeFormat.format(new Date(boo.getStart_time()));
            bookingTitles.add(boo.getOwner() + "(" + startTime + ")");
        }

        ArrayAdapter<String> bookingsAdapter = new ArrayAdapter<>(this, R.layout.spinner_item, bookingTitles);
        bookingsAdapter.setDropDownViewResource(R.layout.spinner_item);
        bookingSpinner.setAdapter(bookingsAdapter);

        //Booking info:\nMeeting room: Meeting room 1\nDate: 23/03/27\nTime: 16:00
        bookingSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                Booking boo = bookings.get(position);
                String bookingPreviewText = "Booking info:" +
                        "\n\nOwner: " + boo.getOwner() +
                        "\nStart Time: " + dateTimeFormat.format(new Date(boo.getStart_time())) +
                        "\nEnd Time: " + dateTimeFormat.format(new Date(boo.getEnd_time())) +
                        "\nAttendees: " + boo.getAttendees() +
                        "\nStatus: " + boo.getStatus();

                bookingPreview.setText(bookingPreviewText);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                String bookingPreviewText = "Please select a booking to view details.";
                bookingPreview.setText(bookingPreviewText);
            }
        });

        createBookingBTN.setOnClickListener(v -> {
            Intent intent = new Intent(BookingsActivity.this, CreateBookingActivity.class);
            startActivity(intent);
        });

        amendBookingBTN.setOnClickListener(v -> {
            int selectedBookingInt = bookingSpinner.getSelectedItemPosition();
            Booking selectedBooking = bookings.get(selectedBookingInt);

            Intent intent = new Intent(BookingsActivity.this, CreateBookingActivity.class);
            intent.putExtra("AMEND_BOOKING", selectedBooking);
            startActivity(intent);
        });

        cancelBookingBTN.setOnClickListener(v -> {
            int selectedBookingInt = bookingSpinner.getSelectedItemPosition();

            if (selectedBookingInt != AdapterView.INVALID_POSITION && !bookings.isEmpty()){
                Booking selectedBooking = bookings.get(selectedBookingInt);

                Intent intent = new Intent(BookingsActivity.this, ConfirmCancellationActivity.class);
                intent.putExtra("SELECTED_BOOKING", selectedBooking);
                startActivity(intent);
            }
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}
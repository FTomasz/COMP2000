package com.example.comp2000.ui.bookings;

import android.content.Intent;
import android.os.Bundle;

import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.comp2000.R;
import com.example.comp2000.data.local.DatabaseManager;
import com.example.comp2000.data.session.SessionManager;
import com.example.comp2000.model.Booking;
import com.example.comp2000.model.Employee;
import com.example.comp2000.repository.BookingRepository;
import com.example.comp2000.ui.adapter.BookingAdapter;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class BookingsActivity extends AppCompatActivity {

    private BookingAdapter bookingAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_view_bookings);

        RecyclerView bookingsRecyclerView = findViewById(R.id.bookingsRecyclerView);
        Button createBookingBTN = findViewById(R.id.createBookingBTN);
        Button amendBookingBTN = findViewById(R.id.amendBooking);
        Button cancelBookingBTN = findViewById(R.id.cancelBookingBTN);
        TextView bookingPreview = findViewById(R.id.bookingPreview);
        SimpleDateFormat dateTimeFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm");


        bookingsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        bookingAdapter = new BookingAdapter(boo -> {
            String bookingPreviewTxt = "Booking info:\n" +
                    "\nOwner: " + boo.getOwner() +
                    "\nStart time: " + dateTimeFormat.format(new Date(boo.getStart_time())) +
                    "\nEnd time: " + dateTimeFormat.format(new Date(boo.getEnd_time())) +
                    "\n:Attendees " + boo.getAttendees() +
                    "\nStatus: " + boo.getStatus();
        });
        bookingsRecyclerView.setAdapter(bookingAdapter);

        Employee currentUser = SessionManager.getCurrentUser(this);
        String role = currentUser != null ? currentUser.getUsertype() : "employee";
        String username = currentUser != null ? currentUser.getUsername() : "";

        BookingRepository.getInstance(this).getBookings(role, username, new BookingRepository.Callback<List<Booking>>() {
            @Override
            public void onSuccess(List<Booking> result) {
                bookingAdapter.setBookings(result);
                if(result.isEmpty()){
                    bookingPreview.setText("No bookings found!");
                }
            }
            @Override
            public void onError(String error) {
                Toast.makeText(BookingsActivity.this, error, Toast.LENGTH_SHORT).show();
            }
        });

        createBookingBTN.setOnClickListener(v -> {
            Intent intent = new Intent(BookingsActivity.this, CreateBookingActivity.class);
            startActivity(intent);
        });

        amendBookingBTN.setOnClickListener(v -> {
            Booking selectedBooking = bookingAdapter.getSelectedBooking();
            if (selectedBooking != null) {
                Intent intent = new Intent(BookingsActivity.this, CreateBookingActivity.class);
                intent.putExtra("AMEND_BOOKING", selectedBooking);
                startActivity(intent);
            } else {
                Toast.makeText(this, "Please select a booking!", Toast.LENGTH_SHORT).show();
            }
        });

        cancelBookingBTN.setOnClickListener(v -> {
            Booking selectedBooking = bookingAdapter.getSelectedBooking();

            if (selectedBooking != null){
                Intent intent = new Intent(BookingsActivity.this, ConfirmCancellationActivity.class);
                intent.putExtra("SELECTED_BOOKING", selectedBooking);
                startActivity(intent);
            } else {
                Toast.makeText(this, "Please select a booking!", Toast.LENGTH_SHORT).show();
            }
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}
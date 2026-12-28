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
import com.example.comp2000.data.session.SessionManager;
import com.example.comp2000.model.Employee;
import com.example.comp2000.repository.BookingRepository;
import com.example.comp2000.ui.home.HomeActivity;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ConfirmBookingActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_confirm_booking);


        Button confirmBookingBTN = findViewById(R.id.confirmBookingBTN);
        Button amendBookingBTN = findViewById(R.id.amendBookingBTN);
        TextView bookingDetails = findViewById(R.id.bookingDetailsConfirmation);

        Intent incomingIntent = getIntent();
        int amendBookingId = incomingIntent.getIntExtra("AMEND_BOOKING_ID", -1);
        int roomId = incomingIntent.getIntExtra("ROOM_ID", -1);
        String roomName = incomingIntent.getStringExtra("ROOM_NAME");
        String roomType = incomingIntent.getStringExtra("ROOM_TYPE");
        int roomCapacity = incomingIntent.getIntExtra("ROOM_CAPACITY", 0);
        String date = incomingIntent.getStringExtra("DATE");
        String startTime = incomingIntent.getStringExtra("START_TIME");
        String endTime = incomingIntent.getStringExtra("END_TIME");
        String bookedForUsername = incomingIntent.getStringExtra("BOOKED_FOR_USERNAME");
        String bookedForName = incomingIntent.getStringExtra("BOOKED_FOR_NAME");

        String bookingSummary = "Booking summary:\n\n" +
                roomType + " room: " + roomName + "(" + roomCapacity + ")\n" +
                "Date: " + date + "\n(" + startTime + "-" + endTime + ")\n" +
                "Booking for: " + bookedForName + "( " + bookedForUsername + " )";

        bookingDetails.setText(bookingSummary);


        confirmBookingBTN.setOnClickListener(v -> {
            Employee currentUser = SessionManager.getCurrentUser(ConfirmBookingActivity.this);

            if(currentUser == null) {
                Toast.makeText(this, "Session expired, please login again!", Toast.LENGTH_SHORT).show();
                return;
            }

            long startTimestamp = toTimestamp(date, startTime);
            long endTimestamp = toTimestamp(date, endTime);

            //check if user is a manager, if they are then their booking is already approved by themselves, if not then the status needs to be set to pending
            boolean isManager = "manager".equalsIgnoreCase(currentUser.getUsertype());
            String ownerUsername = (bookedForUsername != null) ? bookedForUsername : currentUser.getUsername();

            confirmBookingBTN.setEnabled(false);

            BookingRepository.getInstance(this).saveBooking(amendBookingId, roomId, ownerUsername, currentUser.getUsername(), currentUser.getUsertype(), startTimestamp, endTimestamp, roomCapacity,
                    new BookingRepository.Callback<Boolean>() {
                        @Override
                        public void onSuccess(Boolean result) {
                            confirmBookingBTN.setEnabled(true);
                            String toastMessage = isManager ? "Booking confirmed!" : "Booking request submitted!";
                            Toast.makeText(ConfirmBookingActivity.this, toastMessage, Toast.LENGTH_SHORT).show();

                            Intent intent = new Intent(ConfirmBookingActivity.this, HomeActivity.class);
                            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                            startActivity(intent);
                            finish();
                        }

                        @Override
                        public void onError(String error) {
                            confirmBookingBTN.setEnabled(true);
                            Toast.makeText(ConfirmBookingActivity.this, error, Toast.LENGTH_SHORT).show();
                        }
                    });

        });

        amendBookingBTN.setOnClickListener(v -> {
            //return user to the booking so they can amend it
            finish();
        });


        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private long toTimestamp(String date, String time) {
        try {
            SimpleDateFormat temp = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.UK);
            Date parsedDate = temp.parse(date + " " + time);
            return parsedDate != null ? parsedDate.getTime() : 0L;
        } catch (ParseException e) {
            e.printStackTrace();
            return 0L;
        }
    }

}
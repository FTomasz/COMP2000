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
import com.example.comp2000.data.local.DatabaseManager;
import com.example.comp2000.model.Booking;
import com.example.comp2000.ui.home.HomeActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ConfirmCancellationActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_confirm_cancellation);

        Booking cancelBooking = (Booking) getIntent().getSerializableExtra("SELECTED_BOOKING");
        DatabaseManager db = new DatabaseManager(this);
        Button confirmCancellationBTN = findViewById(R.id.confirmCancellationBTN);
        Button goBackBTN = findViewById(R.id.goBackBTN);
        TextView bookingPreviewCancellation = findViewById(R.id.bookingPreviewCancellation);
        SimpleDateFormat dateTimeFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.UK);

        bookingPreviewCancellation.setText("Booking info:" +
                "\n\nOwner: " + cancelBooking.getOwner() +
                "\nStart Time: " + dateTimeFormat.format(new Date(cancelBooking.getStart_time())) +
                "\nEnd Time: " + dateTimeFormat.format(new Date(cancelBooking.getEnd_time())) +
                "\nAttendees: " + cancelBooking.getAttendees() +
                "\nStatus: " + cancelBooking.getStatus()
        );


        confirmCancellationBTN.setOnClickListener(v -> {
            if(cancelBooking != null){
                boolean isDeleted = db.deleteBooking(cancelBooking.getId());

                if (isDeleted){
                    Toast.makeText(this, "Booking has been cancelled", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Unable to cancel booking", Toast.LENGTH_SHORT).show();
                }
            }

            Intent intent = new Intent(ConfirmCancellationActivity.this, HomeActivity.class);
            startActivity(intent);
            finish();
        });

        goBackBTN.setOnClickListener(v -> {
            finish();
        });


        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}
package com.example.comp2000.ui.bookings;

import android.content.Intent;
import android.os.Bundle;
import android.security.ConfirmationCallback;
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
import com.example.comp2000.repository.BookingRepository;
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

        goBackBTN.setOnClickListener(v-> finish());

        confirmCancellationBTN.setOnClickListener(v -> {
            if(cancelBooking != null) return;
            confirmCancellationBTN.setEnabled(false);

            BookingRepository.getInstance(this).cancelBooking(cancelBooking.getId(), new BookingRepository.Callback<Boolean>() {
                @Override
                public void onSuccess(Boolean result) {
                    Toast.makeText(ConfirmCancellationActivity.this, "Booking has been cancelled!", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(ConfirmCancellationActivity.this, HomeActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(intent);
                    finish();
                }

                @Override
                public void onError(String error) {
                    confirmCancellationBTN.setEnabled(true);
                    Toast.makeText(ConfirmCancellationActivity.this, error, Toast.LENGTH_SHORT).show();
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
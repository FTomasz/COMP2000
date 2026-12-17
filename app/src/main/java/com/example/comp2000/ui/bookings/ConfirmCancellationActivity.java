package com.example.comp2000.ui.bookings;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.comp2000.R;
import com.example.comp2000.ui.home.HomeActivity;

public class ConfirmCancellationActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_confirm_cancellation);

        Button confirmCancellationBTN = findViewById(R.id.confirmCancellationBTN);
        Button goBackBTN = findViewById(R.id.goBackBTN);

        confirmCancellationBTN.setOnClickListener(v -> {
            Intent intent = new Intent(ConfirmCancellationActivity.this, HomeActivity.class);
            startActivity(intent);
            finish();
        });

        goBackBTN.setOnClickListener(v -> {
            Intent intent = new Intent(ConfirmCancellationActivity.this, BookingsActivity.class);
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
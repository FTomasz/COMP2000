package com.example.comp2000.ui.requests;

import android.os.Bundle;

import com.example.comp2000.R;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class RequestsActivity extends AppCompatActivity {


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_view_requests);

        String[] requests = {"Request A", "Request B", "Request C", "Request D", "Request E"};
        TextView requestInfo = findViewById(R.id.requestInfo);
        Button approveButton = findViewById(R.id.approveButton);
        Button declineButton = findViewById(R.id.declineButton);

        ChipGroup chipGroup = findViewById(R.id.requestChipGroup);
        chipGroup.removeAllViews();
        for (String category : requests) {
            Chip chip = new Chip(this);
            chip.setText(category);
            chip.setCheckable(true);
            chip.setId(View.generateViewId());
            chipGroup.addView(chip);
        }

        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (!checkedIds.isEmpty()) {
                int selectedChipId = checkedIds.get(0);
                Chip selectedChip = group.findViewById(selectedChipId);
                String chipText = selectedChip.getText().toString();
//              set the textview under the requests to show info about that chip
                requestInfo.setText(chipText);
                approveButton.setVisibility(View.VISIBLE);
                declineButton.setVisibility(View.VISIBLE);

            }
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}
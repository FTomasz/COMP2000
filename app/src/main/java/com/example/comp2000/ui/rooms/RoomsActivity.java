package com.example.comp2000.ui.rooms;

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

public class RoomsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_view_rooms);

        Button createRoomBTN = findViewById(R.id.createRoomBTN);

        createRoomBTN.setOnClickListener(v -> {
            Intent intent = new Intent(RoomsActivity.this, CreateRoomActivity.class);
            startActivity(intent);
            finish();
        });


        Spinner roomSpinner = findViewById(R.id.roomSpinner);

//        all info will be pulled from a live database where the room info is stored
        String[] rooms = {"Room 1", "Room 2", "Room 3", "Room 4"};
        TextView roomInfo = findViewById(R.id.roomInfo);

        ArrayAdapter<String> roomAdapter = new ArrayAdapter<>(this, R.layout.spinner_item, rooms);
        roomAdapter.setDropDownViewResource(R.layout.spinner_item);
        roomSpinner.setAdapter(roomAdapter);

        roomSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedRoom = parent.getItemAtPosition(position).toString() + " info";
                roomInfo.setText(selectedRoom);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}
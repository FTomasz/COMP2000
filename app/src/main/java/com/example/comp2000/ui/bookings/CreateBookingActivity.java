package com.example.comp2000.ui.bookings;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.comp2000.R;
import com.example.comp2000.data.local.DatabaseManager;
import com.example.comp2000.model.Room;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class CreateBookingActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_create_booking);

        Button submitBookingBTN = findViewById(R.id.submitBookingBTN);

        submitBookingBTN.setOnClickListener(v -> {
            Intent intent = new Intent(CreateBookingActivity.this, ConfirmBookingActivity.class);
            startActivity(intent);
            finish();
        });

        EditText selectEndTime = findViewById(R.id.selectEndTime);
        EditText selectStartTime = findViewById(R.id.selectStartTime);
        EditText selectDate = findViewById(R.id.selectDate);

        selectDate.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            DatePickerDialog datePicker = new DatePickerDialog(
                    CreateBookingActivity.this,
                    (view, year, month, dayOfMonth) -> {
                        String formattedDate = String.format(Locale.UK, "%02d/%02d/%04d",
                                dayOfMonth, month + 1, year);
                        selectDate.setText(formattedDate);
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
            );
            datePicker.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
            datePicker.show();
        });

        selectStartTime.setOnClickListener(v -> showTimePicker(selectStartTime));
        selectEndTime.setOnClickListener(v -> showTimePicker(selectEndTime));




        Spinner selectRoomSpinner = findViewById(R.id.roomListSpinner);
        Spinner selectEmployeeSpinner = findViewById(R.id.employeeListSpinner);

        DatabaseManager dbManager = new DatabaseManager(this);

        List<Room> rooms = dbManager.getAllRooms();
        List<String> roomNames = new ArrayList<>();

        for(Room room : rooms){
            roomNames.add(room.getName() + " (" + room.getType() + " [" + room.getCapacity() + "])");
        }

        //TODO - list of employees from the API
        String[] employees = {"Employee 1", "Employee 2", "Employee 3", "Employee 4"};

        ArrayAdapter<String> roomAdapter = new ArrayAdapter<>(this, R.layout.spinner_item, roomNames);
        roomAdapter.setDropDownViewResource(R.layout.spinner_item);
        selectRoomSpinner.setAdapter(roomAdapter);


        ArrayAdapter<String> employeeAdapter = new ArrayAdapter<>(this, R.layout.spinner_item, employees);
        employeeAdapter.setDropDownViewResource(R.layout.spinner_item);
        selectEmployeeSpinner.setAdapter(employeeAdapter);



        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void showTimePicker(EditText edittext) {
        Calendar calendar = Calendar.getInstance();
        TimePickerDialog timePickerDialog = new TimePickerDialog(
                this,
                (view, hourOfDay, minute) -> {
                    String formattedTime = String.format(Locale.UK, "%02d:%02d", hourOfDay, minute);
                    edittext.setText(formattedTime);
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                true
                );
        timePickerDialog.show();
    }
}
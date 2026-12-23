package com.example.comp2000.ui.bookings;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.se.omapi.Session;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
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
import com.example.comp2000.model.Employee;
import com.example.comp2000.model.EmployeeService;
import com.example.comp2000.model.Room;
import com.example.comp2000.data.session.SessionManager;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class CreateBookingActivity extends AppCompatActivity {

    private List<Employee> employeeList = new ArrayList<>(); //stored at class level so can be accessed by other classes
    private List<Room> rooms = new ArrayList<>();
    //initialise booking to be amended if sent with the intent
    private Booking amendBooking = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_create_booking);

        EditText selectEndTime = findViewById(R.id.selectEndTime);
        EditText selectStartTime = findViewById(R.id.selectStartTime);
        EditText selectDate = findViewById(R.id.selectDate);

        Spinner selectRoomSpinner = findViewById(R.id.roomListSpinner);
        Spinner employeeListSpinner = findViewById(R.id.employeeListSpinner);

        DatabaseManager db = new DatabaseManager(this);

        rooms = db.getAllRooms();
        List<String> roomNames = new ArrayList<>();

        Button submitBookingBTN = findViewById(R.id.submitBookingBTN);
        Employee currentUser = SessionManager.getCurrentUser(this);

        TextView banner = findViewById(R.id.newBookingBanner);

        for(Room room : rooms){
            roomNames.add(room.getName() + " (" + room.getType() + " [" + room.getCapacity() + "])");
        }

        ArrayAdapter<String> roomAdapter = new ArrayAdapter<>(this, R.layout.spinner_item, roomNames);
        roomAdapter.setDropDownViewResource(R.layout.spinner_item);
        selectRoomSpinner.setAdapter(roomAdapter);

        if(getIntent().hasExtra("AMEND_BOOKING")){
            amendBooking = (Booking) getIntent().getSerializableExtra("AMEND_BOOKING");
            banner.setText("Amend Booking");
            submitBookingBTN.setText("Save changes");
        }

        if(amendBooking != null) {
            SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.UK);
            SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.UK);

            selectDate.setText(dateFormat.format(new Date(amendBooking.getStart_time())));
            selectStartTime.setText(timeFormat.format(new Date(amendBooking.getStart_time())));
            selectEndTime.setText(timeFormat.format(new Date(amendBooking.getEnd_time())));

            for (int i = 0; i < rooms.size(); i++) {
                if(rooms.get(i).getId() == amendBooking.getRoomId()) {
                    selectRoomSpinner.setSelection(i);
                    break;
                }
            }

        }

        //LISTENERS
        selectStartTime.setOnClickListener(v -> showTimePicker(selectStartTime));
        selectEndTime.setOnClickListener(v -> showTimePicker(selectEndTime));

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


        EmployeeService.getAllEmployees(this, employees -> {
            if(employees != null) {
                employeeList = employees;
                List<String> employeeNames = new ArrayList<>();

                for (Employee employee : employees){
                    employeeNames.add(employee.getFirstname() + " " + employee.getLastname());
                }

                ArrayAdapter<String> employeeAdapter = new ArrayAdapter<>(CreateBookingActivity.this, R.layout.spinner_item, employeeNames);
                employeeAdapter.setDropDownViewResource(R.layout.spinner_item);
                employeeListSpinner.setAdapter(employeeAdapter);

                if(amendBooking != null) {
                    for (int i = 0; i < employeeList.size(); i++) {
                        String employeeName = employeeList.get(i).getFirstname() + " " + employeeList.get(i).getLastname();
                        if (employeeName.equalsIgnoreCase(amendBooking.getOwner())) {
                            employeeListSpinner.setSelection(i);
                            break;
                        }
                    }
                }
            } else {
                Toast.makeText(CreateBookingActivity.this, "Unable to load employees", Toast.LENGTH_SHORT).show();
            }
        });


        submitBookingBTN.setOnClickListener(v -> {

            String date = selectDate.getText().toString().trim();
            String startTime = selectStartTime.getText().toString().trim();
            String endTime = selectEndTime.getText().toString().trim();

            if (date.isEmpty() || startTime.isEmpty() || endTime.isEmpty()) {
                Toast.makeText(this, "Please ensure all fields are filled in before submitting.", Toast.LENGTH_SHORT).show();
                return;
            }

            if(endTime.compareTo(startTime) <= 0) {
                Toast.makeText(this, "The end time cannot be before the start time!", Toast.LENGTH_SHORT).show();
                return;
            }

            Room selectedRoom = rooms.get(selectRoomSpinner.getSelectedItemPosition());

            Employee selectedEmployee = employeeList.get(employeeListSpinner.getSelectedItemPosition());
            String bookedForId = selectedEmployee.getId();
            String bookedForName = selectedEmployee.getFirstname() + " " + selectedEmployee.getLastname();


            Intent intent = new Intent(CreateBookingActivity.this, ConfirmBookingActivity.class);

            if (amendBooking != null) {
                intent.putExtra("AMEND_BOOKING_ID", amendBooking.getId());
            }

            intent.putExtra("ROOM_ID", selectedRoom.getId());
            intent.putExtra("ROOM_NAME", selectedRoom.getName());
            intent.putExtra("ROOM_TYPE", selectedRoom.getType());
            intent.putExtra("ROOM_CAPACITY", selectedRoom.getCapacity());
            intent.putExtra("DATE", date);
            intent.putExtra("START_TIME", startTime);
            intent.putExtra("END_TIME", endTime);
            intent.putExtra("BOOKED_FOR_ID", bookedForId);
            intent.putExtra("BOOKED_FOR_NAME", bookedForName);
            startActivity(intent);
        });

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
package com.example.comp2000.ui.bookings;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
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
import com.example.comp2000.model.Booking;
import com.example.comp2000.model.Employee;
import com.example.comp2000.data.api.EmployeeService;
import com.example.comp2000.model.Room;
import com.example.comp2000.data.session.SessionManager;
import com.example.comp2000.repository.BookingRepository;

import java.text.ParseException;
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
        TextView selectUserLabel = findViewById(R.id.selectUserLabel);

        Button submitBookingBTN = findViewById(R.id.submitBookingBTN);
        Employee currentUser = SessionManager.getCurrentUser(this);
        TextView banner = findViewById(R.id.newBookingBanner);

        boolean isManager = currentUser != null && "manager".equalsIgnoreCase(currentUser.getUsertype());
        String userRole = currentUser != null ? currentUser.getUsertype() : "employee";

        if(!isManager) {
            employeeListSpinner.setVisibility(View.GONE);
            selectUserLabel.setVisibility(View.GONE);
        }

        loadRoomsForSelection(userRole, 0L, 0L, selectRoomSpinner);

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
        selectStartTime.setOnClickListener(v -> showTimePicker(selectStartTime, () -> refreshRoomsIfReady(userRole, selectDate, selectStartTime, selectEndTime, selectRoomSpinner)));
        selectEndTime.setOnClickListener(v -> showTimePicker(selectEndTime, () -> refreshRoomsIfReady(userRole, selectDate, selectStartTime, selectEndTime, selectRoomSpinner)));

        selectDate.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            DatePickerDialog datePicker = new DatePickerDialog(
                    CreateBookingActivity.this,
                    (view, year, month, dayOfMonth) -> {
                        String formattedDate = String.format(Locale.UK, "%02d/%02d/%04d",
                                dayOfMonth, month + 1, year);
                        selectDate.setText(formattedDate);
                        refreshRoomsIfReady(userRole, selectDate, selectStartTime, selectEndTime, selectRoomSpinner);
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
                        String employeeName = employeeList.get(i).getUsername();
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

            if (rooms.isEmpty()) {
                Toast.makeText(this, "No rooms are available for the selected date and time!", Toast.LENGTH_SHORT).show();
                return;
            }

            Room selectedRoom = rooms.get(selectRoomSpinner.getSelectedItemPosition());
            String bookedForUsername;
            String bookedForName;

            if (isManager && !employeeList.isEmpty()) {
                Employee selectedEmployee = employeeList.get(employeeListSpinner.getSelectedItemPosition());
                bookedForUsername = selectedEmployee.getUsername();
                bookedForName = selectedEmployee.getFirstname() + " " + selectedEmployee.getLastname();
            } else if (currentUser != null) {
                bookedForUsername = currentUser.getUsername();
                bookedForName = currentUser.getFirstname() + " " + currentUser.getLastname();
            } else {
                Toast.makeText(this, "Session has expired, please login again!", Toast.LENGTH_SHORT).show();
                return;
            }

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
            intent.putExtra("BOOKED_FOR_USERNAME", bookedForUsername);
            intent.putExtra("BOOKED_FOR_NAME", bookedForName);
            startActivity(intent);
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void showTimePicker(EditText edittext, Runnable onTimeSelected) {
        Calendar calendar = Calendar.getInstance();
        TimePickerDialog timePickerDialog = new TimePickerDialog(
                this,
                (view, hourOfDay, minute) -> {
                    String formattedTime = String.format(Locale.UK, "%02d:%02d", hourOfDay, minute);
                    edittext.setText(formattedTime);
                    if (onTimeSelected != null) onTimeSelected.run();
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                true
                );
        timePickerDialog.show();
    }

    private void refreshRoomsIfReady(String userRole, EditText dateEt, EditText startEt, EditText endEt, Spinner roomSpinner) {
        String date = dateEt.getText().toString().trim();
        String start = startEt.getText().toString().trim();
        String end = endEt.getText().toString().trim();

        if (!date.isEmpty() && !start.isEmpty() && !end.isEmpty() && end.compareTo(start) > 0){
            long startTimestamp = toTimestamp(date, start);
            long endTimestamp = toTimestamp(date, end);
            loadRoomsForSelection(userRole, startTimestamp, endTimestamp, roomSpinner);
        }
    }

    private void loadRoomsForSelection(String userRole, long startTimestamp, long endTimestamp, Spinner roomSpinner){
        String effectiveRole = (startTimestamp == 0L || endTimestamp == 0L) ? "manager" : userRole;

        BookingRepository.getInstance(this).getRooms(effectiveRole, startTimestamp, endTimestamp, new BookingRepository.Callback<List<Room>>() {
            @Override
            public void onSuccess(List<Room> result) {
                rooms = result;
                List<String> roomNames = new ArrayList<>();
                for (Room room : rooms) {
                    roomNames.add(room.getType()+ " " + room.getName() + " (" + room.getCapacity() + ")");
                }

                ArrayAdapter<String> roomAdapter = new ArrayAdapter<>(CreateBookingActivity.this, R.layout.spinner_item, roomNames);
                roomAdapter.setDropDownViewResource(R.layout.spinner_item);
                roomSpinner.setAdapter(roomAdapter);

                if (amendBooking != null){
                    for (int i = 0; i < rooms.size(); i++) {
                        if(rooms.get(i).getId() == amendBooking.getRoomId()) {
                            roomSpinner.setSelection(i);
                            break;
                        }
                    }
                }
            }

            @Override
            public void onError(String error) {
                Toast.makeText(CreateBookingActivity.this, error, Toast.LENGTH_SHORT).show();
            }
        });
    }
    private long toTimestamp(String date, String time) {
        try {
            SimpleDateFormat temp = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.UK);
            Date parsedDate = temp.parse(date + " " + time);
            return parsedDate != null ? parsedDate.getTime() : 0L;
        } catch (ParseException e) {
            return 0L;
        }
    }
}
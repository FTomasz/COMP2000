package com.example.comp2000.ui.rooms;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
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
import com.example.comp2000.data.session.SessionManager;
import com.example.comp2000.model.Booking;
import com.example.comp2000.model.Employee;
import com.example.comp2000.model.Room;
import com.example.comp2000.repository.BookingRepository;
import com.example.comp2000.ui.adapter.RoomAdapter;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class RoomsActivity extends AppCompatActivity {
    private RoomAdapter roomAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_view_rooms);


        Employee currentUser = SessionManager.getCurrentUser(this);
        boolean isManager = currentUser != null && "manager".equalsIgnoreCase(currentUser.getUsertype());
        String role = currentUser != null ? currentUser.getUsertype() : "employee";
        Button createRoomBTN = findViewById(R.id.createRoomBTN);
        if(!isManager){
            createRoomBTN.setVisibility(View.GONE);
        }

        createRoomBTN.setOnClickListener(v -> {
            Intent intent = new Intent(RoomsActivity.this, CreateRoomActivity.class);
            startActivity(intent);
        });


        RecyclerView roomsRecyclerView = findViewById(R.id.roomsRecyclerView);
        TextView roomInfo = findViewById(R.id.roomInfo);

        roomsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        roomAdapter = new RoomAdapter((room, isBooked) -> {
            String info = "Room: " + room.getName() +
                    "\nType: " + room.getType() +
                    "\nCapacity: " + room.getCapacity() +
                    "\nStatus: " + (isBooked ? "Booked" : "Vacant");
            roomInfo.setText(info);
        });
        roomsRecyclerView.setAdapter(roomAdapter);

        long now = System.currentTimeMillis();
        long oneHourLater = now + 3600000L;

        BookingRepository repo = BookingRepository.getInstance(this);
        repo.getRooms(role, now, oneHourLater, new BookingRepository.Callback<List<Room>>() {
            @Override
            public void onSuccess(List<Room> rooms) {
                repo.getBookings("manager", "", new BookingRepository.Callback<List<Booking>>() {
                    @Override
                    public void onSuccess(List<Booking> bookings) {
                        Set<Integer> bookedIds = new HashSet<>();
                        for (Booking b : bookings) {
                            if (!"CANCELLED".equalsIgnoreCase(b.getStatus()) && b.getStart_time() < oneHourLater && b.getEnd_time() > now) {
                                bookedIds.add(b.getRoomId());
                            }
                        }
                        roomAdapter.setRooms(rooms, bookedIds);
                    }

                    @Override
                    public void onError(String error) {
                        roomAdapter.setRooms(rooms, new HashSet<>());
                    }
                });
            }

            @Override
            public void onError(String error) {
                Toast.makeText(RoomsActivity.this, error, Toast.LENGTH_SHORT).show();
            }
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}
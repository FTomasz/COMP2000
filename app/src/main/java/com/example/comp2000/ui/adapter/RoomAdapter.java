package com.example.comp2000.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.comp2000.R;
import com.example.comp2000.model.Room;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class RoomAdapter extends RecyclerView.Adapter<RoomAdapter.RoomViewHolder> {

    public interface OnRoomClickListener {
        void onRoomClick(Room room, boolean isBooked);
    }

    private List<Room> rooms = new ArrayList<>();
    private Set<Integer> bookedRoomIds = new HashSet<>();
    private final OnRoomClickListener listener;

    public RoomAdapter(OnRoomClickListener listener) {
        this.listener = listener;
    }

    public void setRooms(List<Room> newRooms, Set<Integer> bookedIds) {
        this.rooms = newRooms != null ? newRooms : new ArrayList<>();
        this.bookedRoomIds = bookedIds != null ? bookedIds : new HashSet<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RoomViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_room, parent, false);
        return new RoomViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RoomViewHolder holder, int position) {
        Room room = rooms.get(position);
        boolean isBooked = bookedRoomIds.contains(room.getId());

        holder.name.setText(room.getName() + " (" + room.getType() + ")");
        holder.details.setText("Capacity: " + room.getCapacity() + " | Status: " + (isBooked ? "Booked" : "Vacant"));

        holder.itemView.setOnClickListener(v -> {
            if(listener != null) {
                listener.onRoomClick(room, isBooked);
            }
        });
    }

    @Override
    public int getItemCount(){
        return rooms.size();
    }

    static class RoomViewHolder extends RecyclerView.ViewHolder {
        TextView name, details;

        RoomViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.roomItemName);
            details = itemView.findViewById(R.id.roomItemDetails);
        }
    }
}

package com.example.comp2000.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.comp2000.R;
import com.example.comp2000.model.Booking;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class BookingAdapter extends RecyclerView.Adapter<BookingAdapter.BookingViewHolder> {

    public interface OnBookingClickListener {
        void onBookingClick(Booking booking);
    }

    private List<Booking> bookings = new ArrayList<>();
    private final OnBookingClickListener listener;
    private int selectedPosition = RecyclerView.NO_POSITION;
    private final SimpleDateFormat dateTimeFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.UK);
    private final SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.UK);

    public BookingAdapter(OnBookingClickListener listener) {
        this.listener = listener;
    }

    public void setBookings(List<Booking> newBookings) {
        this.bookings = newBookings != null ? newBookings : new ArrayList<>();
        this.selectedPosition = RecyclerView.NO_POSITION;
        notifyDataSetChanged();
    }

    public Booking getSelectedBooking() {
        if (selectedPosition != RecyclerView.NO_POSITION && selectedPosition < bookings.size()) {
            return bookings.get(selectedPosition);
        }
        return null;
    }

    @NonNull
    @Override
    public BookingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType){
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_booking, parent, false);
        return new BookingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookingViewHolder holder, int position) {
        Booking booking = bookings.get(position);
        holder.title.setText("Room ID:" + booking.getRoomId() + " - " + booking.getOwner());

        String startStr = dateTimeFormat.format(new Date(booking.getStart_time()));
        String endStr = dateTimeFormat.format(new Date(booking.getEnd_time()));
        holder.time.setText(startStr + " - " + endStr + " (" + booking.getAttendees() + ")");
        holder.status.setText("Status: " + booking.getStatus());

        holder.itemView.setOnClickListener(v -> {
           selectedPosition = holder.getAdapterPosition();
           if(listener!=null){
               listener.onBookingClick(booking);
           }
        });
    }

    @Override
    public int getItemCount() {
        return bookings.size();
    }

    static class BookingViewHolder extends RecyclerView.ViewHolder {
        TextView title, time, status;

        BookingViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.bookingItemTitle);
            time = itemView.findViewById(R.id.bookingItemTime);
            status = itemView.findViewById(R.id.bookingItemStatus);
        }
    }
}

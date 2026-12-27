package com.example.comp2000.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import com.example.comp2000.data.local.DatabaseManager;
import com.example.comp2000.model.Booking;
import com.example.comp2000.model.Room;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class BookingRepository {
    public interface Callback<T> {
        void onSuccess(T result);
        void onError(String error);
    }
    private static volatile BookingRepository instance;
    private final DatabaseManager dbManager;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private BookingRepository(Context context) {
        this.dbManager = DatabaseManager.getInstance(context);
    }

    public static BookingRepository getInstance(Context context) {
        if (instance == null) {
            synchronized (BookingRepository.class) {
                if (instance == null) {
                    instance = new BookingRepository(context);
                }
            }
        }
        return instance;
    }

    public void saveBooking(int amendBookingId, int roomId, String owner, String bookedBy, String userRole, long startTime, long endTime, int attendees, Callback<Boolean> callback){
        executor.execute(() -> {
            if(dbManager.overlappingBooking(roomId, startTime, endTime, amendBookingId)){
                postError(callback, "Room has already been booked for that date and time!");
                return;
            }
            boolean isManager = "manager".equalsIgnoreCase(userRole);
            String status = isManager ? "CONFIRMED" : "PENDING";
            String approvedBy = isManager ? bookedBy : null;

            boolean saved = (amendBookingId != -1)
                    ? dbManager.amendBooking(amendBookingId,roomId,owner,bookedBy,startTime,endTime,attendees,status,approvedBy)
                    : dbManager.insertBooking(roomId,owner,bookedBy,startTime,endTime,attendees,status,approvedBy);

            if (saved) {
                postSuccess(callback, true);
            }else{
                postError(callback, "Failed to save booking!");
            }
        });
    }

    public void getBookings(String userRole, String username, Callback <List<Booking>> callback){
        executor.execute(() -> {
            List<Booking> bookings = "manager".equalsIgnoreCase(userRole)
                    ? dbManager.getAllBookings() : dbManager.getBookingsByUser(username);
            postSuccess(callback, bookings);
        });
    }
    public void getRooms(String userRole, long startTime, long endTime, Callback<List<Room>> callback){
        executor.execute(() -> {
            List<Room> rooms = "manager".equalsIgnoreCase(userRole)
                    ? dbManager.getAllRooms() : dbManager.getAvailableRooms(startTime, endTime);
            postSuccess(callback, rooms);
        });
    }

    public void updateBookingStatus(int bookingId, String status, String approvedBy,Callback<Boolean> callback){
        executor.execute(() -> {
            boolean updated = dbManager.updateBookingStatus(bookingId,status,approvedBy);
            if(updated) {
                postSuccess(callback, true);
            } else {
                postError(callback, "Failed to update booking!");
            }
        });
    }

    public void cancelBooking(int bookingId, Callback<Boolean> callback) {
        executor.execute(() -> {
            boolean deleted = dbManager.deleteBooking(bookingId);
            if(deleted) {
                postSuccess(callback, true);
            } else {
                postError(callback, "Unable to cancel booking!");
            }
        });
    }


    private <T> void postSuccess(Callback<T> callback, T result){
        mainHandler.post(() -> callback.onSuccess(result));
    }

    private <T> void postError(Callback<T> callback, String error){
        mainHandler.post(() -> callback.onError(error));
    }

}

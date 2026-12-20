package com.example.comp2000.data.local;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.core.database.sqlite.SQLiteDatabaseKt;

import com.example.comp2000.model.Booking;
import com.example.comp2000.model.Room;

public class DatabaseManager extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "office_booking_system.db";
    private static final int DATABASE_VERSION = 1;
    //Booking(int roomId,, String bookingOwner, String dateBooked, String dateOfBooking, String status, String approvedBy) {
    //Room(int id, String name, int capacity, String type)

    //ROOMS
    private static final String TABLE_ROOMS = "rooms";
    private static final String ROOM_ID = "id";
    private static final String ROOM_NAME = "name";
    private static final String ROOM_CAPACITY = "capacity";
    private static final String ROOM_TYPE = "type";

    //BOOKINGS
    private static final String TABLE_BOOKINGS = "bookings";
    private static final String BOOKING_ID = "id";
    private static final String BOOKING_ROOM_ID = "room_id";
    private static final String BOOKING_OWNER = "owner";
    private static final String BOOKING_DATETIME = "datetime";
    private static final String BOOKING_FOR_DATETIME = "for_datetime";
    private static final String BOOKING_STATUS = "status";
    private static final String BOOKING_APPROVED_BY = "approved_by";

    public DatabaseManager(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db){
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createRoomsTable = "";// TODO - create tables SQL
        String createBookingsTable = "";

        db.execSQL(createRoomsTable);
        db.execSQL(createBookingsTable);

        //TODO - add default rooms
        addDefaultRooms(db);
    }

    public void addDefaultRooms(SQLiteDatabase db){
        insertRoom(db, "Room 100", "Seminar", 150);
        insertRoom(db, "Room 101", "Seminar", 120);
        insertRoom(db, "Room 102", "Meeting", 20);
        insertRoom(db, "Room 103", "Meeting", 15);
        insertRoom(db, "Room 104", "Meeting", 15);
        insertRoom(db, "Room 105", "Meeting", 10);
    }
    public void insertRoom(SQLiteDatabase db, String name, String type, int capacity){
        ContentValues cv = new ContentValues();
        cv.put(ROOM_NAME, name);
        cv.put(ROOM_TYPE, type);
        cv.put(ROOM_CAPACITY, capacity);
        db.insert(TABLE_ROOMS, null, cv);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BOOKINGS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ROOMS);
        onCreate(db);
    }
}

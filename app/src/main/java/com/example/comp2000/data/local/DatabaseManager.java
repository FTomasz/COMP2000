package com.example.comp2000.data.local;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.comp2000.model.Booking;
import com.example.comp2000.model.Room;

import java.util.ArrayList;
import java.util.List;

public class DatabaseManager extends SQLiteOpenHelper {

    private static volatile DatabaseManager instance;

    private static final String DATABASE_NAME = "office_booking_system.db";
    private static final int DATABASE_VERSION = 2;

    //ROOMS
    //Room(int id, String name, int capacity, String type)
    private static final String TABLE_ROOMS = "rooms";
    private static final String ROOM_ID = "id";
    private static final String ROOM_NAME = "name";
    private static final String ROOM_TYPE = "type";
    private static final String ROOM_CAPACITY = "capacity";

    //BOOKINGS
    //Booking(int roomId, String owner, String bookedBy, int startTime, int endTime, int attendees, String created_at, String status, String approved_by)
    private static final String TABLE_BOOKINGS = "bookings";
    private static final String BOOKING_ID = "id";
    private static final String BOOKING_ROOM_ID = "room_id";
    private static final String BOOKING_OWNER = "owner";
    private static final String BOOKING_BOOKED_BY = "booked_by";
    private static final String BOOKING_START_TIME = "start_time";
    private static final String BOOKING_END_TIME = "end_time";
    private static final String BOOKING_ATTENDEES = "attendees";
    private static final String BOOKING_CREATED_AT = "created_at";
    private static final String BOOKING_STATUS = "status";
    private static final String BOOKING_APPROVED_BY = "approved_by";

    public static DatabaseManager getInstance(Context context) {
        if (instance == null) {
            synchronized (DatabaseManager.class) {
                if (instance == null) {
                    instance = new DatabaseManager(context.getApplicationContext());
                }
            }
        }
        return instance;
    }

    private DatabaseManager(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db){
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        //Room(int id, String name, int capacity, String type)
        String createRoomsTable = "CREATE TABLE "+ TABLE_ROOMS + " (" +
                ROOM_ID  + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                ROOM_NAME + " TEXT NOT NULL, " +
                ROOM_TYPE + " TEXT NOT NULL, " +
                ROOM_CAPACITY + " INTEGER NOT NULL)";

                // TODO - create tables SQL

        //Booking(int roomId, String owner, String bookedBy, int startTime, int endTime, int attendees, String created_at, String status, String approved_by)
        String createBookingsTable = "CREATE TABLE " + TABLE_BOOKINGS + " (" +
                BOOKING_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                BOOKING_ROOM_ID + " INTEGER NOT NULL, " +
                BOOKING_OWNER + " TEXT NOT NULL, " +
                BOOKING_BOOKED_BY + " TEXT NOT NULL, " +
                BOOKING_START_TIME + " INTEGER NOT NULL, " +
                BOOKING_END_TIME + " INTEGER NOT NULL, " +
                BOOKING_ATTENDEES + " INTEGER NOT NULL, " +
                BOOKING_CREATED_AT + " INTEGER NOT NULL, " +
                BOOKING_STATUS + " TEXT NOT NULL, " +
                BOOKING_APPROVED_BY + " TEXT, " +
                "FOREIGN KEY(" + BOOKING_ROOM_ID + ") REFERENCES " + TABLE_ROOMS + "(" + ROOM_ID + ") ON DELETE CASCADE)";
                ;

        db.execSQL(createRoomsTable);
        db.execSQL(createBookingsTable);
        addDefaultRooms(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BOOKINGS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ROOMS);
        onCreate(db);
    }

    //BOOKING METHODS
    public boolean insertBooking(int roomId, String owner, String bookedBy, long startTime, long endTime, int attendees, String status, String approvedBy){
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();

        cv.put(BOOKING_ROOM_ID, roomId);
        cv.put(BOOKING_OWNER, owner);
        cv.put(BOOKING_BOOKED_BY, bookedBy);
        cv.put(BOOKING_START_TIME, startTime);
        cv.put(BOOKING_END_TIME, endTime);
        cv.put(BOOKING_ATTENDEES, attendees);
        cv.put(BOOKING_CREATED_AT, System.currentTimeMillis());
        cv.put(BOOKING_STATUS, status);
        cv.put(BOOKING_APPROVED_BY, approvedBy);

        long result = db.insert(TABLE_BOOKINGS, null, cv);
        return result != -1;
    }

    public List<Booking> getAllBookings(){
        List<Booking> bookings = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_BOOKINGS, null);

        if (cursor.moveToFirst()) {
            do {
                bookings.add(new Booking(
                        cursor.getInt(cursor.getColumnIndexOrThrow(BOOKING_ID)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(BOOKING_ROOM_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(BOOKING_OWNER)),
                        cursor.getString(cursor.getColumnIndexOrThrow(BOOKING_BOOKED_BY)),
                        cursor.getLong(cursor.getColumnIndexOrThrow(BOOKING_START_TIME)),
                        cursor.getLong(cursor.getColumnIndexOrThrow(BOOKING_END_TIME)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(BOOKING_ATTENDEES)),
                        cursor.getLong(cursor.getColumnIndexOrThrow(BOOKING_CREATED_AT)),
                        cursor.getString(cursor.getColumnIndexOrThrow(BOOKING_STATUS)),
                        cursor.getString(cursor.getColumnIndexOrThrow(BOOKING_APPROVED_BY))
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return bookings;
    }

    public boolean overlappingBooking(int roomId, long newStart, long newEnd, int excludeBookingId){
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT COUNT(*) FROM " + TABLE_BOOKINGS + " WHERE " + BOOKING_ROOM_ID + " = ?" +
                " AND " + BOOKING_ID + " != ?" +
                " AND " + BOOKING_STATUS + " != 'CANCELLED'" +
                " AND " + BOOKING_START_TIME + " < ?" +
                " AND " + BOOKING_END_TIME + " > ?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(roomId), String.valueOf(excludeBookingId), String.valueOf(newEnd), String.valueOf(newStart)});

        boolean overlaps = false;
        if (cursor.moveToFirst()) {
            overlaps = cursor.getInt(0) > 0;
        }
        cursor.close();
        return overlaps;
    }

    public List<Booking> getBookingsByUser(String username){
        List<Booking> bookings = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        //if the user is related to the booking then show it to them
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_BOOKINGS + " WHERE " + BOOKING_OWNER + " = ? OR " + BOOKING_BOOKED_BY + " = ?", new String[]{username, username});
        if(cursor.moveToFirst()){
            do{
                bookings.add(new Booking(
                        cursor.getInt(cursor.getColumnIndexOrThrow(BOOKING_ID)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(BOOKING_ROOM_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(BOOKING_OWNER)),
                        cursor.getString(cursor.getColumnIndexOrThrow(BOOKING_BOOKED_BY)),
                        cursor.getLong(cursor.getColumnIndexOrThrow(BOOKING_START_TIME)),
                        cursor.getLong(cursor.getColumnIndexOrThrow(BOOKING_END_TIME)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(BOOKING_ATTENDEES)),
                        cursor.getLong(cursor.getColumnIndexOrThrow(BOOKING_CREATED_AT)),
                        cursor.getString(cursor.getColumnIndexOrThrow(BOOKING_STATUS)),
                        cursor.getString(cursor.getColumnIndexOrThrow(BOOKING_APPROVED_BY))
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return bookings;
    }

    public boolean amendBooking(int amendBookingId, int roomId, String owner, String bookedBy, long startTime, long endTime, int attendees, String status, String approvedBy) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();

        cv.put(BOOKING_ROOM_ID, roomId);
        cv.put(BOOKING_OWNER, owner);
        cv.put(BOOKING_BOOKED_BY, bookedBy);
        cv.put(BOOKING_START_TIME, startTime);
        cv.put(BOOKING_END_TIME, endTime);
        cv.put(BOOKING_ATTENDEES, attendees);
        cv.put(BOOKING_STATUS, status);
        cv.put(BOOKING_APPROVED_BY, approvedBy);

        int rowsAffected = db.update(TABLE_BOOKINGS, cv, BOOKING_ID + " = ?", new String[]{String.valueOf(amendBookingId)});
        return rowsAffected > 0;
    }
    public boolean deleteBooking(int bookingId){
        SQLiteDatabase db = this.getWritableDatabase();
        int rowsDeleted = db.delete(TABLE_BOOKINGS, BOOKING_ID + " = ?", new String[]{String.valueOf(bookingId)});
        return rowsDeleted > 0;
    }

    //update booking status
    public boolean updateBookingStatus(int bookingId, String status, String approvedBy){
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(BOOKING_STATUS, status);
        cv.put(BOOKING_APPROVED_BY, approvedBy);

        int rowsAffected = db.update(TABLE_BOOKINGS, cv, BOOKING_ID + " = ?", new String[]{String.valueOf(bookingId)});
        return rowsAffected > 0;
    }


    //ROOMS METHODS
     public void addDefaultRooms(SQLiteDatabase db){
            insertRoom(db, "Room 100", "Seminar", 150);
            insertRoom(db, "Room 101", "Seminar", 120);
            insertRoom(db, "Room 102", "Meeting", 20);
            insertRoom(db, "Room 103", "Meeting", 15);
            insertRoom(db, "Room 104", "Meeting", 15);
            insertRoom(db, "Room 105", "Meeting", 10);
            insertRoom(db, "Room 106","Meeting", 10);
        }
        public void insertRoom(SQLiteDatabase db, String name, String type, int capacity){
            ContentValues cv = new ContentValues();
            cv.put(ROOM_NAME, name);
            cv.put(ROOM_TYPE, type);
            cv.put(ROOM_CAPACITY, capacity);
            db.insert(TABLE_ROOMS, null, cv);
        }
    public List<Room> getAllRooms() {
        String query = "SELECT * FROM " + TABLE_ROOMS;
        String[] args = null;
        List<Room> rooms = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query, args);

        if (cursor.moveToFirst()) {
            do {
                rooms.add(new Room(
                        cursor.getInt(cursor.getColumnIndexOrThrow(ROOM_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(ROOM_NAME)),
                        cursor.getString(cursor.getColumnIndexOrThrow(ROOM_TYPE)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(ROOM_CAPACITY))
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return rooms;
    }

    public List<Room> getAvailableRooms(long startTime, long endTime) {
        List<Room> availableRooms = new ArrayList<>();
        for (Room room : getAllRooms()) {
            if (!overlappingBooking(room.getId(), startTime, endTime, -1)){
                availableRooms.add(room);
            }
        }
        return availableRooms;
    }

}

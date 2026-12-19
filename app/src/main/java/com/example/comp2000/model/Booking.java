package com.example.comp2000.model;

public class Booking {
    private int roomId;
    private String bookingOwner;
    private String dateBooked;
    private String dateOfBooking;
    private String status;
    private String approvedBy;

    public Booking(int roomId, String name, int capacity, String type, String bookingOwner, String dateBooked, String dateOfBooking, String status, String approvedBy) {
        this.roomId = roomId;
        this.bookingOwner = bookingOwner;
        this.dateBooked = dateBooked;
        this.dateOfBooking = dateOfBooking;
        this.status = status;
        this.approvedBy = approvedBy;
    }

    public int getRoomId() {
        return roomId;
    }

    public void setRoomId(int roomId) {
        this.roomId = roomId;
    }

    public String getBookingOwner() {
        return bookingOwner;
    }

    public void setBookingOwner(String bookingOwner) {
        this.bookingOwner = bookingOwner;
    }

    public String getDateBooked() {
        return dateBooked;
    }

    public void setDateBooked(String dateBooked) {
        this.dateBooked = dateBooked;
    }

    public String getDateOfBooking() {
        return dateOfBooking;
    }

    public void setDateOfBooking(String dateOfBooking) {
        this.dateOfBooking = dateOfBooking;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getApprovedBy() {
        return approvedBy;
    }

    public void setApprovedBy(String approvedBy) {
        this.approvedBy = approvedBy;
    }
}

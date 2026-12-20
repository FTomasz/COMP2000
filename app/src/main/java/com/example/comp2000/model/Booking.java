package com.example.comp2000.model;

public class Booking {
    private int roomId;
    private String bookingOwner;
    private String dateBooked;
    private String dateTimeOfBooking;
    private String status;
    private String approvedBy;

    public Booking(int roomId, String bookingOwner, String dateBooked, String dateTimeOfBooking, String status, String approvedBy) {
        this.roomId = roomId;
        this.bookingOwner = bookingOwner;
        this.dateBooked = dateBooked;
        this.dateTimeOfBooking = dateTimeOfBooking;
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

    public String getDateTimeOfBooking() {
        return dateTimeOfBooking;
    }

    public void setDateTimeOfBooking(String dateTimeOfBooking) {
        this.dateTimeOfBooking = dateTimeOfBooking;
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

package com.example.comp2000.model;

public class Booking {
    private int roomId;
    private String owner;
    private String booked_by;
    private int start_time;
    private int end_time;
    private int attendees;
    private String created_at;
    private String status;
    private String approved_by;

    public Booking(int roomId, String owner, String bookedBy, int startTime, int endTime, int attendees, String created_at, String status, String approved_by) {
        this.roomId = roomId;
        this.owner = owner;
        this.booked_by = bookedBy;
        this.start_time = startTime;
        this.end_time = endTime;
        this.attendees = attendees;
        this.created_at = created_at;
        this.status = status;
        this.approved_by = approved_by;
    }

    public int getRoomId() {
        return roomId;
    }

    public void setRoomId(int roomId) {
        this.roomId = roomId;
    }

    public String getOwner() {
        return owner;
    }

    public void setOwner(String owner) {
        this.owner = owner;
    }

    public String getCreated_at() {
        return created_at;
    }

    public void setCreated_at(String dateBooked) {
        this.created_at = created_at;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getApproved_by() {
        return approved_by;
    }

    public void setApproved_by(String approved_by) {
        this.approved_by = approved_by;
    }

    public String getBooked_by() {
        return booked_by;
    }

    public void setBooked_by(String booked_by) {
        this.booked_by = booked_by;
    }

    public int getAttendees() {
        return attendees;
    }

    public void setAttendees(int attendees) {
        this.attendees = attendees;
    }

    public int getEnd_time() {
        return end_time;
    }

    public void setEnd_time(int end_time) {
        this.end_time = end_time;
    }

    public int getStart_time() {
        return start_time;
    }

    public void setStart_time(int start_time) {
        this.start_time = start_time;
    }
}

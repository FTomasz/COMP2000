package com.example.comp2000.model;

import java.io.Serializable;

public class Booking implements Serializable {
    private int id;
    private int roomId;
    private String owner;
    private String booked_by;
    private long start_time;
    private long end_time;
    private int attendees;
    private long created_at;
    private String status;
    private String approved_by;

    public Booking(int id, int roomId, String owner, String bookedBy, long startTime, long endTime, int attendees, long created_at, String status, String approved_by) {
        this.id = id;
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

    public long getCreated_at() {
        return created_at;
    }

    public void setCreated_at(long created_at) {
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

    public long getEnd_time() {
        return end_time;
    }

    public void setEnd_time(long end_time) {
        this.end_time = end_time;
    }

    public long getStart_time() {
        return start_time;
    }

    public void setStart_time(long start_time) {
        this.start_time = start_time;
    }

    public int getId() {return id;}

    public void setId(int id) {this.id = id;}
}

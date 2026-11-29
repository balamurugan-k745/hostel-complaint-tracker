package com.hostel.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Complaint {
    private String ticketNo;
    private String rollNo;
    private String studentName;
    private String roomNo;
    private String category;
    private String description;
    private String status;
    private LocalDate raisedOn;
    private LocalDate closedOn;

    public Complaint() {
    }

    public String getTicketNo() {
        return ticketNo;
    }

    public void setTicketNo(String ticketNo) {
        this.ticketNo = ticketNo;
    }

    public String getRollNo() {
        return rollNo;
    }

    public void setRollNo(String rollNo) {
        this.rollNo = rollNo;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getRoomNo() {
        return roomNo;
    }

    public void setRoomNo(String roomNo) {
        this.roomNo = roomNo;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDate getRaisedOn() {
        return raisedOn;
    }

    public void setRaisedOn(LocalDate raisedOn) {
        this.raisedOn = raisedOn;
    }

    public LocalDate getClosedOn() {
        return closedOn;
    }

    public void setClosedOn(LocalDate closedOn) {
        this.closedOn = closedOn;
    }

    public boolean isClosed() {
        return "Closed".equals(status);
    }

    public long getDaysOpen() {
        if (raisedOn == null) {
            return 0;
        }
        LocalDate end = (closedOn != null) ? closedOn : LocalDate.now();
        long days = ChronoUnit.DAYS.between(raisedOn, end);
        return Math.max(days, 0);
    }

    public boolean isOverdue() {
        return "Open".equals(status) && getDaysOpen() > 3;
    }
}

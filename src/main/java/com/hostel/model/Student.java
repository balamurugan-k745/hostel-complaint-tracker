package com.hostel.model;

public class Student {
    private String rollNo;
    private String name;
    private String roomNo;
    private String mobile;

    public Student() {
    }

    public Student(String rollNo, String name, String roomNo, String mobile) {
        this.rollNo = rollNo;
        this.name = name;
        this.roomNo = roomNo;
        this.mobile = mobile;
    }

    public String getRollNo() {
        return rollNo;
    }

    public void setRollNo(String rollNo) {
        this.rollNo = rollNo;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRoomNo() {
        return roomNo;
    }

    public void setRoomNo(String roomNo) {
        this.roomNo = roomNo;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }
}

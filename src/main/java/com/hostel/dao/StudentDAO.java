package com.hostel.dao;

import com.hostel.model.Student;
import com.hostel.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {

    public boolean existsByRollNo(String rollNo) throws SQLException {
        String sql = "SELECT 1 FROM students WHERE roll_no = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rollNo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public Student findByRollNo(String rollNo) throws SQLException {
        String sql = "SELECT roll_no, name, room_no, mobile FROM students WHERE roll_no = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rollNo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public Student findByRollNoAndMobile(String rollNo, String mobile) throws SQLException {
        String sql = "SELECT roll_no, name, room_no, mobile FROM students WHERE roll_no = ? AND mobile = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rollNo);
            ps.setString(2, mobile);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public void addStudent(Student student) throws SQLException {
        String sql = "INSERT INTO students (roll_no, name, room_no, mobile) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, student.getRollNo());
            ps.setString(2, student.getName());
            ps.setString(3, student.getRoomNo());
            ps.setString(4, student.getMobile());
            ps.executeUpdate();
        }
    }

    public List<Student> findAllStudents() throws SQLException {
        String sql = "SELECT roll_no, name, room_no, mobile FROM students ORDER BY roll_no ASC";
        List<Student> students = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                students.add(mapRow(rs));
            }
        }
        return students;
    }

    private Student mapRow(ResultSet rs) throws SQLException {
        Student student = new Student();
        student.setRollNo(rs.getString("roll_no"));
        student.setName(rs.getString("name"));
        student.setRoomNo(rs.getString("room_no"));
        student.setMobile(rs.getString("mobile"));
        return student;
    }
}

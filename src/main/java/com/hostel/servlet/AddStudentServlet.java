package com.hostel.servlet;

import com.hostel.dao.StudentDAO;
import com.hostel.model.Student;
import com.hostel.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/students/add")
public class AddStudentServlet extends HttpServlet {

    private final StudentDAO studentDAO = new StudentDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        loadStudentsAndForward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String rollNo = ValidationUtil.trim(request.getParameter("rollNo")).toUpperCase();
        String name = ValidationUtil.trim(request.getParameter("name"));
        String roomNo = ValidationUtil.trim(request.getParameter("roomNo")).toUpperCase();
        String mobile = ValidationUtil.trim(request.getParameter("mobile"));

        request.setAttribute("rollNo", rollNo);
        request.setAttribute("name", name);
        request.setAttribute("roomNo", roomNo);
        request.setAttribute("mobile", mobile);

        String error = validateInput(rollNo, name, roomNo, mobile);
        if (error != null) {
            request.setAttribute("error", error);
            loadStudentsAndForward(request, response);
            return;
        }

        try {
            if (studentDAO.existsByRollNo(rollNo)) {
                request.setAttribute("error", "Roll number " + rollNo + " is already registered.");
                loadStudentsAndForward(request, response);
                return;
            }

            Student student = new Student(rollNo, name, roomNo, mobile);
            studentDAO.addStudent(student);

            request.getSession().setAttribute("flashSuccess",
                    "Student " + rollNo + " (" + name + ") added successfully.");
            response.sendRedirect(request.getContextPath() + "/students/add");
        } catch (SQLException e) {
            request.setAttribute("error", "Unable to save student: " + e.getMessage());
            loadStudentsAndForward(request, response);
        }
    }

    private String validateInput(String rollNo, String name, String roomNo, String mobile) {
        if (!ValidationUtil.isValidRollNo(rollNo)) {
            return "Roll number must be 2 to 20 characters (letters, numbers, - or _).";
        }
        if (ValidationUtil.isBlank(name) || name.length() > 100) {
            return "Student name is required (max 100 characters).";
        }
        if (!ValidationUtil.isValidRoomNo(roomNo)) {
            return "Room number is required (max 20 characters).";
        }
        if (!ValidationUtil.isValidMobile(mobile)) {
            return "Mobile number must be exactly 10 digits.";
        }
        return null;
    }

    private void loadStudentsAndForward(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            List<Student> students = studentDAO.findAllStudents();
            request.setAttribute("students", students);
        } catch (SQLException e) {
            request.setAttribute("error", "Could not load student list: " + e.getMessage());
        }
        request.getRequestDispatcher("/WEB-INF/jsp/add-student.jsp").forward(request, response);
    }
}

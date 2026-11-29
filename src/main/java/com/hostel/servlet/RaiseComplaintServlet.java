package com.hostel.servlet;

import com.hostel.dao.ComplaintDAO;
import com.hostel.dao.StudentDAO;
import com.hostel.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/complaints/raise")
public class RaiseComplaintServlet extends HttpServlet {

    private final StudentDAO studentDAO = new StudentDAO();
    private final ComplaintDAO complaintDAO = new ComplaintDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        String role = (String) session.getAttribute("userRole");
        if ("STUDENT".equals(role)) {
            request.setAttribute("rollNo", session.getAttribute("studentRollNo"));
        }
        request.setAttribute("categories", ValidationUtil.CATEGORIES);
        request.getRequestDispatcher("/WEB-INF/jsp/raise-complaint.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        String role = (String) session.getAttribute("userRole");
        String rollNo = "STUDENT".equals(role)
                ? (String) session.getAttribute("studentRollNo")
                : ValidationUtil.trim(request.getParameter("rollNo")).toUpperCase();

        String category = ValidationUtil.trim(request.getParameter("category"));
        String description = ValidationUtil.trim(request.getParameter("description"));

        request.setAttribute("rollNo", rollNo);
        request.setAttribute("category", category);
        request.setAttribute("description", description);
        request.setAttribute("categories", ValidationUtil.CATEGORIES);

        String error = validateInput(rollNo, category, description);
        if (error != null) {
            request.setAttribute("error", error);
            request.getRequestDispatcher("/WEB-INF/jsp/raise-complaint.jsp").forward(request, response);
            return;
        }

        try {
            if (!studentDAO.existsByRollNo(rollNo)) {
                request.setAttribute("error",
                        "Roll number '" + rollNo + "' does not exist. Register the student first.");
                request.getRequestDispatcher("/WEB-INF/jsp/raise-complaint.jsp").forward(request, response);
                return;
            }

            String ticketNo = complaintDAO.createComplaint(rollNo, category, description);
            session.setAttribute("flashSuccess",
                    "Complaint submitted successfully. Generated Ticket No: " + ticketNo);
            response.sendRedirect(request.getContextPath() + "/complaints");
        } catch (SQLException e) {
            request.setAttribute("error", "Unable to submit complaint: " + e.getMessage());
            request.getRequestDispatcher("/WEB-INF/jsp/raise-complaint.jsp").forward(request, response);
        }
    }

    private String validateInput(String rollNo, String category, String description) {
        if (ValidationUtil.isBlank(rollNo)) {
            return "Roll number is required.";
        }
        if (!ValidationUtil.isValidCategory(category)) {
            return "Please choose a valid category (Electrical, Water, Cleaning, or Other).";
        }
        if (!ValidationUtil.isValidDescription(description)) {
            return "Description is required and must be at least 10 characters long.";
        }
        return null;
    }
}

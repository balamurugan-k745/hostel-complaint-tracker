package com.hostel.servlet;

import com.hostel.dao.ComplaintDAO;
import com.hostel.model.Complaint;
import com.hostel.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/complaints")
public class ComplaintListServlet extends HttpServlet {

    private final ComplaintDAO complaintDAO = new ComplaintDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        String role = (String) session.getAttribute("userRole");
        String rollNoFilter = "STUDENT".equals(role)
                ? (String) session.getAttribute("studentRollNo")
                : null;

        String selectedStatus = ValidationUtil.trim(request.getParameter("status"));
        if (!ValidationUtil.isValidStatus(selectedStatus)) {
            selectedStatus = "All";
        }

        try {
            List<Complaint> complaints = complaintDAO.findComplaints(selectedStatus, rollNoFilter);
            request.setAttribute("complaints", complaints);
            request.setAttribute("selectedStatus", selectedStatus);
            request.setAttribute("statuses", ValidationUtil.STATUSES);
        } catch (SQLException e) {
            request.setAttribute("error", "Unable to load complaints: " + e.getMessage());
        }

        request.getRequestDispatcher("/WEB-INF/jsp/complaints.jsp").forward(request, response);
    }
}

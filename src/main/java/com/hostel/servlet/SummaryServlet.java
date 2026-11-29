package com.hostel.servlet;

import com.hostel.dao.ComplaintDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

@WebServlet("/summary")
public class SummaryServlet extends HttpServlet {

    private final ComplaintDAO complaintDAO = new ComplaintDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        String role = (String) session.getAttribute("userRole");
        String rollNoFilter = "STUDENT".equals(role)
                ? (String) session.getAttribute("studentRollNo")
                : null;

        try {
            Map<String, Integer> statusCounts = complaintDAO.getStatusCounts(rollNoFilter);
            Map<String, Integer> categoryCounts = complaintDAO.getCategoryCounts(rollNoFilter);

            request.setAttribute("statusCounts", statusCounts);
            request.setAttribute("categoryCounts", categoryCounts);
        } catch (SQLException e) {
            request.setAttribute("error", "Unable to load summary counts: " + e.getMessage());
        }

        request.getRequestDispatcher("/WEB-INF/jsp/summary.jsp").forward(request, response);
    }
}

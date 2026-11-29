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
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;

@WebServlet("/complaints/update")
public class UpdateStatusServlet extends HttpServlet {

    private final ComplaintDAO complaintDAO = new ComplaintDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        String ticketNo = ValidationUtil.trim(request.getParameter("ticketNo"));
        String newStatus = ValidationUtil.trim(request.getParameter("status"));
        String currentFilter = ValidationUtil.trim(request.getParameter("currentFilter"));

        String redirectUrl = request.getContextPath() + "/complaints";
        if (ValidationUtil.isValidStatus(currentFilter)) {
            redirectUrl += "?status=" + URLEncoder.encode(currentFilter, StandardCharsets.UTF_8);
        }

        if (ValidationUtil.isBlank(ticketNo) || !ValidationUtil.isValidStatus(newStatus)) {
            session.setAttribute("flashError", "Invalid ticket number or status value.");
            response.sendRedirect(redirectUrl);
            return;
        }

        try {
            Complaint existing = complaintDAO.findByTicketNo(ticketNo);
            if (existing == null) {
                session.setAttribute("flashError", "Ticket " + ticketNo + " was not found.");
                response.sendRedirect(redirectUrl);
                return;
            }

            if (existing.isClosed()) {
                session.setAttribute("flashError",
                        "Ticket " + ticketNo + " is already Closed and cannot be changed.");
                response.sendRedirect(redirectUrl);
                return;
            }

            if (existing.getStatus().equals(newStatus)) {
                session.setAttribute("flashError",
                        "Ticket " + ticketNo + " is already marked as " + newStatus + ".");
                response.sendRedirect(redirectUrl);
                return;
            }

            boolean updated = complaintDAO.updateStatus(ticketNo, newStatus);
            if (updated) {
                String msg = "Ticket " + ticketNo + " updated to " + newStatus + ".";
                if ("Closed".equals(newStatus)) {
                    msg += " Closed date recorded as today.";
                }
                session.setAttribute("flashSuccess", msg);
            } else {
                session.setAttribute("flashError",
                        "Could not update ticket " + ticketNo + ". Closed tickets are locked.");
            }
        } catch (SQLException e) {
            session.setAttribute("flashError", "Database error while updating status: " + e.getMessage());
        }

        response.sendRedirect(redirectUrl);
    }
}

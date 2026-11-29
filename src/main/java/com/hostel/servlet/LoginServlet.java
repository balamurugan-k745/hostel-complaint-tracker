package com.hostel.servlet;

import com.hostel.dao.StudentDAO;
import com.hostel.model.Student;
import com.hostel.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private static final String WARDEN_USERNAME = "warden";
    private static final String WARDEN_PASSWORD = resolveWardenPassword();

    private final StudentDAO studentDAO = new StudentDAO();

    private static String resolveWardenPassword() {
        String envPass = System.getenv("WARDEN_PASSWORD");
        return (envPass != null && !envPass.isBlank()) ? envPass.trim() : "warden123";
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("userRole") != null) {
            response.sendRedirect(request.getContextPath() + "/summary");
            return;
        }
        request.getRequestDispatcher("/WEB-INF/jsp/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String loginType = ValidationUtil.trim(request.getParameter("loginType"));
        request.setAttribute("selectedType", loginType.isEmpty() ? "WARDEN" : loginType);

        if ("STUDENT".equalsIgnoreCase(loginType)) {
            handleStudentLogin(request, response);
        } else {
            handleWardenLogin(request, response);
        }
    }

    private void handleWardenLogin(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String username = ValidationUtil.trim(request.getParameter("username"));
        String password = ValidationUtil.trim(request.getParameter("password"));
        request.setAttribute("username", username);

        if (!WARDEN_USERNAME.equalsIgnoreCase(username) || !WARDEN_PASSWORD.equals(password)) {
            request.setAttribute("error", "Invalid warden username or password.");
            request.getRequestDispatcher("/WEB-INF/jsp/login.jsp").forward(request, response);
            return;
        }

        HttpSession session = request.getSession(true);
        session.setAttribute("userRole", "WARDEN");
        session.setAttribute("userName", "Hostel Warden");
        session.removeAttribute("studentRollNo");

        response.sendRedirect(request.getContextPath() + "/summary");
    }

    private void handleStudentLogin(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String rollNo = ValidationUtil.trim(request.getParameter("rollNo")).toUpperCase();
        String mobile = ValidationUtil.trim(request.getParameter("mobile"));
        request.setAttribute("rollNo", rollNo);

        if (ValidationUtil.isBlank(rollNo) || !ValidationUtil.isValidMobile(mobile)) {
            request.setAttribute("error", "Enter a valid roll number and 10-digit registered mobile number.");
            request.getRequestDispatcher("/WEB-INF/jsp/login.jsp").forward(request, response);
            return;
        }

        try {
            Student student = studentDAO.findByRollNoAndMobile(rollNo, mobile);
            if (student == null) {
                request.setAttribute("error", "No matching student found for that roll number and mobile.");
                request.getRequestDispatcher("/WEB-INF/jsp/login.jsp").forward(request, response);
                return;
            }

            HttpSession session = request.getSession(true);
            session.setAttribute("userRole", "STUDENT");
            session.setAttribute("userName", student.getName());
            session.setAttribute("studentRollNo", student.getRollNo());

            response.sendRedirect(request.getContextPath() + "/complaints");
        } catch (SQLException e) {
            request.setAttribute("error", "Database connection error: " + e.getMessage());
            request.getRequestDispatcher("/WEB-INF/jsp/login.jsp").forward(request, response);
        }
    }
}

<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.hostel.model.Student" %>
<%@ page import="com.hostel.util.HtmlUtil" %>
<%
    request.setAttribute("pageTitle", "Add Student");
    request.setAttribute("activeNav", "students");

    String rollNoVal = (String) request.getAttribute("rollNo");
    String nameVal = (String) request.getAttribute("name");
    String roomNoVal = (String) request.getAttribute("roomNo");
    String mobileVal = (String) request.getAttribute("mobile");
    @SuppressWarnings("unchecked")
    List<Student> students = (List<Student>) request.getAttribute("students");
%>
<%@ include file="header.jspf" %>

<div class="page-header">
    <div>
        <h1>Add Student</h1>
        <p class="subtitle">Register a hostel resident before raising complaints</p>
    </div>
</div>

<div class="card">
    <h2>New Student Details</h2>
    <form method="post" action="<%= request.getContextPath() %>/students/add">
        <div class="form-grid">
            <div class="form-group">
                <label for="rollNo">Roll Number</label>
                <input type="text" id="rollNo" name="rollNo" class="form-control"
                       value="<%= HtmlUtil.esc(rollNoVal) %>" placeholder="e.g. 21CS015">
            </div>
            <div class="form-group">
                <label for="name">Student Name</label>
                <input type="text" id="name" name="name" class="form-control"
                       value="<%= HtmlUtil.esc(nameVal) %>" placeholder="Full name">
            </div>
            <div class="form-group">
                <label for="roomNo">Room Number</label>
                <input type="text" id="roomNo" name="roomNo" class="form-control"
                       value="<%= HtmlUtil.esc(roomNoVal) %>" placeholder="e.g. A-104">
            </div>
            <div class="form-group">
                <label for="mobile">Mobile Number</label>
                <input type="text" id="mobile" name="mobile" class="form-control"
                       value="<%= HtmlUtil.esc(mobileVal) %>" placeholder="10-digit mobile number">
                <span class="hint">Must be exactly 10 digits (validated on server).</span>
            </div>
        </div>
        <button type="submit" class="btn btn-primary">Save Student</button>
    </form>
</div>

<div class="card">
    <h2>Registered Students (<%= students != null ? students.size() : 0 %>)</h2>
    <div class="table-wrap">
        <% if (students == null || students.isEmpty()) { %>
            <div class="empty-state">No students registered yet.</div>
        <% } else { %>
            <table>
                <thead>
                <tr>
                    <th>Roll No</th>
                    <th>Name</th>
                    <th>Room No</th>
                    <th>Mobile</th>
                </tr>
                </thead>
                <tbody>
                <% for (Student s : students) { %>
                    <tr>
                        <td class="ticket-code"><%= HtmlUtil.esc(s.getRollNo()) %></td>
                        <td><%= HtmlUtil.esc(s.getName()) %></td>
                        <td><%= HtmlUtil.esc(s.getRoomNo()) %></td>
                        <td><%= HtmlUtil.esc(s.getMobile()) %></td>
                    </tr>
                <% } %>
                </tbody>
            </table>
        <% } %>
    </div>
</div>

<%@ include file="footer.jspf" %>

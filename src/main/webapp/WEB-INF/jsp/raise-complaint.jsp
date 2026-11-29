<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.hostel.util.HtmlUtil" %>
<%
    request.setAttribute("pageTitle", "Raise Complaint");
    request.setAttribute("activeNav", "raise");

    String role = (String) session.getAttribute("userRole");
    boolean studentSession = "STUDENT".equals(role);

    String rollNoVal = (String) request.getAttribute("rollNo");
    String selectedCat = (String) request.getAttribute("category");
    String descVal = (String) request.getAttribute("description");
    @SuppressWarnings("unchecked")
    List<String> categories = (List<String>) request.getAttribute("categories");
%>
<%@ include file="header.jspf" %>

<div class="page-header">
    <div>
        <h1>Raise Complaint</h1>
        <p class="subtitle">Submit a maintenance issue to generate an automatic ticket number</p>
    </div>
</div>

<div class="card" style="max-width: 680px;">
    <h2>Complaint Details</h2>
    <form method="post" action="<%= request.getContextPath() %>/complaints/raise">
        <div class="form-grid">
            <div class="form-group">
                <label for="rollNo">Student Roll Number</label>
                <input type="text" id="rollNo" name="rollNo" class="form-control"
                       value="<%= HtmlUtil.esc(rollNoVal) %>"
                       placeholder="e.g. 21CS001"
                       <%= studentSession ? "readonly" : "" %>>
                <span class="hint">
                    <%= studentSession ? "Locked to your logged-in roll number." : "Must match a registered student roll number." %>
                </span>
            </div>

            <div class="form-group">
                <label for="category">Category</label>
                <select id="category" name="category" class="form-control">
                    <option value="">-- Select Category --</option>
                    <% if (categories != null) {
                        for (String cat : categories) {
                            boolean selected = cat.equals(selectedCat);
                    %>
                        <option value="<%= HtmlUtil.esc(cat) %>" <%= selected ? "selected" : "" %>>
                            <%= HtmlUtil.esc(cat) %>
                        </option>
                    <%  }
                    } %>
                </select>
            </div>
        </div>

        <div class="form-group">
            <label for="description">Problem Description</label>
            <textarea id="description" name="description" class="form-control"
                      placeholder="Describe the issue clearly (at least 10 characters)..."><%= HtmlUtil.esc(descVal) %></textarea>
            <span class="hint">Minimum 10 characters required.</span>
        </div>

        <div style="display: flex; gap: 10px;">
            <button type="submit" class="btn btn-primary">Submit Complaint</button>
            <a href="<%= request.getContextPath() %>/complaints" class="btn btn-secondary">Cancel</a>
        </div>
    </form>
</div>

<%@ include file="footer.jspf" %>

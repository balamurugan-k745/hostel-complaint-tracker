<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.Map" %>
<%@ page import="com.hostel.util.HtmlUtil" %>
<%
    request.setAttribute("pageTitle", "Summary");
    request.setAttribute("activeNav", "summary");

    @SuppressWarnings("unchecked")
    Map<String, Integer> statusCounts = (Map<String, Integer>) request.getAttribute("statusCounts");
    @SuppressWarnings("unchecked")
    Map<String, Integer> categoryCounts = (Map<String, Integer>) request.getAttribute("categoryCounts");

    int openCount = statusCounts != null ? statusCounts.getOrDefault("Open", 0) : 0;
    int progressCount = statusCounts != null ? statusCounts.getOrDefault("In Progress", 0) : 0;
    int closedCount = statusCounts != null ? statusCounts.getOrDefault("Closed", 0) : 0;
    int totalCount = statusCounts != null ? statusCounts.getOrDefault("Total", 0) : 0;
    int overdueCount = statusCounts != null ? statusCounts.getOrDefault("Overdue", 0) : 0;
%>
<%@ include file="header.jspf" %>

<div class="page-header">
    <div>
        <h1><%= isWarden ? "Complaint Summary" : "My Complaint Summary" %></h1>
        <p class="subtitle">Live ticket counts by status and category</p>
    </div>
    <div style="display: flex; gap: 10px;">
        <a href="<%= ctx %>/complaints" class="btn btn-secondary">View Complaints</a>
        <a href="<%= ctx %>/complaints/raise" class="btn btn-primary">+ Raise Complaint</a>
    </div>
</div>

<div class="stats-grid">
    <div class="stat-card stat-total">
        <div class="stat-label">Total Complaints</div>
        <div class="stat-value"><%= totalCount %></div>
        <div class="stat-note">All recorded tickets</div>
    </div>

    <div class="stat-card stat-open">
        <div class="stat-label">Open</div>
        <div class="stat-value"><%= openCount %></div>
        <div class="stat-note <%= overdueCount > 0 ? "danger" : "" %>">
            <%= overdueCount > 0 ? overdueCount + " open for more than 3 days" : "No overdue tickets" %>
        </div>
    </div>

    <div class="stat-card stat-progress">
        <div class="stat-label">In Progress</div>
        <div class="stat-value"><%= progressCount %></div>
        <div class="stat-note">Currently being attended</div>
    </div>

    <div class="stat-card stat-closed">
        <div class="stat-label">Closed</div>
        <div class="stat-value"><%= closedCount %></div>
        <div class="stat-note">Resolved and locked</div>
    </div>
</div>

<div class="card">
    <h2>Complaints by Category</h2>
    <div class="table-wrap">
        <table>
            <thead>
            <tr>
                <th>Category</th>
                <th style="width: 120px;">Count</th>
                <th style="width: 45%;">Share</th>
            </tr>
            </thead>
            <tbody>
            <% if (categoryCounts != null) {
                for (Map.Entry<String, Integer> entry : categoryCounts.entrySet()) {
                    int cnt = entry.getValue();
                    int pct = (totalCount > 0) ? (int) Math.round((cnt * 100.0) / totalCount) : 0;
            %>
                <tr>
                    <td><strong><%= HtmlUtil.esc(entry.getKey()) %></strong></td>
                    <td><%= cnt %></td>
                    <td>
                        <div style="display: flex; align-items: center; gap: 10px;">
                            <div class="bar-track">
                                <div class="bar-fill" style="width: <%= pct %>%;"></div>
                            </div>
                            <span class="subtitle" style="min-width: 38px;"><%= pct %>%</span>
                        </div>
                    </td>
                </tr>
            <%  }
            } %>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="footer.jspf" %>

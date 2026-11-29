<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.hostel.model.Complaint" %>
<%@ page import="com.hostel.util.HtmlUtil" %>
<%
    request.setAttribute("pageTitle", "Complaint List");
    request.setAttribute("activeNav", "complaints");

    @SuppressWarnings("unchecked")
    List<Complaint> complaints = (List<Complaint>) request.getAttribute("complaints");
    @SuppressWarnings("unchecked")
    List<String> statuses = (List<String>) request.getAttribute("statuses");
    String selectedStatus = (String) request.getAttribute("selectedStatus");
    if (selectedStatus == null) {
        selectedStatus = "All";
    }
%>
<%@ include file="header.jspf" %>

<div class="page-header">
    <div>
        <h1><%= isWarden ? "All Hostel Complaints" : "My Complaints" %></h1>
        <p class="subtitle">
            Rows highlighted in red have been in <strong>Open</strong> status for more than 3 days.
        </p>
    </div>
    <a href="<%= ctx %>/complaints/raise" class="btn btn-primary">+ Raise Complaint</a>
</div>

<div class="card">
    <div class="filter-bar">
        <div class="filter-tabs">
            <a href="<%= ctx %>/complaints?status=All"
               class="filter-tab <%= "All".equals(selectedStatus) ? "active" : "" %>">All</a>
            <% if (statuses != null) {
                for (String st : statuses) { %>
                    <a href="<%= ctx %>/complaints?status=<%= HtmlUtil.esc(st).replace(" ", "%20") %>"
                       class="filter-tab <%= st.equals(selectedStatus) ? "active" : "" %>">
                        <%= HtmlUtil.esc(st) %>
                    </a>
            <%  }
            } %>
        </div>
        <span class="subtitle">Showing <%= complaints != null ? complaints.size() : 0 %> ticket(s)</span>
    </div>

    <div class="table-wrap">
        <% if (complaints == null || complaints.isEmpty()) { %>
            <div class="empty-state">No complaints found for the selected filter.</div>
        <% } else { %>
            <table>
                <thead>
                <tr>
                    <th>Ticket No</th>
                    <th>Student</th>
                    <th>Category</th>
                    <th>Description</th>
                    <th>Status</th>
                    <th>Raised On</th>
                    <th>Closed On</th>
                    <% if (isWarden) { %>
                        <th>Update Status</th>
                    <% } %>
                </tr>
                </thead>
                <tbody>
                <% for (Complaint c : complaints) {
                    String badgeClass = "badge-open";
                    if ("In Progress".equals(c.getStatus())) {
                        badgeClass = "badge-progress";
                    } else if ("Closed".equals(c.getStatus())) {
                        badgeClass = "badge-closed";
                    }
                %>
                    <tr class="<%= c.isOverdue() ? "overdue-row" : "" %>">
                        <td>
                            <span class="ticket-code"><%= HtmlUtil.esc(c.getTicketNo()) %></span>
                            <% if (c.isOverdue()) { %>
                                <span class="overdue-text">Open <%= c.getDaysOpen() %> days</span>
                            <% } %>
                        </td>
                        <td>
                            <strong><%= HtmlUtil.esc(c.getRollNo()) %></strong>
                            <span class="sub-meta">
                                <%= HtmlUtil.esc(c.getStudentName()) %> &middot; Room <%= HtmlUtil.esc(c.getRoomNo()) %>
                            </span>
                        </td>
                        <td><%= HtmlUtil.esc(c.getCategory()) %></td>
                        <td style="max-width: 300px;"><%= HtmlUtil.esc(c.getDescription()) %></td>
                        <td>
                            <span class="badge <%= badgeClass %>"><%= HtmlUtil.esc(c.getStatus()) %></span>
                        </td>
                        <td style="white-space: nowrap;"><%= c.getRaisedOn() != null ? c.getRaisedOn() : "-" %></td>
                        <td style="white-space: nowrap;"><%= c.getClosedOn() != null ? c.getClosedOn() : "-" %></td>
                        <% if (isWarden) { %>
                            <td>
                                <% if (c.isClosed()) { %>
                                    <span class="locked-label">Locked (Closed)</span>
                                <% } else { %>
                                    <form method="post" action="<%= ctx %>/complaints/update" class="status-form">
                                        <input type="hidden" name="ticketNo" value="<%= HtmlUtil.esc(c.getTicketNo()) %>">
                                        <input type="hidden" name="currentFilter" value="<%= HtmlUtil.esc(selectedStatus) %>">
                                        <select name="status" class="status-select">
                                            <% if (statuses != null) {
                                                for (String opt : statuses) { %>
                                                    <option value="<%= HtmlUtil.esc(opt) %>"
                                                            <%= opt.equals(c.getStatus()) ? "selected" : "" %>>
                                                        <%= HtmlUtil.esc(opt) %>
                                                    </option>
                                            <%  }
                                            } %>
                                        </select>
                                        <button type="submit" class="btn btn-primary btn-sm">Change</button>
                                    </form>
                                <% } %>
                            </td>
                        <% } %>
                    </tr>
                <% } %>
                </tbody>
            </table>
        <% } %>
    </div>
</div>

<%@ include file="footer.jspf" %>

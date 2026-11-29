package com.hostel.dao;

import com.hostel.model.Complaint;
import com.hostel.util.DBConnection;
import com.hostel.util.ValidationUtil;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ComplaintDAO {

    private static final Object TICKET_LOCK = new Object();

    public String createComplaint(String rollNo, String category, String description) throws SQLException {
        String insertSql = "INSERT INTO complaints (ticket_no, roll_no, category, description, status, raised_on, closed_on) "
                + "VALUES (?, ?, ?, ?, 'Open', ?, NULL)";

        synchronized (TICKET_LOCK) {
            try (Connection conn = DBConnection.getConnection()) {
                String ticketNo = generateNextTicketNo(conn);
                try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                    ps.setString(1, ticketNo);
                    ps.setString(2, rollNo);
                    ps.setString(3, category);
                    ps.setString(4, description);
                    ps.setDate(5, Date.valueOf(LocalDate.now()));
                    ps.executeUpdate();
                }
                return ticketNo;
            }
        }
    }

    private String generateNextTicketNo(Connection conn) throws SQLException {
        String sql = "SELECT ticket_no FROM complaints WHERE ticket_no LIKE 'TKT-%' "
                + "ORDER BY CAST(SUBSTRING(ticket_no, 5) AS UNSIGNED) DESC LIMIT 1";
        int nextNumber = 1;

        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                String lastTicket = rs.getString("ticket_no");
                try {
                    nextNumber = Integer.parseInt(lastTicket.substring(4)) + 1;
                } catch (NumberFormatException ignored) {
                    nextNumber = 1;
                }
            }
        }
        return String.format("TKT-%04d", nextNumber);
    }

    public List<Complaint> findComplaints(String statusFilter, String rollNoFilter) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT c.ticket_no, c.roll_no, s.name AS student_name, s.room_no, "
                        + "c.category, c.description, c.status, c.raised_on, c.closed_on "
                        + "FROM complaints c "
                        + "JOIN students s ON c.roll_no = s.roll_no WHERE 1=1"
        );

        List<String> params = new ArrayList<>();
        if (!ValidationUtil.isBlank(statusFilter) && !"All".equalsIgnoreCase(statusFilter.trim())) {
            sql.append(" AND c.status = ?");
            params.add(statusFilter.trim());
        }
        if (!ValidationUtil.isBlank(rollNoFilter)) {
            sql.append(" AND c.roll_no = ?");
            params.add(rollNoFilter.trim());
        }

        sql.append(" ORDER BY CASE WHEN c.status = 'Open' THEN 1 WHEN c.status = 'In Progress' THEN 2 ELSE 3 END, "
                + "c.raised_on ASC, c.ticket_no DESC");

        List<Complaint> complaints = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setString(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    complaints.add(mapRow(rs));
                }
            }
        }
        return complaints;
    }

    public Complaint findByTicketNo(String ticketNo) throws SQLException {
        String sql = "SELECT c.ticket_no, c.roll_no, s.name AS student_name, s.room_no, "
                + "c.category, c.description, c.status, c.raised_on, c.closed_on "
                + "FROM complaints c "
                + "JOIN students s ON c.roll_no = s.roll_no "
                + "WHERE c.ticket_no = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ticketNo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    /**
     * Updates the status of an active complaint. Closed tickets remain locked.
     */
    public boolean updateStatus(String ticketNo, String newStatus) throws SQLException {
        String updateSql = "Closed".equals(newStatus)
                ? "UPDATE complaints SET status = ?, closed_on = ? WHERE ticket_no = ? AND status <> 'Closed'"
                : "UPDATE complaints SET status = ?, closed_on = NULL WHERE ticket_no = ? AND status <> 'Closed'";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(updateSql)) {
            ps.setString(1, newStatus);
            if ("Closed".equals(newStatus)) {
                ps.setDate(2, Date.valueOf(LocalDate.now()));
                ps.setString(3, ticketNo);
            } else {
                ps.setString(2, ticketNo);
            }
            return ps.executeUpdate() > 0;
        }
    }

    public Map<String, Integer> getStatusCounts(String rollNoFilter) throws SQLException {
        Map<String, Integer> counts = new LinkedHashMap<>();
        counts.put("Open", 0);
        counts.put("In Progress", 0);
        counts.put("Closed", 0);
        counts.put("Total", 0);
        counts.put("Overdue", 0);

        StringBuilder sql = new StringBuilder(
                "SELECT status, COUNT(*) AS cnt, "
                        + "SUM(CASE WHEN status = 'Open' AND DATEDIFF(CURDATE(), raised_on) > 3 THEN 1 ELSE 0 END) AS overdue_cnt "
                        + "FROM complaints WHERE 1=1"
        );
        if (!ValidationUtil.isBlank(rollNoFilter)) {
            sql.append(" AND roll_no = ?");
        }
        sql.append(" GROUP BY status");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            if (!ValidationUtil.isBlank(rollNoFilter)) {
                ps.setString(1, rollNoFilter.trim());
            }
            int total = 0;
            int overdue = 0;
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String status = rs.getString("status");
                    int count = rs.getInt("cnt");
                    int statusOverdue = rs.getInt("overdue_cnt");
                    if (counts.containsKey(status)) {
                        counts.put(status, count);
                    }
                    total += count;
                    overdue += statusOverdue;
                }
            }
            counts.put("Total", total);
            counts.put("Overdue", overdue);
        }
        return counts;
    }

    public Map<String, Integer> getCategoryCounts(String rollNoFilter) throws SQLException {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (String category : ValidationUtil.CATEGORIES) {
            counts.put(category, 0);
        }

        StringBuilder sql = new StringBuilder("SELECT category, COUNT(*) AS cnt FROM complaints WHERE 1=1");
        if (!ValidationUtil.isBlank(rollNoFilter)) {
            sql.append(" AND roll_no = ?");
        }
        sql.append(" GROUP BY category");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            if (!ValidationUtil.isBlank(rollNoFilter)) {
                ps.setString(1, rollNoFilter.trim());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String category = rs.getString("category");
                    int count = rs.getInt("cnt");
                    counts.put(category, count);
                }
            }
        }
        return counts;
    }

    private Complaint mapRow(ResultSet rs) throws SQLException {
        Complaint complaint = new Complaint();
        complaint.setTicketNo(rs.getString("ticket_no"));
        complaint.setRollNo(rs.getString("roll_no"));
        complaint.setStudentName(rs.getString("student_name"));
        complaint.setRoomNo(rs.getString("room_no"));
        complaint.setCategory(rs.getString("category"));
        complaint.setDescription(rs.getString("description"));
        complaint.setStatus(rs.getString("status"));

        Date raised = rs.getDate("raised_on");
        if (raised != null) {
            complaint.setRaisedOn(raised.toLocalDate());
        }
        Date closed = rs.getDate("closed_on");
        if (closed != null) {
            complaint.setClosedOn(closed.toLocalDate());
        }
        return complaint;
    }
}

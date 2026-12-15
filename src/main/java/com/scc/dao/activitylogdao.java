package com.scc.dao;

import com.scc.model.activitylog;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class activitylogdao {

    public static void logActivity(int userId, String action, String details) {
        String sql = "INSERT INTO Activity_Logs (user_id, action, details) VALUES (?, ?, ?)";
        try (Connection conn = databaseconnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            if (userId > 0) {
                pstmt.setInt(1, userId);
            } else {
                pstmt.setNull(1, Types.INTEGER);
            }
            pstmt.setString(2, action);
            pstmt.setString(3, details);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Failed to log activity: " + e.getMessage());
        }
    }

    public List<activitylog> getAllLogs() {
        List<activitylog> logs = new ArrayList<>();
        String sql = "SELECT * FROM Activity_Logs ORDER BY log_id DESC";
        try (Connection conn = databaseconnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                activitylog log = new activitylog();
                log.setLogId(rs.getInt("log_id"));
                log.setUserId(rs.getInt("user_id"));
                log.setAction(rs.getString("action"));
                log.setDetails(rs.getString("details"));
                log.setLogTimestamp(rs.getString("log_timestamp"));
                logs.add(log);
            }
        } catch (SQLException e) {
            System.err.println("Error fetching logs: " + e.getMessage());
        }
        return logs;
    }

    public boolean deleteOldLogs(int logId) {
        String sql = "DELETE FROM Activity_Logs WHERE log_id = ?";
        try (Connection conn = databaseconnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, logId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting log: " + e.getMessage());
            return false;
        }
    }
}
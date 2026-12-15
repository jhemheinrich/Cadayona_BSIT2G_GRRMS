package com.scc.dao;

import com.scc.model.room;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class roomdao {

    public boolean addRoom(room r) {
        String sql = "INSERT INTO Rooms (Room_Number, Room_Type, Room_Price, Room_Status) VALUES (?, ?, ?, ?)";
        try (Connection conn = databaseconnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, r.getRoomNumber());
            pstmt.setString(2, r.getRoomType());
            pstmt.setDouble(3, r.getRoomPrice());
            pstmt.setString(4, r.getRoomStatus());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error adding room: " + e.getMessage());
            return false;
        }
    }

    public List<room> getAllRooms() {
        List<room> list = new ArrayList<>();
        String sql = "SELECT * FROM Rooms ORDER BY Room_Number ASC";
        try (Connection conn = databaseconnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new room(
                        rs.getInt("Room_ID"),
                        rs.getString("Room_Number"),
                        rs.getString("Room_Type"),
                        rs.getDouble("Room_Price"),
                        rs.getString("Room_Status")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error reading rooms: " + e.getMessage());
        }
        return list;
    }

    public List<room> getAvailableRooms() {
        List<room> list = new ArrayList<>();
        String sql = "SELECT * FROM Rooms WHERE Room_Status = 'Available' ORDER BY Room_Number ASC";
        try (Connection conn = databaseconnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new room(
                        rs.getInt("Room_ID"),
                        rs.getString("Room_Number"),
                        rs.getString("Room_Type"),
                        rs.getDouble("Room_Price"),
                        rs.getString("Room_Status")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error reading available rooms: " + e.getMessage());
        }
        return list;
    }

    public boolean updateRoom(room r) {
        String sql = "UPDATE Rooms SET Room_Number = ?, Room_Type = ?, Room_Price = ?, Room_Status = ? WHERE Room_ID = ?";
        try (Connection conn = databaseconnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, r.getRoomNumber());
            pstmt.setString(2, r.getRoomType());
            pstmt.setDouble(3, r.getRoomPrice());
            pstmt.setString(4, r.getRoomStatus());
            pstmt.setInt(5, r.getRoomId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating room: " + e.getMessage());
            return false;
        }
    }

    public void updateRoomStatus(int roomId, String status) {
        String sql = "UPDATE Rooms SET Room_Status = ? WHERE Room_ID = ?";
        try (Connection conn = databaseconnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            pstmt.setInt(2, roomId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error updating room status: " + e.getMessage());
        }
    }

    public boolean deleteRoom(int roomId) {
        String sql = "DELETE FROM Rooms WHERE Room_ID = ?";
        try (Connection conn = databaseconnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, roomId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting room: " + e.getMessage());
            return false;
        }
    }
}
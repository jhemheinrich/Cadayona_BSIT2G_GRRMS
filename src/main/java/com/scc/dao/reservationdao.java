package com.scc.dao;

import com.scc.model.reservation;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class reservationdao {
    private final roomdao roomDao = new roomdao();

    public boolean createReservation(reservation res) {
        String sql = "INSERT INTO Reservations (Customer_ID, Room_ID, Check_In_Date, Check_Out_Date, Reservation_Status) VALUES (?, ?, ?, ?, 'Confirmed')";
        try (Connection conn = databaseconnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, res.getCustomerId());
            pstmt.setInt(2, res.getRoomId());
            pstmt.setString(3, res.getCheckInDate());
            pstmt.setString(4, res.getCheckOutDate());
            if (pstmt.executeUpdate() > 0) {
                roomDao.updateRoomStatus(res.getRoomId(), "Occupied");
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error creating reservation: " + e.getMessage());
        }
        return false;
    }

    public List<reservation> getAllReservations(String searchKeyword) {
        List<reservation> list = new ArrayList<>();
        String sql = "SELECT r.*, c.Customer_Name, rm.Room_Number " +
                "FROM Reservations r " +
                "JOIN Customer c ON r.Customer_ID = c.Customer_ID " +
                "JOIN Rooms rm ON r.Room_ID = rm.Room_ID " +
                "WHERE c.Customer_Name LIKE ? OR rm.Room_Number LIKE ? OR CAST(r.Reservation_ID AS TEXT) LIKE ? " +
                "ORDER BY r.Reservation_ID DESC";
        try (Connection conn = databaseconnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            String query = "%" + searchKeyword + "%";
            pstmt.setString(1, query);
            pstmt.setString(2, query);
            pstmt.setString(3, query);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                reservation res = new reservation(
                        rs.getInt("Reservation_ID"),
                        rs.getInt("Customer_ID"),
                        rs.getInt("Room_ID"),
                        rs.getString("Check_In_Date"),
                        rs.getString("Check_Out_Date"),
                        rs.getString("Reservation_Status")
                );
                res.setCustomerName(rs.getString("Customer_Name"));
                res.setRoomNumber(rs.getString("Room_Number"));
                list.add(res);
            }
        } catch (SQLException e) {
            System.err.println("Error fetching reservations: " + e.getMessage());
        }
        return list;
    }

    public boolean updateReservation(int resId, int newRoomId, String checkIn, String checkOut, String status) {
        String sql = "UPDATE Reservations SET Room_ID = ?, Check_In_Date = ?, Check_Out_Date = ?, Reservation_Status = ? WHERE Reservation_ID = ?";
        try (Connection conn = databaseconnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, newRoomId);
            pstmt.setString(2, checkIn);
            pstmt.setString(3, checkOut);
            pstmt.setString(4, status);
            pstmt.setInt(5, resId);
            if (pstmt.executeUpdate() > 0) {
                if ("Cancelled".equalsIgnoreCase(status) || "Completed".equalsIgnoreCase(status)) {
                    roomDao.updateRoomStatus(newRoomId, "Available");
                } else {
                    roomDao.updateRoomStatus(newRoomId, "Occupied");
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error updating reservation: " + e.getMessage());
        }
        return false;
    }

    public boolean deleteCancelledReservation(int resId) {
        String sql = "DELETE FROM Reservations WHERE Reservation_ID = ? AND Reservation_Status = 'Cancelled'";
        try (Connection conn = databaseconnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, resId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting cancelled reservation: " + e.getMessage());
            return false;
        }
    }
}
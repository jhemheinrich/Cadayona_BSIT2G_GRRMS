package com.scc.dao;

import com.scc.model.user;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class userdao {

    public boolean registerUser(String username, String plainPassword, String role) {
        String sql = "INSERT INTO User (Username, Password_Hash, Role, Account_Status) VALUES (?, ?, ?, 'Active')";
        try (Connection conn = databaseconnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, securityutil.hashPassword(plainPassword));
            pstmt.setString(3, role);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error registering user: " + e.getMessage());
            return false;
        }
    }

    public user login(String username, String plainPassword) {
        String sql = "SELECT * FROM User WHERE Username = ? AND Password_Hash = ? AND Account_Status = 'Active'";
        try (Connection conn = databaseconnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, securityutil.hashPassword(plainPassword));
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return new user(
                        rs.getInt("User_ID"),
                        rs.getString("Username"),
                        rs.getString("Password_Hash"),
                        rs.getString("Role"),
                        rs.getString("Account_Status")
                );
            }
        } catch (SQLException e) {
            System.err.println("Login error: " + e.getMessage());
        }
        return null;
    }

    public List<user> getAllUsers() {
        List<user> list = new ArrayList<>();
        String sql = "SELECT * FROM User ORDER BY User_ID ASC";
        try (Connection conn = databaseconnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new user(
                        rs.getInt("User_ID"),
                        rs.getString("Username"),
                        rs.getString("Password_Hash"),
                        rs.getString("Role"),
                        rs.getString("Account_Status")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error reading users: " + e.getMessage());
        }
        return list;
    }

    public boolean updateUser(int userId, String role, String status) {
        String sql = "UPDATE User SET Role = ?, Account_Status = ? WHERE User_ID = ?";
        try (Connection conn = databaseconnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, role);
            pstmt.setString(2, status);
            pstmt.setInt(3, userId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating user: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteUser(int userId) {
        String sql = "DELETE FROM User WHERE User_ID = ?";
        try (Connection conn = databaseconnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting user: " + e.getMessage());
            return false;
        }
    }
}
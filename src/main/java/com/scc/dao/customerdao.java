package com.scc.dao;

import com.scc.model.customer;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class customerdao {

    public boolean addCustomer(customer c) {
        String sql = "INSERT INTO Customer (Customer_Name, Contact_Number, Email, Address, Account_Status) VALUES (?, ?, ?, ?, 'Active')";
        try (Connection conn = databaseconnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, c.getCustomerName());
            pstmt.setString(2, c.getContactNumber());
            pstmt.setString(3, c.getEmail());
            pstmt.setString(4, c.getAddress());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error adding customer: " + e.getMessage());
            return false;
        }
    }

    public List<customer> getAllCustomers() {
        List<customer> list = new ArrayList<>();
        String sql = "SELECT * FROM Customer ORDER BY Customer_ID ASC";
        try (Connection conn = databaseconnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new customer(
                        rs.getInt("Customer_ID"),
                        rs.getString("Customer_Name"),
                        rs.getString("Contact_Number"),
                        rs.getString("Email"),
                        rs.getString("Address"),
                        rs.getString("Account_Status")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching customers: " + e.getMessage());
        }
        return list;
    }

    public List<customer> searchCustomers(String keyword) {
        List<customer> list = new ArrayList<>();
        String sql = "SELECT * FROM Customer WHERE Customer_Name LIKE ? OR Contact_Number LIKE ? ORDER BY Customer_ID ASC";
        try (Connection conn = databaseconnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, "%" + keyword + "%");
            pstmt.setString(2, "%" + keyword + "%");
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                list.add(new customer(
                        rs.getInt("Customer_ID"),
                        rs.getString("Customer_Name"),
                        rs.getString("Contact_Number"),
                        rs.getString("Email"),
                        rs.getString("Address"),
                        rs.getString("Account_Status")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error searching customers: " + e.getMessage());
        }
        return list;
    }

    public boolean updateCustomer(customer c) {
        String sql = "UPDATE Customer SET Customer_Name = ?, Contact_Number = ?, Email = ?, Address = ?, Account_Status = ? WHERE Customer_ID = ?";
        try (Connection conn = databaseconnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, c.getCustomerName());
            pstmt.setString(2, c.getContactNumber());
            pstmt.setString(3, c.getEmail());
            pstmt.setString(4, c.getAddress());
            pstmt.setString(5, c.getAccountStatus());
            pstmt.setInt(6, c.getCustomerId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating customer: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteInactiveCustomer(int customerId) {
        String sql = "DELETE FROM Customer WHERE Customer_ID = ? AND Account_Status = 'Inactive'";
        try (Connection conn = databaseconnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, customerId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting inactive customer: " + e.getMessage());
            return false;
        }
    }
}
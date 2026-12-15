package com.scc.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class databaseinitializer {

    public static void initialize() {
        try (Connection conn = databaseconnection.getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.executeUpdate("PRAGMA foreign_keys = ON;");

            // TABLE 4: User
            String createUsersTable = "CREATE TABLE IF NOT EXISTS User (" +
                    "User_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "Username TEXT NOT NULL UNIQUE, " +
                    "Password_Hash TEXT NOT NULL, " +
                    "Role TEXT NOT NULL CHECK(Role IN ('Administrator', 'Receptionist', 'Manager')), " +
                    "Account_Status TEXT DEFAULT 'Active' CHECK(Account_Status IN ('Active', 'Inactive'))" +
                    ")";
            stmt.executeUpdate(createUsersTable);

            // TABLE 1: Customer
            String createCustomerTable = "CREATE TABLE IF NOT EXISTS Customer (" +
                    "Customer_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "Customer_Name TEXT NOT NULL, " +
                    "Contact_Number TEXT NOT NULL, " +
                    "Email TEXT, " +
                    "Address TEXT, " +
                    "Account_Status TEXT DEFAULT 'Active' CHECK(Account_Status IN ('Active', 'Inactive'))" +
                    ")";
            stmt.executeUpdate(createCustomerTable);

            // TABLE 2: Rooms
            String createRoomsTable = "CREATE TABLE IF NOT EXISTS Rooms (" +
                    "Room_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "Room_Number TEXT NOT NULL UNIQUE, " +
                    "Room_Type TEXT NOT NULL, " +
                    "Room_Price REAL NOT NULL, " +
                    "Room_Status TEXT DEFAULT 'Available' CHECK(Room_Status IN ('Available', 'Occupied', 'Maintenance'))" +
                    ")";
            stmt.executeUpdate(createRoomsTable);

            // TABLE 3: Reservations
            String createReservationsTable = "CREATE TABLE IF NOT EXISTS Reservations (" +
                    "Reservation_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "Customer_ID INTEGER NOT NULL, " +
                    "Room_ID INTEGER NOT NULL, " +
                    "Check_In_Date TEXT NOT NULL, " +
                    "Check_Out_Date TEXT NOT NULL, " +
                    "Reservation_Status TEXT DEFAULT 'Confirmed' CHECK(Reservation_Status IN ('Confirmed', 'Checked-In', 'Completed', 'Cancelled')), " +
                    "Created_At TEXT DEFAULT (DATETIME('now', 'localtime')), " +
                    "FOREIGN KEY (Customer_ID) REFERENCES Customer(Customer_ID) ON DELETE CASCADE, " +
                    "FOREIGN KEY (Room_ID) REFERENCES Rooms(Room_ID) ON DELETE CASCADE" +
                    ")";
            stmt.executeUpdate(createReservationsTable);

            // TABLE 5: Activity_Logs
            String createLogsTable = "CREATE TABLE IF NOT EXISTS Activity_Logs (" +
                    "log_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "user_id INTEGER, " +
                    "action TEXT NOT NULL, " +
                    "details TEXT, " +
                    "log_timestamp TEXT DEFAULT (DATETIME('now', 'localtime')), " +
                    "FOREIGN KEY (user_id) REFERENCES User(User_ID) ON DELETE SET NULL" +
                    ")";
            stmt.executeUpdate(createLogsTable);

            seedDefaultAdmin(conn);
            seedDefaultRooms(conn);

            System.out.println("[DB] SQLite database (" + databaseconnection.getDbName() + "), tables, and seed data ready.");
        } catch (Exception e) {
            System.err.println("[DB ERROR] Table initialization failed: " + e.getMessage());
        }
    }

    private static void seedDefaultAdmin(Connection conn) throws Exception {
        String checkSql = "SELECT COUNT(*) FROM User WHERE Username = 'admin'";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(checkSql)) {
            if (rs.next() && rs.getInt(1) == 0) {
                String insertSql = "INSERT INTO User (Username, Password_Hash, Role, Account_Status) VALUES (?, ?, ?, ?)";
                try (PreparedStatement pstmt = conn.prepareStatement(insertSql)) {
                    pstmt.setString(1, "admin");
                    pstmt.setString(2, securityutil.hashPassword("admin123"));
                    pstmt.setString(3, "Administrator");
                    pstmt.setString(4, "Active");
                    pstmt.executeUpdate();
                }
            }
        }
    }

    private static void seedDefaultRooms(Connection conn) throws Exception {
        String checkSql = "SELECT COUNT(*) FROM Rooms";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(checkSql)) {
            if (rs.next() && rs.getInt(1) == 0) {
                String insertSql = "INSERT INTO Rooms (Room_Number, Room_Type, Room_Price, Room_Status) VALUES " +
                        "('101', 'Standard Room', 2500.00, 'Available')," +
                        "('102', 'Deluxe Ocean View', 4500.00, 'Available')," +
                        "('201', 'Family Suite', 7000.00, 'Available')," +
                        "('301', 'Presidential Villa', 12000.00, 'Available')";
                stmt.executeUpdate(insertSql);
            }
        }
    }
}
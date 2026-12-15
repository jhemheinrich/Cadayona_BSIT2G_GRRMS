package com.scc.ui;

import com.scc.dao.activitylogdao;
import com.scc.dao.customerdao;
import com.scc.dao.reportdao;
import com.scc.dao.reservationdao;
import com.scc.dao.roomdao;
import com.scc.dao.userdao;
import com.scc.model.activitylog;
import com.scc.model.customer;
import com.scc.model.reservation;
import com.scc.model.room;
import com.scc.model.user;
import java.util.List;
import java.util.Scanner;

public class adminmenu {
    private final user currentUser;
    private final Scanner scanner = new Scanner(System.in);
    private final userdao userDao = new userdao();
    private final roomdao roomDao = new roomdao();
    private final customerdao customerDao = new customerdao();
    private final reservationdao reservationDao = new reservationdao();
    private final reportdao reportDao = new reportdao();
    private final activitylogdao logDao = new activitylogdao();

    public adminmenu(user currentUser) {
        this.currentUser = currentUser;
    }

    public void show() {
        while (true) {
            System.out.println("\n================ ADMINISTRATOR MENU ================");
            System.out.println("1. Manage Users (CRUD)");
            System.out.println("2. Manage Rooms (CRUD)");
            System.out.println("3. Manage Customers (CRUD)");
            System.out.println("4. Manage Reservations (CRUD)");
            System.out.println("5. View & Export Daily Summary Report");
            System.out.println("6. View Activity Logs");
            System.out.println("0. Logout");
            System.out.print("Choice: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    manageUsersCRUD();
                    break;
                case "2":
                    manageRoomsCRUD();
                    break;
                case "3":
                    manageCustomersCRUD();
                    break;
                case "4":
                    manageReservationsCRUD();
                    break;
                case "5":
                    handleReports();
                    break;
                case "6":
                    viewLogs();
                    break;
                case "0":
                    return;
                default:
                    System.out.println("[!] Invalid option.");
                    break;
            }
        }
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("[!] Please enter a valid whole number.");
            }
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                System.out.println("[!] Please enter a valid numeric amount.");
            }
        }
    }

    private void manageUsersCRUD() {
        System.out.println("\n--- USERS CRUD ---");
        System.out.println("1. Create User | 2. Read All Users | 3. Update User Role/Status | 4. Delete User");
        System.out.print("Select: ");

        String choice = scanner.nextLine().trim();
        switch (choice) {
            case "1":
                System.out.print("Username: ");
                String u = scanner.nextLine().trim();
                System.out.print("Password: ");
                String p = scanner.nextLine().trim();
                System.out.print("Role (Administrator/Receptionist/Manager): ");
                String r = scanner.nextLine().trim();
                if (userDao.registerUser(u, p, r)) {
                    activitylogdao.logActivity(currentUser.getUserId(), "CREATE_USER", "Created user: " + u);
                    System.out.println("[SUCCESS] User added.");
                }
                break;
            case "2":
                for (user usr : userDao.getAllUsers()) {
                    System.out.printf("ID: %d | Username: %s | Role: %s | Status: %s%n",
                            usr.getUserId(), usr.getUsername(), usr.getRole(), usr.getAccountStatus());
                }
                break;
            case "3":
                int updUserId = readInt("User ID to update: ");
                System.out.print("New Role (Administrator/Receptionist/Manager): ");
                String updRole = scanner.nextLine().trim();
                System.out.print("New Status (Active/Inactive): ");
                String updStatus = scanner.nextLine().trim();
                if (userDao.updateUser(updUserId, updRole, updStatus)) {
                    activitylogdao.logActivity(currentUser.getUserId(), "UPDATE_USER", "Updated user ID: " + updUserId);
                    System.out.println("[SUCCESS] User updated.");
                }
                break;
            case "4":
                int delUserId = readInt("User ID to delete: ");
                if (userDao.deleteUser(delUserId)) {
                    activitylogdao.logActivity(currentUser.getUserId(), "DELETE_USER", "Deleted user ID: " + delUserId);
                    System.out.println("[SUCCESS] User deleted.");
                }
                break;
            default:
                System.out.println("[!] Invalid option.");
                break;
        }
    }

    private void manageRoomsCRUD() {
        System.out.println("\n--- ROOMS CRUD ---");
        System.out.println("1. Add Room | 2. View All Rooms | 3. Update Room | 4. Delete Room");
        System.out.print("Select: ");

        String choice = scanner.nextLine().trim();
        switch (choice) {
            case "1":
                System.out.print("Room Number: ");
                String num = scanner.nextLine().trim();
                System.out.print("Room Type: ");
                String type = scanner.nextLine().trim();
                double price = readDouble("Room Price: ");
                if (roomDao.addRoom(new room(0, num, type, price, "Available"))) {
                    activitylogdao.logActivity(currentUser.getUserId(), "CREATE_ROOM", "Added room: " + num);
                    System.out.println("[SUCCESS] Room created.");
                }
                break;
            case "2":
                for (room rm : roomDao.getAllRooms()) {
                    System.out.printf("ID: %d | Room #: %s | Type: %s | Price: %.2f | Status: %s%n",
                            rm.getRoomId(), rm.getRoomNumber(), rm.getRoomType(), rm.getRoomPrice(), rm.getRoomStatus());
                }
                break;
            case "3":
                int updRoomId = readInt("Room ID to update: ");
                System.out.print("New Room Number: ");
                String updNum = scanner.nextLine().trim();
                System.out.print("New Room Type: ");
                String updType = scanner.nextLine().trim();
                double updPrice = readDouble("New Price: ");
                System.out.print("New Status (Available/Occupied/Maintenance): ");
                String updStatus = scanner.nextLine().trim();
                if (roomDao.updateRoom(new room(updRoomId, updNum, updType, updPrice, updStatus))) {
                    activitylogdao.logActivity(currentUser.getUserId(), "UPDATE_ROOM", "Updated room ID: " + updRoomId);
                    System.out.println("[SUCCESS] Room updated.");
                }
                break;
            case "4":
                int delRoomId = readInt("Room ID to delete: ");
                if (roomDao.deleteRoom(delRoomId)) {
                    activitylogdao.logActivity(currentUser.getUserId(), "DELETE_ROOM", "Deleted room ID: " + delRoomId);
                    System.out.println("[SUCCESS] Room deleted.");
                }
                break;
            default:
                System.out.println("[!] Invalid option.");
                break;
        }
    }

    private void manageCustomersCRUD() {
        System.out.println("\n--- CUSTOMERS CRUD ---");
        System.out.println("1. Add Customer | 2. Search/View Customers | 3. Update Customer | 4. Delete Inactive Customer");
        System.out.print("Select: ");

        String choice = scanner.nextLine().trim();
        switch (choice) {
            case "1":
                System.out.print("Name: ");
                String name = scanner.nextLine().trim();
                System.out.print("Contact Number: ");
                String contact = scanner.nextLine().trim();
                System.out.print("Email: ");
                String email = scanner.nextLine().trim();
                System.out.print("Address: ");
                String addr = scanner.nextLine().trim();
                if (customerDao.addCustomer(new customer(0, name, contact, email, addr, "Active"))) {
                    activitylogdao.logActivity(currentUser.getUserId(), "CREATE_CUSTOMER", "Added customer: " + name);
                    System.out.println("[SUCCESS] Customer registered.");
                }
                break;
            case "2":
                System.out.print("Search keyword (leave blank for all): ");
                String kw = scanner.nextLine().trim();
                List<customer> list = kw.isEmpty() ? customerDao.getAllCustomers() : customerDao.searchCustomers(kw);
                for (customer c : list) {
                    System.out.printf("ID: %d | Name: %s | Contact: %s | Email: %s | Status: %s%n",
                            c.getCustomerId(), c.getCustomerName(), c.getContactNumber(), c.getEmail(), c.getAccountStatus());
                }
                break;
            case "3":
                int updCustId = readInt("Customer ID to update: ");
                System.out.print("New Name: ");
                String updName = scanner.nextLine().trim();
                System.out.print("New Contact: ");
                String updContact = scanner.nextLine().trim();
                System.out.print("New Email: ");
                String updEmail = scanner.nextLine().trim();
                System.out.print("New Address: ");
                String updAddr = scanner.nextLine().trim();
                System.out.print("Account Status (Active/Inactive): ");
                String updStatus = scanner.nextLine().trim();
                if (customerDao.updateCustomer(new customer(updCustId, updName, updContact, updEmail, updAddr, updStatus))) {
                    activitylogdao.logActivity(currentUser.getUserId(), "UPDATE_CUSTOMER", "Updated customer ID: " + updCustId);
                    System.out.println("[SUCCESS] Customer updated.");
                }
                break;
            case "4":
                int delCustId = readInt("Inactive Customer ID to delete: ");
                if (customerDao.deleteInactiveCustomer(delCustId)) {
                    activitylogdao.logActivity(currentUser.getUserId(), "DELETE_CUSTOMER", "Deleted inactive customer ID: " + delCustId);
                    System.out.println("[SUCCESS] Inactive customer deleted.");
                } else {
                    System.out.println("[ERROR] Customer not found or is still 'Active' (Set status to Inactive first).");
                }
                break;
            default:
                System.out.println("[!] Invalid option.");
                break;
        }
    }

    private void manageReservationsCRUD() {
        System.out.println("\n--- RESERVATIONS CRUD ---");
        System.out.println("1. Create Reservation | 2. Search/View Reservations | 3. Update Reservation | 4. Delete Cancelled Reservation");
        System.out.print("Select: ");

        String choice = scanner.nextLine().trim();
        switch (choice) {
            case "1":
                int cid = readInt("Customer ID: ");
                int rid = readInt("Room ID: ");
                System.out.print("Check-In Date (YYYY-MM-DD): ");
                String inDate = scanner.nextLine().trim();
                System.out.print("Check-Out Date (YYYY-MM-DD): ");
                String outDate = scanner.nextLine().trim();
                if (reservationDao.createReservation(new reservation(0, cid, rid, inDate, outDate, "Confirmed"))) {
                    activitylogdao.logActivity(currentUser.getUserId(), "CREATE_RESERVATION", "Created reservation for Customer ID: " + cid);
                    System.out.println("[SUCCESS] Reservation created.");
                }
                break;
            case "2":
                System.out.print("Search by Customer Name, Room #, or ID (blank for all): ");
                String kw = scanner.nextLine().trim();
                for (reservation r : reservationDao.getAllReservations(kw)) {
                    System.out.printf("Res ID: %d | Customer: %s | Room: %s | In: %s | Out: %s | Status: %s%n",
                            r.getReservationId(), r.getCustomerName(), r.getRoomNumber(), r.getCheckInDate(), r.getCheckOutDate(), r.getReservationStatus());
                }
                break;
            case "3":
                int updResId = readInt("Reservation ID to update: ");
                int updRoomId = readInt("Room ID: ");
                System.out.print("New Check-In (YYYY-MM-DD): ");
                String updIn = scanner.nextLine().trim();
                System.out.print("New Check-Out (YYYY-MM-DD): ");
                String updOut = scanner.nextLine().trim();
                System.out.print("Status (Confirmed/Checked-In/Completed/Cancelled): ");
                String updStatus = scanner.nextLine().trim();
                if (reservationDao.updateReservation(updResId, updRoomId, updIn, updOut, updStatus)) {
                    activitylogdao.logActivity(currentUser.getUserId(), "UPDATE_RESERVATION", "Updated reservation ID: " + updResId + " to " + updStatus);
                    System.out.println("[SUCCESS] Reservation updated.");
                }
                break;
            case "4":
                int delResId = readInt("Cancelled Reservation ID to delete: ");
                if (reservationDao.deleteCancelledReservation(delResId)) {
                    activitylogdao.logActivity(currentUser.getUserId(), "DELETE_RESERVATION", "Deleted cancelled reservation ID: " + delResId);
                    System.out.println("[SUCCESS] Cancelled reservation deleted.");
                } else {
                    System.out.println("[ERROR] Reservation not found or status is not 'Cancelled'.");
                }
                break;
            default:
                System.out.println("[!] Invalid option.");
                break;
        }
    }

    private void handleReports() {
        reportDao.displayReport();
        System.out.println("Export Report? 1. PDF | 2. CSV | 3. Excel (.xlsx) | 0. Back");
        System.out.print("Choice: ");

        String choice = scanner.nextLine().trim();
        switch (choice) {
            case "1":
                reportDao.exportToPDF("Daily_Resort_Report.pdf");
                break;
            case "2":
                reportDao.exportToCSV("Daily_Resort_Report.csv");
                break;
            case "3":
                reportDao.exportToExcel("Daily_Resort_Report.xlsx");
                break;
            default:
                break;
        }
    }

    private void viewLogs() {
        System.out.println("\n--- SYSTEM ACTIVITY LOGS ---");
        for (activitylog log : logDao.getAllLogs()) {
            System.out.printf("[%s] Log #%d | User ID: %d | Action: %s | %s%n",
                    log.getLogTimestamp(), log.getLogId(), log.getUserId(), log.getAction(), log.getDetails());
        }
    }
}
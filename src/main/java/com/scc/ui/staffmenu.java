package com.scc.ui;

import com.scc.dao.activitylogdao;
import com.scc.dao.customerdao;
import com.scc.dao.reservationdao;
import com.scc.dao.roomdao;
import com.scc.model.customer;
import com.scc.model.reservation;
import com.scc.model.room;
import com.scc.model.user;
import java.util.List;
import java.util.Scanner;

public class staffmenu {
    private final user currentUser;
    private final Scanner scanner = new Scanner(System.in);
    private final customerdao customerDao = new customerdao();
    private final roomdao roomDao = new roomdao();
    private final reservationdao reservationDao = new reservationdao();

    public staffmenu(user currentUser) {
        this.currentUser = currentUser;
    }

    public void show() {
        while (true) {
            System.out.println("\n============= RECEPTIONIST / STAFF MENU =============");
            System.out.println("1. Customer Management (CRUD)");
            System.out.println("2. Reservation Management (CRUD)");
            System.out.println("3. View Available Rooms");
            System.out.println("0. Logout");
            System.out.print("Choice: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    customerCRUD();
                    break;
                case "2":
                    reservationCRUD();
                    break;
                case "3":
                    viewAvailableRooms();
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

    private void customerCRUD() {
        System.out.println("\n--- STAFF: CUSTOMER CRUD ---");
        System.out.println("1. Add Customer (Create)");
        System.out.println("2. Search/View Customers (Read)");
        System.out.println("3. Update Customer Info (Update)");
        System.out.println("4. Delete Inactive Customer (Delete)");
        System.out.print("Select: ");

        String choice = scanner.nextLine().trim();
        switch (choice) {
            case "1":
                System.out.print("Customer Name: ");
                String name = scanner.nextLine().trim();
                System.out.print("Contact Number: ");
                String contact = scanner.nextLine().trim();
                System.out.print("Email: ");
                String email = scanner.nextLine().trim();
                System.out.print("Address: ");
                String addr = scanner.nextLine().trim();
                if (customerDao.addCustomer(new customer(0, name, contact, email, addr, "Active"))) {
                    activitylogdao.logActivity(currentUser.getUserId(), "CREATE_CUSTOMER", "Staff registered customer: " + name);
                    System.out.println("[SUCCESS] Customer added.");
                }
                break;
            case "2":
                System.out.print("Search keyword (blank for all): ");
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
                    activitylogdao.logActivity(currentUser.getUserId(), "UPDATE_CUSTOMER", "Staff updated customer ID: " + updCustId);
                    System.out.println("[SUCCESS] Customer updated.");
                }
                break;
            case "4":
                int delCustId = readInt("Inactive Customer ID to delete: ");
                if (customerDao.deleteInactiveCustomer(delCustId)) {
                    activitylogdao.logActivity(currentUser.getUserId(), "DELETE_CUSTOMER", "Staff deleted inactive customer ID: " + delCustId);
                    System.out.println("[SUCCESS] Inactive customer removed.");
                } else {
                    System.out.println("[ERROR] Customer must be 'Inactive' before deletion.");
                }
                break;
            default:
                System.out.println("[!] Invalid option.");
                break;
        }
    }

    private void reservationCRUD() {
        System.out.println("\n--- STAFF: RESERVATION CRUD ---");
        System.out.println("1. Create Reservation (Create)");
        System.out.println("2. Search/View Reservations (Read)");
        System.out.println("3. Edit Reservation Details (Update)");
        System.out.println("4. Delete Cancelled Reservation (Delete)");
        System.out.print("Select: ");

        String choice = scanner.nextLine().trim();
        switch (choice) {
            case "1":
                viewAvailableRooms();
                int cid = readInt("Customer ID: ");
                int rid = readInt("Room ID: ");
                System.out.print("Check-In Date (YYYY-MM-DD): ");
                String inDate = scanner.nextLine().trim();
                System.out.print("Check-Out Date (YYYY-MM-DD): ");
                String outDate = scanner.nextLine().trim();
                if (reservationDao.createReservation(new reservation(0, cid, rid, inDate, outDate, "Confirmed"))) {
                    activitylogdao.logActivity(currentUser.getUserId(), "CREATE_RESERVATION", "Staff created reservation for Customer ID: " + cid);
                    System.out.println("[SUCCESS] Room reserved.");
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
                int updResId = readInt("Reservation ID to edit: ");
                int updRoomId = readInt("Room ID: ");
                System.out.print("New Check-In (YYYY-MM-DD): ");
                String updIn = scanner.nextLine().trim();
                System.out.print("New Check-Out (YYYY-MM-DD): ");
                String updOut = scanner.nextLine().trim();
                System.out.print("Status (Confirmed/Checked-In/Completed/Cancelled): ");
                String updStatus = scanner.nextLine().trim();
                if (reservationDao.updateReservation(updResId, updRoomId, updIn, updOut, updStatus)) {
                    activitylogdao.logActivity(currentUser.getUserId(), "UPDATE_RESERVATION", "Staff updated reservation ID: " + updResId);
                    System.out.println("[SUCCESS] Reservation updated.");
                }
                break;
            case "4":
                int delResId = readInt("Cancelled Reservation ID to delete: ");
                if (reservationDao.deleteCancelledReservation(delResId)) {
                    activitylogdao.logActivity(currentUser.getUserId(), "DELETE_RESERVATION", "Staff deleted cancelled reservation ID: " + delResId);
                    System.out.println("[SUCCESS] Cancelled reservation deleted.");
                } else {
                    System.out.println("[ERROR] Only 'Cancelled' reservations can be deleted.");
                }
                break;
            default:
                System.out.println("[!] Invalid option.");
                break;
        }
    }

    private void viewAvailableRooms() {
        System.out.println("\n--- AVAILABLE ROOMS ---");
        for (room r : roomDao.getAvailableRooms()) {
            System.out.printf("Room ID: %d | Room #: %s | Type: %s | Price: %.2f%n",
                    r.getRoomId(), r.getRoomNumber(), r.getRoomType(), r.getRoomPrice());
        }
    }
}
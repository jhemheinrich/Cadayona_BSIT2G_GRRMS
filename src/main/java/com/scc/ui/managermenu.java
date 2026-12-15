package com.scc.ui;

import com.scc.dao.activitylogdao;
import com.scc.dao.reportdao;
import com.scc.dao.reservationdao;
import com.scc.dao.roomdao;
import com.scc.model.activitylog;
import com.scc.model.reservation;
import com.scc.model.room;
import com.scc.model.user;
import java.util.Scanner;

public class managermenu {
    private final user currentUser;
    private final Scanner scanner = new Scanner(System.in);
    private final reportdao reportDao = new reportdao();
    private final activitylogdao logDao = new activitylogdao();
    private final reservationdao reservationDao = new reservationdao();
    private final roomdao roomDao = new roomdao();

    public managermenu(user currentUser) {
        this.currentUser = currentUser;
    }

    public void show() {
        while (true) {
            System.out.println("\n=================== MANAGER MENU ===================");
            System.out.println("1. View & Export Daily Summary Report (PDF/CSV/Excel)");
            System.out.println("2. Manage Reservations (CRUD)");
            System.out.println("3. View Room Status & Occupancy");
            System.out.println("4. Manage Activity Logs (Read / Delete / Add Note)");
            System.out.println("0. Logout");
            System.out.print("Choice: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    handleReports();
                    break;
                case "2":
                    manageReservationsCRUD();
                    break;
                case "3":
                    viewRooms();
                    break;
                case "4":
                    manageLogsCRUD();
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

    private void handleReports() {
        reportDao.displayReport();
        System.out.println("Export Formats: 1. PDF | 2. CSV | 3. Excel (XLSX) | 0. Back");
        System.out.print("Select Export Format: ");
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

    private void manageReservationsCRUD() {
        System.out.println("\n--- MANAGER: RESERVATION CRUD ---");
        System.out.println("1. Create Reservation | 2. Search/View Reservations | 3. Update Reservation | 4. Delete Cancelled Reservation");
        System.out.print("Select: ");
        String choice = scanner.nextLine().trim();
        switch (choice) {
            case "1":
                int cid = readInt("Customer ID: ");
                int rid = readInt("Room ID: ");
                System.out.print("Check-In (YYYY-MM-DD): ");
                String inDate = scanner.nextLine().trim();
                System.out.print("Check-Out (YYYY-MM-DD): ");
                String outDate = scanner.nextLine().trim();
                if (reservationDao.createReservation(new reservation(0, cid, rid, inDate, outDate, "Confirmed"))) {
                    activitylogdao.logActivity(currentUser.getUserId(), "CREATE_RESERVATION", "Manager created reservation for Customer ID: " + cid);
                    System.out.println("[SUCCESS] Reservation created.");
                }
                break;
            case "2":
                System.out.print("Search keyword (blank for all): ");
                String kw = scanner.nextLine().trim();
                for (reservation r : reservationDao.getAllReservations(kw)) {
                    System.out.printf("Res ID: %d | Customer: %s | Room: %s | In: %s | Out: %s | Status: %s%n",
                            r.getReservationId(), r.getCustomerName(), r.getRoomNumber(), r.getCheckInDate(), r.getCheckOutDate(), r.getReservationStatus());
                }
                break;
            case "3":
                int updResId = readInt("Reservation ID: ");
                int updRoomId = readInt("Room ID: ");
                System.out.print("Check-In (YYYY-MM-DD): ");
                String updIn = scanner.nextLine().trim();
                System.out.print("Check-Out (YYYY-MM-DD): ");
                String updOut = scanner.nextLine().trim();
                System.out.print("Status (Confirmed/Checked-In/Completed/Cancelled): ");
                String status = scanner.nextLine().trim();
                if (reservationDao.updateReservation(updResId, updRoomId, updIn, updOut, status)) {
                    activitylogdao.logActivity(currentUser.getUserId(), "UPDATE_RESERVATION", "Manager updated reservation ID: " + updResId);
                    System.out.println("[SUCCESS] Reservation updated.");
                }
                break;
            case "4":
                int delResId = readInt("Cancelled Reservation ID to delete: ");
                if (reservationDao.deleteCancelledReservation(delResId)) {
                    activitylogdao.logActivity(currentUser.getUserId(), "DELETE_RESERVATION", "Manager deleted cancelled reservation ID: " + delResId);
                    System.out.println("[SUCCESS] Cancelled reservation deleted.");
                } else {
                    System.out.println("[ERROR] Reservation not found or not cancelled.");
                }
                break;
            default:
                System.out.println("[!] Invalid option.");
                break;
        }
    }

    private void viewRooms() {
        System.out.println("\n--- ALL ROOMS OVERVIEW ---");
        for (room r : roomDao.getAllRooms()) {
            System.out.printf("Room ID: %d | Room #: %s | Type: %s | Price: %.2f | Status: %s%n",
                    r.getRoomId(), r.getRoomNumber(), r.getRoomType(), r.getRoomPrice(), r.getRoomStatus());
        }
    }

    private void manageLogsCRUD() {
        System.out.println("\n--- ACTIVITY LOGS (READ / CREATE AUDIT NOTE / DELETE) ---");
        System.out.println("1. View All Logs | 2. Add Audit Note | 3. Delete Log Entry");
        System.out.print("Select: ");
        String choice = scanner.nextLine().trim();
        switch (choice) {
            case "1":
                for (activitylog log : logDao.getAllLogs()) {
                    System.out.printf("[%s] Log #%d | User ID: %d | Action: %s | %s%n",
                            log.getLogTimestamp(), log.getLogId(), log.getUserId(), log.getAction(), log.getDetails());
                }
                break;
            case "2":
                System.out.print("Enter Audit Note Details: ");
                String note = scanner.nextLine().trim();
                activitylogdao.logActivity(currentUser.getUserId(), "MANAGER_AUDIT_NOTE", note);
                System.out.println("[SUCCESS] Audit note recorded.");
                break;
            case "3":
                int logId = readInt("Log ID to delete: ");
                if (logDao.deleteOldLogs(logId)) {
                    System.out.println("[SUCCESS] Log entry deleted.");
                }
                break;
            default:
                System.out.println("[!] Invalid option.");
                break;
        }
    }
}
package com.scc.ui;

import com.scc.dao.activitylogdao;
import com.scc.dao.userdao;
import com.scc.model.user;
import java.util.Scanner;

public class authentication {
    private final Scanner scanner = new Scanner(System.in);
    private final userdao userDao = new userdao();

    public void start() {
        while (true) {
            System.out.println("\n================================================");
            System.out.println("   GRAND RESORT RESERVATION & MANAGEMENT SYSTEM ");
            System.out.println("================================================");
            System.out.println("1. Login");
            System.out.println("2. Register");
            System.out.println("3. Exit");
            System.out.print("Select an option: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    handleLogin();
                    break;
                case "2":
                    handleRegister();
                    break;
                case "3":
                    System.out.println("Exiting Grand Resort System. Goodbye!");
                    System.exit(0);
                    break;
                default:
                    System.out.println("[!] Invalid option. Please enter 1, 2, or 3.");
                    break;
            }
        }
    }

    private void handleLogin() {
        System.out.println("\n--- USER LOGIN ---");
        System.out.print("Username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Password: ");
        String password = scanner.nextLine().trim();

        user loggedInUser = userDao.login(username, password);

        if (loggedInUser != null) {
            System.out.println("[SUCCESS] Welcome, " + loggedInUser.getUsername() + " (" + loggedInUser.getRole() + ")!");
            activitylogdao.logActivity(loggedInUser.getUserId(), "USER_LOGIN", "User " + loggedInUser.getUsername() + " logged in.");

            switch (loggedInUser.getRole()) {
                case "Administrator":
                    new adminmenu(loggedInUser).show();
                    break;
                case "Receptionist":
                    new staffmenu(loggedInUser).show();
                    break;
                case "Manager":
                    new managermenu(loggedInUser).show();
                    break;
                default:
                    System.out.println("[!] Unknown role assigned.");
                    break;
            }

            activitylogdao.logActivity(loggedInUser.getUserId(), "USER_LOGOUT", "User " + loggedInUser.getUsername() + " logged out.");
        } else {
            System.out.println("[ERROR] Invalid credentials or inactive account.");
        }
    }

    private void handleRegister() {
        System.out.println("\n--- USER REGISTRATION ---");
        System.out.print("Enter Username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Enter Password: ");
        String password = scanner.nextLine().trim();

        System.out.println("Select Role:");
        System.out.println("1. Administrator");
        System.out.println("2. Receptionist");
        System.out.println("3. Manager");
        System.out.print("Role Choice: ");
        String roleChoice = scanner.nextLine().trim();

        String role;
        switch (roleChoice) {
            case "1":
                role = "Administrator";
                break;
            case "2":
                role = "Receptionist";
                break;
            case "3":
                role = "Manager";
                break;
            default:
                role = null;
                break;
        }

        if (role == null || username.isEmpty() || password.isEmpty()) {
            System.out.println("[ERROR] Invalid input or role selection.");
            return;
        }

        if (userDao.registerUser(username, password, role)) {
            System.out.println("[SUCCESS] Account registered successfully as " + role + "!");
            activitylogdao.logActivity(0, "USER_REGISTER", "New user registered: " + username + " (" + role + ")");
        } else {
            System.out.println("[ERROR] Registration failed. Username may already exist.");
        }
    }
}
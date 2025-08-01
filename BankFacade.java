package com.aurionpro.transactiontoday;

import java.util.Scanner;

public class BankFacade {
    private BankDAO dao = new BankDAO();
    private AdminService adminService = new AdminService();
    private UserService userService = new UserService();
    private Scanner sc = new Scanner(System.in);

    public void adminLogin() {
        try {
            System.out.print("Enter Username: ");
            String user = sc.nextLine();
            System.out.print("Enter Password: ");
            String pass = sc.nextLine();

            if (dao.validateAdmin(user, pass)) {
                System.out.println("Admin Login Successful.");
                adminService.performAdminTasks();
            } else {
                System.out.println("Invalid Admin Credentials.");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void userLogin() {
        try {
            System.out.print("Enter Account No: ");
            int acc = sc.nextInt();
            System.out.print("Enter PIN: ");
            int pin = sc.nextInt();

            if (dao.validateUser(acc, pin)) {
                int otp = dao.generateOTP(acc);
                System.out.println("Your OTP is: " + otp);
                System.out.print("Enter OTP: ");
                int enteredOtp = sc.nextInt();

                if (dao.validateOTP(acc, enteredOtp)) {
                    System.out.println("User Login Successful.");
                    userService.performUserTasks(acc);
                } else {
                    System.out.println("Invalid OTP.");
                }
            } else {
                System.out.println("Invalid Credentials.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            sc.nextLine();
        }
    }
}
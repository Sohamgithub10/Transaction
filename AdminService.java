package com.aurionpro.transactiontoday;

import java.util.Scanner;

public class AdminService {
	private BankDAO dao = new BankDAO();
    private Scanner sc = new Scanner(System.in);

    public void performAdminTasks() {
        while (true) {
            try {
                System.out.println("\n--- Admin Menu ---");
                System.out.println("1. Create Account\n2. View All Accounts\n3. Logout");
                int ch = sc.nextInt();
                sc.nextLine();

                if (ch == 1) {
                    System.out.print("Enter Name: ");
                    String name = sc.nextLine();
                    System.out.print("Enter Initial Balance: ");
                    double bal = sc.nextDouble();
                    System.out.print("Set PIN: ");
                    int pin = sc.nextInt();
                    dao.createAccount(name, bal, pin);
                } else if (ch == 2) {
                    dao.viewAllAccounts();
                } else {
                    break;
                }
            } catch (Exception e) {
                e.printStackTrace();
                sc.nextLine();
            }
        }
    }
}
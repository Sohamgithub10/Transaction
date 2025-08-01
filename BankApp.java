package com.aurionpro.transactiontoday;



import java.util.Scanner;


public class BankApp {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        BankFacade facade = new BankFacade();

        while (true) {
            try {
                System.out.println("\n--- Welcome to Bank ---");
                System.out.println("1. Admin Login\n2. User Login\n3. Exit");
                int ch = sc.nextInt();
                sc.nextLine();

                if (ch == 1) {
                    facade.adminLogin();
                } else if (ch == 2) {
                    facade.userLogin();
                } else {
                    System.out.println("Thanks for using the Bank App.");
                    break;
                }
            } catch (Exception e) {
                e.printStackTrace();
                sc.nextLine();
            }
        }
    }
}

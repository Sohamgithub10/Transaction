package com.aurionpro.transactiontoday;

import java.util.Scanner;

public class UserService {

    private BankDAO dao = new BankDAO();
    private Scanner sc = new Scanner(System.in);

    public void performUserTasks(int accNo) {
        while (true) {
            try {
                System.out.println("\n--- User Menu ---");
                System.out.println("1. Deposit");
                System.out.println("2. Withdraw");
                System.out.println("3. Check Balance");
                System.out.println("4. Transfer");
                System.out.println("5. View Transaction History");
                System.out.println("6. Change PIN");
                System.out.println("7. Logout");
                System.out.print("Enter your choice: ");
                int ch = sc.nextInt();

                switch (ch) {
                    case 1:
                        System.out.print("Enter Amount: ");
                        int depositAmt = sc.nextInt();
                        if (depositAmt > 0) {
                            dao.deposit(accNo, depositAmt);
                        } else {
                            System.out.println("Amount must be greater than 0.");
                        }
                        break;

                    case 2:
                        System.out.print("Enter Amount: ");
                        int withdrawAmt = sc.nextInt();
                        if (withdrawAmt > 0) {
                            dao.withdraw(accNo, withdrawAmt);
                        } else {
                            System.out.println("Amount must be greater than 0.");
                        }
                        break;

                    case 3:
                        double bal = dao.getBalance(accNo);
                        System.out.println("Current Balance: ₹" + bal);
                        break;

                    case 4:
                        System.out.print("Enter Receiver Account No: ");
                        int toAcc = sc.nextInt();
                        if (toAcc == accNo) {
                            System.out.println("Cannot transfer to the same account.");
                            break;
                        }
                        System.out.print("Enter Amount: ");
                        double transferAmt = sc.nextDouble();
                        if (transferAmt > 0) {
                            dao.transfer(accNo, toAcc, transferAmt);
                            System.out.println("Transfer Successful!");
                        } else {
                            System.out.println("Amount must be greater than 0.");
                        }
                        break;

                    case 5:
                        dao.viewTransactionHistory(accNo);
                        break;

                    case 6:
                        changePin(accNo);
                        break;

                    case 7:
                        System.out.println("Logging out...");
                        return;

                    default:
                        System.out.println("Invalid choice. Please try again.");
                }
            } catch (Exception e) {
                System.out.println("Error: Invalid input.");
                sc.nextLine(); // Clear invalid input
            }
        }
    }

    private void changePin(int accNo) {
        System.out.print("Enter current PIN: ");
        int currentPin = sc.nextInt();
        if (!dao.verifyPin(accNo, currentPin)) {
            System.out.println("Incorrect current PIN.");
            return;
        }

        System.out.print("Enter new PIN: ");
        int newPin = sc.nextInt();
        System.out.print("Confirm new PIN: ");
        int confirmPin = sc.nextInt();

        if (newPin != confirmPin) {
            System.out.println("PINs do not match.");
            return;
        }

        dao.updateUserPin(accNo, newPin);
        System.out.println("PIN changed successfully.");
    }
}
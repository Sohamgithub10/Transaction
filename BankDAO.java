package com.aurionpro.transactiontoday;

import java.sql.*;
import java.util.Random;

public class BankDAO {
    public boolean validateAdmin(String username, String password) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM admin WHERE username=? AND password=?")) {
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean validateUser(int accNo, int pin) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM users WHERE account_no=? AND pin=?")) {
            ps.setInt(1, accNo);
            ps.setInt(2, pin);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public void createAccount(String name, double balance, int pin) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("INSERT INTO users(name, balance, pin) VALUES(?,?,?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.setDouble(2, balance);
            ps.setInt(3, pin);
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                System.out.println("Account created successfully. Account Number: " + rs.getInt(1));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void deposit(int accNo, int amount) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("UPDATE users SET balance = balance + ? WHERE account_no=?")) {
            ps.setInt(1, amount);
            ps.setInt(2, accNo);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                logTransaction(accNo, "Deposit", amount);
                System.out.println("Deposit successful.");
            } else {
                System.out.println("Deposit failed.");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void withdraw(int accNo, int amount) {
        double currentBalance = getBalance(accNo);
        if (currentBalance >= amount) {
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement("UPDATE users SET balance = balance - ? WHERE account_no=?")) {
                ps.setInt(1, amount);
                ps.setInt(2, accNo);
                int rows = ps.executeUpdate();
                if (rows > 0) {
                    logTransaction(accNo, "Withdraw", amount);
                    System.out.println("Withdrawal successful.");
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            System.out.println("Insufficient balance.");
        }
    }

    public double getBalance(int accNo) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT balance FROM users WHERE account_no=?")) {
            ps.setInt(1, accNo);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble("balance");
        } catch (Exception e) {
            e.printStackTrace();
        }
        return -1;
    }

    public void transfer(int fromAcc, int toAcc, double amount) {
        double fromBalance = getBalance(fromAcc);
        if (fromBalance >= amount) {
            withdraw(fromAcc, (int) amount);
            deposit(toAcc, (int) amount);
            logTransaction(fromAcc, "Transfer Sent", amount);
            logTransaction(toAcc, "Transfer Received", amount);
        } else {
            System.out.println("Transfer failed: Insufficient balance.");
        }
    }

    public int generateOTP(int accNo) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("REPLACE INTO otp_verification VALUES (?, ?)")) {
            int otp = new Random().nextInt(9000) + 1000;
            ps.setInt(1, accNo);
            ps.setInt(2, otp);
            ps.executeUpdate();
            return otp;
        } catch (Exception e) {
            e.printStackTrace();
            return -1;
        }
    }

    public boolean validateOTP(int accNo, int otp) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM otp_verification WHERE account_no=? AND otp=?")) {
            ps.setInt(1, accNo);
            ps.setInt(2, otp);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public void viewAllAccounts() {
        try (Connection con = DBConnection.getConnection();
             Statement stmt = con.createStatement()) {
            ResultSet rs = stmt.executeQuery("SELECT * FROM users");
            System.out.println("\n--- List of All Accounts ---");
            while (rs.next()) {
                System.out.println("Account No: " + rs.getInt("account_no") +
                        ", Name: " + rs.getString("name") +
                        ", Balance: " + rs.getDouble("balance"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void logTransaction(int accNo, String type, double amount) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("INSERT INTO transactions(account_no, type, amount) VALUES (?, ?, ?)")) {
            ps.setInt(1, accNo);
            ps.setString(2, type);
            ps.setDouble(3, amount);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void viewTransactionHistory(int accNo) {
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement pst = con.prepareStatement(
                "SELECT * FROM transactions WHERE account_no = ? ORDER BY date DESC"
            );
            pst.setInt(1, accNo);
            ResultSet rs = pst.executeQuery();

            System.out.println("\n--- Transaction History ---");
            while (rs.next()) {
                System.out.println("Transaction ID: " + rs.getInt("id"));
                System.out.println("Type          : " + rs.getString("type"));
                System.out.println("Amount        : " + rs.getDouble("amount"));
                System.out.println("Date          : " + rs.getTimestamp("date"));
                System.out.println("-----------------------------");
            }
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public boolean verifyPin(int accNo, int pin) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM users WHERE account_no = ? AND pin = ?")) {
            ps.setInt(1, accNo);
            ps.setInt(2, pin);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public void updateUserPin(int accNo, int newPin) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("UPDATE users SET pin = ? WHERE account_no = ?")) {
            ps.setInt(1, newPin);
            ps.setInt(2, accNo);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    

}

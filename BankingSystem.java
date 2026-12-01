import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

// Class representing a single Bank Account
class Account {
    private String accountNumber;
    private String accountHolder;
    private double balance;
    // ArrayList to store ordered transaction history
    private List<String> transactionHistory;

    public Account(String accountNumber, String accountHolder, double initialDeposit) {
        this.accountNumber = accountNumber;
        this.accountHolder = accountHolder;
        this.balance = initialDeposit;
        this.transactionHistory = new ArrayList<>();
        recordTransaction("Account opened with initial deposit: ₹" + initialDeposit);
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getAccountHolder() {
        return accountHolder;
    }

    public double getBalance() {
        return balance;
    }

    public void deposit(double amount) {
        if (amount > 0) {
            balance += amount;
            recordTransaction("Deposited: ₹" + amount + " | New Balance: ₹" + balance);
            System.out.println("Successfully deposited ₹" + amount);
        } else {
            System.out.println("Invalid deposit amount.");
        }
    }

    public boolean withdraw(double amount) {
        if (amount > 0 && balance >= amount) {
            balance -= amount;
            recordTransaction("Withdrew: ₹" + amount + " | New Balance: ₹" + balance);
            System.out.println("Successfully withdrew ₹" + amount);
            return true;
        } else {
            System.out.println("Insufficient funds or invalid amount.");
            return false;
        }
    }

    public void recordTransaction(String detail) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        transactionHistory.add("[" + timestamp + "] " + detail);
    }

    public void printStatement() {
        System.out.println("\n--- Account Statement for " + accountHolder + " (" + accountNumber + ") ---");
        System.out.println("Current Balance: ₹" + balance);
        System.out.println("Transaction History:");
        for (String record : transactionHistory) {
            System.out.println("  " + record);
        }
        System.out.println("--------------------------------------------------\n");
    }
}

// Class managing all accounts using HashMap
class Bank {
    // HashMap for O(1) lookup of accounts by Account Number
    private Map<String, Account> accounts = new HashMap<>();

    public void createAccount(String accNumber, String holderName, double initialDeposit) {
        if (accounts.containsKey(accNumber)) {
            System.out.println("Error: Account number already exists!");
            return;
        }
        Account newAccount = new Account(accNumber, holderName, initialDeposit);
        accounts.put(accNumber, newAccount);
        System.out.println("Account created successfully for " + holderName + "!");
    }

    public Account getAccount(String accNumber) {
        return accounts.get(accNumber);
    }

    public void transferFunds(String fromAccNum, String toAccNum, double amount) {
        Account sender = accounts.get(fromAccNum);
        Account receiver = accounts.get(toAccNum);

        if (sender == null || receiver == null) {
            System.out.println("Error: One or both account numbers are invalid.");
            return;
        }

        if (sender.withdraw(amount)) {
            receiver.deposit(amount);
            sender.recordTransaction("Transferred ₹" + amount + " to " + toAccNum);
            receiver.recordTransaction("Received ₹" + amount + " from " + fromAccNum);
            System.out.println("Transfer complete!");
        }
    }

    public void displayAllAccounts() {
        if (accounts.isEmpty()) {
            System.out.println("No accounts found in the bank.");
            return;
        }
        System.out.println("\n=== All Bank Accounts ===");
        for (Account acc : accounts.values()) {
            System.out.println("Acc No: " + acc.getAccountNumber() + " | Name: " + acc.getAccountHolder() + " | Balance: ₹" + acc.getBalance());
        }
        System.out.println("=========================\n");
    }
}

// Main class with console menu
public class BankingSystem {
    public static void main(String[] args) {
        Bank bank = new Bank();
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            System.out.println("\n=== JAVA COLLECTION BANKING SYSTEM ===");
            System.out.println("1. Create Account");
            System.out.println("2. Deposit Money");
            System.out.println("3. Withdraw Money");
            System.out.println("4. Transfer Money");
            System.out.println("5. View Account Statement");
            System.out.println("6. List All Accounts");
            System.out.println("7. Exit");
            System.out.print("Choose an option: ");

            int choice = scanner.nextInt();
            scanner.nextLine(); // Consume newline

            switch (choice) {
                case 1:
                    System.out.print("Enter Account Number: ");
                    String accNum = scanner.nextLine();
                    System.out.print("Enter Account Holder Name: ");
                    String name = scanner.nextLine();
                    System.out.print("Enter Initial Deposit: ");
                    double initDeposit = scanner.nextDouble();
                    bank.createAccount(accNum, name, initDeposit);
                    break;

                case 2:
                    System.out.print("Enter Account Number: ");
                    Account depAcc = bank.getAccount(scanner.nextLine());
                    if (depAcc != null) {
                        System.out.print("Enter Deposit Amount: ");
                        depAcc.deposit(scanner.nextDouble());
                    } else {
                        System.out.println("Account not found!");
                    }
                    break;

                case 3:
                    System.out.print("Enter Account Number: ");
                    Account withAcc = bank.getAccount(scanner.nextLine());
                    if (withAcc != null) {
                        System.out.print("Enter Withdrawal Amount: ");
                        withAcc.withdraw(scanner.nextDouble());
                    } else {
                        System.out.println("Account not found!");
                    }
                    break;

                case 4:
                    System.out.print("Enter Sender Account Number: ");
                    String fromAcc = scanner.nextLine();
                    System.out.print("Enter Receiver Account Number: ");
                    String toAcc = scanner.nextLine();
                    System.out.print("Enter Transfer Amount: ");
                    double amount = scanner.nextDouble();
                    bank.transferFunds(fromAcc, toAcc, amount);
                    break;

                case 5:
                    System.out.print("Enter Account Number: ");
                    Account stmtAcc = bank.getAccount(scanner.nextLine());
                    if (stmtAcc != null) {
                        stmtAcc.printStatement();
                    } else {
                        System.out.println("Account not found!");
                    }
                    break;

                case 6:
                    bank.displayAllAccounts();
                    break;

                case 7:
                    running = false;
                    System.out.println("Exiting Banking System. Goodbye!");
                    break;

                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }
        scanner.close();
    }
}

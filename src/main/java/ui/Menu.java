package ui;

import model.BankAccount;
import model.Transaction;
import result.*;
import service.AccountService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

public class Menu {

    private final AccountService service;

    public Menu(AccountService service) {
        this.service = service;
    }

    public void start() {
        // Scanner wraps System.in and is intentionally not closed because closing it closes System.in
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("### Account Management ###");
            System.out.println("1. Create Account");
            System.out.println("2. Delete Account");
            System.out.println("3. Display all Accounts");
            System.out.println("4. Search for an Account");
            System.out.println("5. Deposit Money");
            System.out.println("6. Withdraw Money");
            System.out.println("7. Transfer Money");
            System.out.println("8. Display Transaction Records");
            System.out.println("9. Exit");
            System.out.print("Choice: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    handleCreate(scanner);
                    break;

                case "2":
                    handleDelete(scanner);
                    break;

                case "3":
                    handleDisplayAccounts();
                    break;

                case "4":
                    handleSearchAccount(scanner);
                    break;

                case "5":
                    handleDeposit(scanner);
                    break;

                case "6":
                    handleWithdraw(scanner);
                    break;

                case "7":
                    handleTransfer(scanner);
                    break;

                case "8":
                    handleDisplayTransactions();
                    break;

                case "9":
                    System.out.println("Goodbye.");
                    return;

                default:
                    System.out.println("Invalid choice.");
            }

            System.out.println();
        }
    }

    private void handleCreate(Scanner scanner) {
        String accountNo = readAccountNumber(scanner);

        System.out.print("Holder Name: ");
        String holder = scanner.nextLine();

        switch (service.createAccount(accountNo, holder)) {

            case SUCCESS ->
                    System.out.println("Account created successfully.");

            case ACCOUNT_ALREADY_EXISTS ->
                    System.out.println("Account already exists.");

            case INVALID_ACCOUNT_DETAILS ->
                    System.out.println("Invalid account details.");
        }
    }

    private void handleDelete(Scanner scanner) {
        String accountNo = readAccountNumber(scanner);

        switch (service.deleteAccount(accountNo)) {

            case SUCCESS ->
                    System.out.println("Account deleted successfully.");

            case ACCOUNT_NOT_FOUND ->
                    System.out.println("Account not found.");
        }
    }

    private void handleDisplayAccounts() {
        List<BankAccount> accounts = service.getAccounts();

        if (accounts.isEmpty()) {
            System.out.println("No accounts found.");
            return;
        }

        for (BankAccount account : accounts) {
            System.out.println("################################");
            System.out.println(account);
        }
    }

    private void handleSearchAccount(Scanner scanner) {
        String accountNo = readAccountNumber(scanner);

        BankAccount account = service.findAccount(accountNo);

        if (account == null) {
            System.out.println("Account not found.");
        } else {
            System.out.println(account);
        }
    }

    private void handleDeposit(Scanner scanner) {
        String accountNo = readAccountNumber(scanner);

        BigDecimal amount = readAmount(scanner);

        switch (service.deposit(accountNo, amount)) {
            case SUCCESS ->
                    System.out.println("Deposit successful.");

            case INVALID_AMOUNT ->
                    System.out.println("Amount must be greater than zero.");

            case ACCOUNT_NOT_FOUND ->
                    System.out.println("Account not found.");

            case ACCOUNT_LOCKED ->
                    System.out.println("Account is locked.");
        }
    }

    private void handleWithdraw(Scanner scanner) {
        String accountNo = readAccountNumber(scanner);
        BigDecimal amount = readAmount(scanner);

        switch (service.withdraw(accountNo, amount)) {
            case SUCCESS ->
                    System.out.println("Withdrawal successful.");

            case INVALID_AMOUNT ->
                    System.out.println("Amount must be greater than zero.");

            case ACCOUNT_NOT_FOUND ->
                    System.out.println("Account not found.");

            case ACCOUNT_LOCKED ->
                    System.out.println("Account is locked.");

            case INSUFFICIENT_FUNDS ->
                    System.out.println("Insufficient funds.");
        }
    }

    private void handleTransfer(Scanner scanner) {
        System.out.print("Withdraw From: ");
        String from = scanner.nextLine().trim();

        System.out.print("Deposit Into: ");
        String to = scanner.nextLine().trim();

        BigDecimal amount = readAmount(scanner);

        switch (service.transfer(from, to, amount)) {
            case SUCCESS ->
                    System.out.println("Transfer successful.");

            case INVALID_AMOUNT ->
                    System.out.println("Amount must be greater than zero.");

            case SOURCE_ACCOUNT_NOT_FOUND ->
                    System.out.println("Source account not found.");

            case DESTINATION_ACCOUNT_NOT_FOUND ->
                    System.out.println("Destination account not found.");

            case INSUFFICIENT_FUNDS ->
                    System.out.println("Insufficient funds.");

            case SOURCE_ACCOUNT_LOCKED ->
                    System.out.println("Source account is locked.");

            case DESTINATION_ACCOUNT_LOCKED ->
                    System.out.println("Destination account is locked.");

            case SAME_ACCOUNT ->
                    System.out.println("Cannot transfer to the same account.");
        }
    }

    private void handleDisplayTransactions() {
        List<Transaction> transactions = service.getTransactions();

        if (transactions.isEmpty()) {
            System.out.println("No transaction history.");
            return;
        }

        for (Transaction transaction : transactions) {
            System.out.println("################################");
            System.out.println(transaction);
        }
    }

    private BigDecimal readAmount(Scanner scanner) {
        while (true) {
            System.out.print("Amount: ");

            String input = scanner.nextLine().trim();

            if (!input.matches("\\d+(\\.\\d{1,2})?")) {
                System.out.println(
                        "Invalid amount. Please enter a number with up to two decimal places."
                );
                continue;
            }

            try {
                return new BigDecimal(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid amount. Please enter a number.");
            }
        }
    }

    private String readAccountNumber(Scanner scanner) {
        while (true) {
            System.out.print("Account Number: ");

            String accountNumber = scanner.nextLine().trim();

            if (!accountNumber.isBlank()) {
                return accountNumber;
            }

            System.out.println("Account number cannot be blank.");
        }
    }
}
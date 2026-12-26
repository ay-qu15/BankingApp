package model;
import result.WithdrawResult;

import java.io.Serializable;
import java.math.BigDecimal;

public class BankAccount implements Serializable {
    private String accountNumber;
    private String accountHolderName;
    private BigDecimal balance;
    private int failedWithdrawalAttempts;
    private boolean locked;
    private static final int MAX_FAILED_WITHDRAWALS = 3;

    //// Validates constructor arguments to prevent BankAccount from being created in an invalid state.
    public BankAccount(String accountNumber,
                       String accountHolderName,
                       BigDecimal balance){
        if(accountNumber == null || accountNumber.isBlank()){
            throw new IllegalArgumentException("Account number cannot be blank");
        }
        if(accountHolderName == null || accountHolderName.isBlank()){
            throw new IllegalArgumentException("Account holder name cannot be blank");
        }
        if(balance == null || balance.compareTo(BigDecimal.ZERO) < 0){
            throw new IllegalArgumentException("Balance cannot be null or negative");
        }

        this.accountNumber = accountNumber;
        this.accountHolderName = accountHolderName;
        this.balance = balance;
        failedWithdrawalAttempts = 0;
        locked = false;
    }
    // Allows an existing account to be reconstructed with its persisted lock state.
    public BankAccount(String accountNumber,
                       String accountHolderName,
                       BigDecimal balance,
                       int failedWithdrawalAttempts,
                       boolean locked) {

        if (accountNumber == null || accountNumber.isBlank()) {
            throw new IllegalArgumentException("Account number cannot be blank");
        }

        if (accountHolderName == null || accountHolderName.isBlank()) {
            throw new IllegalArgumentException("Account holder name cannot be blank");
        }

        if (balance == null || balance.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Balance cannot be null or negative");
        }

        if (failedWithdrawalAttempts < 0) {
            throw new IllegalArgumentException("Failed withdrawal attempts cannot be negative");
        }

        this.accountNumber = accountNumber;
        this.accountHolderName = accountHolderName;
        this.balance = balance;
        this.failedWithdrawalAttempts = failedWithdrawalAttempts;
        this.locked = locked;
    }

    // Account is locked after three consecutive insufficient-funds withdrawal attempts by design.
    public void recordFailedWithdrawal() {

        failedWithdrawalAttempts++;
        if (failedWithdrawalAttempts >= MAX_FAILED_WITHDRAWALS) {
            locked = true;
        }
    }
    public void resetFailedWithdrawals() {
        failedWithdrawalAttempts = 0;
    }
    // Resets the account lock and failed withdrawal counter.
    public void unlock() {
        locked = false;
        failedWithdrawalAttempts = 0;
    }

    public boolean isLocked() {
        return locked;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    // Validates deposits at the domain level so the account cannot receive invalid amounts.
    public void deposit(BigDecimal amount) {

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Deposit amount must be positive");
        }

        balance = balance.add(amount);
    }

    public String getAccountHolderName() {
        return accountHolderName;
    }

    // Validates withdrawals and returns a specific result instead of an ambiguous boolean.
    public WithdrawResult withdraw(BigDecimal amount) {

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return WithdrawResult.INVALID_AMOUNT;
        }

        if (balance.compareTo(amount) < 0) {
            recordFailedWithdrawal();
            return WithdrawResult.INSUFFICIENT_FUNDS;
        }

        balance = balance.subtract(amount);
        resetFailedWithdrawals();

        return WithdrawResult.SUCCESS;
    }

    public int getFailedWithdrawalAttempts() {
        return failedWithdrawalAttempts;
    }

    @Override
    public String toString()
    {
        return "Account Number: " + accountNumber +
                "\nHolder: " + accountHolderName +
                "\nBalance: " + String.format("%.2f", balance) +
                "\n";
    }
}

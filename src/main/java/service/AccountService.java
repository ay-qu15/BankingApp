package service;

import model.BankAccount;
import model.Transaction;
import model.TransactionStatus;
import model.TransactionType;
import repository.AccountRepository;
import repository.TransactionRepository;
import repository.TransferRepository;
import result.*;

import java.math.BigDecimal;
import java.util.List;

public class AccountService {

    private final TransferRepository transferRepository;
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public AccountService(AccountRepository accountRepository,
                          TransactionRepository transactionRepository,
                          TransferRepository transferRepository) {

        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.transferRepository = transferRepository;
    }

    public CreateAccountResult createAccount(String accountNumber,
                                             String holderName) {

        if (!isValidAccountNumber(accountNumber)
                || holderName == null || holderName.isBlank()
                || holderName.length() > 100) {

            return CreateAccountResult.INVALID_ACCOUNT_DETAILS;
        }

        if (findAccount(accountNumber) != null) {
            return CreateAccountResult.ACCOUNT_ALREADY_EXISTS;
        }

        accountRepository.save(
                new BankAccount(accountNumber, holderName, BigDecimal.ZERO)
        );

        return CreateAccountResult.SUCCESS;
    }

    public DeleteAccountResult deleteAccount(String accountNumber) {

        BankAccount account = findAccount(accountNumber);

        if (account == null) {
            return DeleteAccountResult.ACCOUNT_NOT_FOUND;
        }

        accountRepository.delete(accountNumber);
        return DeleteAccountResult.SUCCESS;
    }

    public DepositResult deposit(String accountNumber,
                                 BigDecimal amount) {

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {

            recordTransaction(
                    TransactionType.DEPOSIT,
                    accountNumber,
                    null,
                    amount,
                    TransactionStatus.INVALID_AMOUNT
            );

            return DepositResult.INVALID_AMOUNT;
        }

        BankAccount account = findAccount(accountNumber);

        if (account == null) {
            return DepositResult.ACCOUNT_NOT_FOUND;
        }

        if (account.isLocked()) {

            recordTransaction(
                    TransactionType.DEPOSIT,
                    accountNumber,
                    null,
                    amount,
                    TransactionStatus.ACCOUNT_LOCKED
            );

            return DepositResult.ACCOUNT_LOCKED;
        }

        account.deposit(amount);
        accountRepository.update(account);

        recordTransaction(
                TransactionType.DEPOSIT,
                accountNumber,
                null,
                amount,
                TransactionStatus.SUCCESS
        );

        return DepositResult.SUCCESS;
    }

    public WithdrawResult withdraw(String accountNumber,
                                   BigDecimal amount) {

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {

            recordTransaction(
                    TransactionType.WITHDRAWAL,
                    accountNumber,
                    null,
                    amount,
                    TransactionStatus.INVALID_AMOUNT
            );

            return WithdrawResult.INVALID_AMOUNT;
        }

        BankAccount account = findAccount(accountNumber);

        if (account == null) {
            return WithdrawResult.ACCOUNT_NOT_FOUND;
        }

        if (account.isLocked()) {

            recordTransaction(
                    TransactionType.WITHDRAWAL,
                    accountNumber,
                    null,
                    amount,
                    TransactionStatus.ACCOUNT_LOCKED
            );

            return WithdrawResult.ACCOUNT_LOCKED;
        }

        WithdrawResult result = account.withdraw(amount);

        if (result == WithdrawResult.INVALID_AMOUNT) {

            recordTransaction(
                    TransactionType.WITHDRAWAL,
                    accountNumber,
                    null,
                    amount,
                    TransactionStatus.INVALID_AMOUNT
            );

            return WithdrawResult.INVALID_AMOUNT;
        }

        if (result == WithdrawResult.INSUFFICIENT_FUNDS) {

            recordTransaction(
                    TransactionType.WITHDRAWAL,
                    accountNumber,
                    null,
                    amount,
                    TransactionStatus.INSUFFICIENT_FUNDS
            );

            return WithdrawResult.INSUFFICIENT_FUNDS;
        }

        accountRepository.update(account);

        recordTransaction(
                TransactionType.WITHDRAWAL,
                accountNumber,
                null,
                amount,
                TransactionStatus.SUCCESS
        );

        return WithdrawResult.SUCCESS;
    }

    public TransferResult transfer(String fromAccountNumber,
                                   String toAccountNumber,
                                   BigDecimal amount) {

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {

            recordTransaction(
                    TransactionType.TRANSFER,
                    fromAccountNumber,
                    toAccountNumber,
                    amount,
                    TransactionStatus.INVALID_AMOUNT
            );

            return TransferResult.INVALID_AMOUNT;
        }

        if (!isValidAccountNumber(fromAccountNumber)
                || !isValidAccountNumber(toAccountNumber)) {

            return TransferResult.SOURCE_ACCOUNT_NOT_FOUND;
        }

        if (fromAccountNumber.equals(toAccountNumber)) {

            recordTransaction(
                    TransactionType.TRANSFER,
                    fromAccountNumber,
                    toAccountNumber,
                    amount,
                    TransactionStatus.SAME_ACCOUNT
            );

            return TransferResult.SAME_ACCOUNT;
        }

        BankAccount from = findAccount(fromAccountNumber);
        BankAccount to = findAccount(toAccountNumber);

        if (from == null) {
            return TransferResult.SOURCE_ACCOUNT_NOT_FOUND;
        }

        if (to == null) {
            return TransferResult.DESTINATION_ACCOUNT_NOT_FOUND;
        }

        if (from.isLocked()) {

            recordTransaction(
                    TransactionType.TRANSFER,
                    fromAccountNumber,
                    toAccountNumber,
                    amount,
                    TransactionStatus.ACCOUNT_LOCKED
            );

            return TransferResult.SOURCE_ACCOUNT_LOCKED;
        }

        if (to.isLocked()) {

            recordTransaction(
                    TransactionType.TRANSFER,
                    fromAccountNumber,
                    toAccountNumber,
                    amount,
                    TransactionStatus.ACCOUNT_LOCKED
            );

            return TransferResult.DESTINATION_ACCOUNT_LOCKED;
        }

        WithdrawResult result = from.withdraw(amount);

        if (result == WithdrawResult.INSUFFICIENT_FUNDS) {

            recordTransaction(
                    TransactionType.TRANSFER,
                    fromAccountNumber,
                    toAccountNumber,
                    amount,
                    TransactionStatus.INSUFFICIENT_FUNDS
            );

            return TransferResult.INSUFFICIENT_FUNDS;
        }

        to.deposit(amount);

        Transaction transaction = new Transaction(
                TransactionType.TRANSFER,
                fromAccountNumber,
                toAccountNumber,
                amount,
                TransactionStatus.SUCCESS
        );

        transferRepository.transfer(from, to, transaction);

        return TransferResult.SUCCESS;
    }

    public BankAccount findAccount(String accountNumber) {
        return accountRepository.findByNumber(accountNumber);
    }

    public List<BankAccount> getAccounts() {
        return accountRepository.findAll();
    }

    public List<Transaction> getTransactions() {
        return transactionRepository.findAll();
    }

    // Uses a database COUNT query instead of loading every account into memory.
    public int numberOfAccounts() {
        return accountRepository.count();
    }

    // Transaction repository exceptions propagate to the service instead of being silently swallowed.
    private void recordTransaction(TransactionType type,
                                   String source,
                                   String destination,
                                   BigDecimal amount,
                                   TransactionStatus status) {
        transactionRepository.save(
                new Transaction(
                        type,
                        source,
                        destination,
                        amount,
                        status
                )
        );
    }

    private boolean isValidAccountNumber(String accountNumber) {
        return accountNumber != null
                && !accountNumber.isBlank()
                && accountNumber.length() <= 20;
    }
}
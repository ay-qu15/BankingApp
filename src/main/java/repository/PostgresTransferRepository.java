package repository;

import database.DatabaseConnection;
import model.BankAccount;
import model.Transaction;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class PostgresTransferRepository implements TransferRepository {

    // Transfer is executed inside one database transaction so debit, credit,
    // and transaction logging are atomic.

    @Override
    public void transfer(BankAccount from,
                         BankAccount to,
                         Transaction transaction) {

        String updateAccountSql =
                "UPDATE accounts SET balance = ?, " +
                        "failed_withdrawal_attempts = ?, " +
                        "locked = ? " +
                        "WHERE account_number = ?";

        String insertTransactionSql =
                "INSERT INTO transactions " +
                        "(transaction_type, source_account, destination_account, " +
                        "amount, transaction_time, status) " +
                        "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection()) {

            // Use the strictest transaction isolation level to prevent
            // concurrent transfers from causing inconsistent account balances.
            connection.setTransactionIsolation(
                    Connection.TRANSACTION_SERIALIZABLE
            );
            connection.setAutoCommit(false);

            try (PreparedStatement updateAccount =
                         connection.prepareStatement(updateAccountSql);
                 PreparedStatement insertTransaction =
                         connection.prepareStatement(insertTransactionSql)) {

                // Update source account
                updateAccount.setBigDecimal(1, from.getBalance());
                updateAccount.setInt(2, from.getFailedWithdrawalAttempts());
                updateAccount.setBoolean(3, from.isLocked());
                updateAccount.setString(4, from.getAccountNumber());
                updateAccount.executeUpdate();

                // Update destination account
                updateAccount.setBigDecimal(1, to.getBalance());
                updateAccount.setInt(2, to.getFailedWithdrawalAttempts());
                updateAccount.setBoolean(3, to.isLocked());
                updateAccount.setString(4, to.getAccountNumber());
                updateAccount.executeUpdate();

                // Record transaction
                insertTransaction.setString(
                        1,
                        transaction.getType().name()
                );
                insertTransaction.setString(
                        2,
                        transaction.getSourceAccount()
                );
                insertTransaction.setString(
                        3,
                        transaction.getDestinationAccount()
                );
                insertTransaction.setBigDecimal(
                        4,
                        transaction.getAmount()
                );
                insertTransaction.setTimestamp(
                        5,
                        java.sql.Timestamp.valueOf(
                                transaction.getTimestamp()
                        )
                );
                insertTransaction.setString(
                        6,
                        transaction.getStatus().name()
                );

                insertTransaction.executeUpdate();

                // Everything succeeded
                connection.commit();

            } catch (SQLException e) {

                try {
                    connection.rollback();
                } catch (SQLException rollbackException) {
                    e.addSuppressed(rollbackException);
                }

                throw new RuntimeException("Failed to complete transfer", e);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to complete transfer", e);
        }
    }
}
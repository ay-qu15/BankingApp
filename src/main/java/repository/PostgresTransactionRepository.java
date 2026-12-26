package repository;

import database.DatabaseConnection;
import model.Transaction;
import model.TransactionStatus;
import model.TransactionType;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class PostgresTransactionRepository implements TransactionRepository {

    // Uses the centralized database connection pool instead of storing database configuration locally.

    @Override
    public void save(Transaction transaction) {
        String sql = "INSERT INTO transactions (transaction_type, source_account, " +
                "destination_account, amount, transaction_time, status)" +
                " VALUES(?, ?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, transaction.getType().name());
            statement.setString(2, transaction.getSourceAccount());
            statement.setString(3, transaction.getDestinationAccount());
            statement.setBigDecimal(4, transaction.getAmount());
            statement.setTimestamp(5, Timestamp.valueOf(transaction.getTimestamp()));
            statement.setString(6, transaction.getStatus().name());

            statement.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to save transaction", e);
        }
    }

    @Override
    public Transaction findById(long transactionId) {

        String sql = """
                SELECT transaction_id,
                       transaction_type,
                       source_account,
                       destination_account,
                       amount,
                       transaction_time,
                       status
                FROM transactions
                WHERE transaction_id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, transactionId);

            try (ResultSet rs = statement.executeQuery()) {

                if (rs.next()) {
                    return mapRow(rs);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to find transaction", e);
        }

        return null;
    }

    @Override
    public List<Transaction> findAll() {
        String sql = """
                SELECT transaction_id,
                       transaction_type,
                       source_account,
                       destination_account,
                       amount,
                       transaction_time,
                       status
                FROM transactions
                """;

        List<Transaction> list = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                list.add(mapRow(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to find transactions", e);
        }

        return list;
    }

    @Override
    public List<Transaction> findByAccount(String accountNumber) {
        String sql = """
                SELECT transaction_id,
                       transaction_type,
                       source_account,
                       destination_account,
                       amount,
                       transaction_time,
                       status
                FROM transactions
                WHERE source_account = ? OR destination_account = ?
                """;

        List<Transaction> list = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, accountNumber);
            statement.setString(2, accountNumber);

            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Failed to find transactions for account " + accountNumber,
                    e
            );
        }

        return list;
    }

    private Transaction mapRow(ResultSet rs) throws SQLException {
        return new Transaction(
                rs.getLong("transaction_id"),
                TransactionType.valueOf(rs.getString("transaction_type")),
                rs.getString("source_account"),
                rs.getString("destination_account"),
                rs.getBigDecimal("amount"),
                rs.getTimestamp("transaction_time").toLocalDateTime(),
                TransactionStatus.valueOf(rs.getString("status"))
        );
    }
}
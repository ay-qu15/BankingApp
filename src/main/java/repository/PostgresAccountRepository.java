package repository;

import database.DatabaseConnection;
import model.BankAccount;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PostgresAccountRepository implements AccountRepository {

    @Override
    public void save(BankAccount account) {
        String sql = """
            INSERT INTO accounts (
                account_number,
                account_holder_name,
                balance,
                failed_withdrawal_attempts,
                locked
            )
            VALUES (?, ?, ?, ?, ?)
            """;

        // Persists the complete account state when creating a new account.
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, account.getAccountNumber());
            statement.setString(2, account.getAccountHolderName());
            statement.setBigDecimal(3, account.getBalance());
            statement.setInt(4, account.getFailedWithdrawalAttempts());
            statement.setBoolean(5, account.isLocked());

            statement.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to save account", e);
        }
    }

    @Override
    public BankAccount findByNumber(String accountNumber) {

        // Explicitly selects the columns required to reconstruct a BankAccount.
        String sql = """
            SELECT account_number,
                   account_holder_name,
                   balance,
                   failed_withdrawal_attempts,
                   locked
            FROM accounts
            WHERE account_number = ?
            """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            statement.setString(1, accountNumber);

            if (rs.next()) {
                return mapRow(rs);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to find account", e);
        }

        return null;
    }

    @Override
    public List<BankAccount> findAll() {

        // Explicitly selects the columns required to reconstruct a BankAccount.
        String sql = """
            SELECT account_number,
                   account_holder_name,
                   balance,
                   failed_withdrawal_attempts,
                   locked
            FROM accounts
            """;

        List<BankAccount> list = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                list.add(mapRow(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to find accounts", e);
        }

        return list;
    }

    @Override
    public void delete(String accountNumber) {
        String sql = "DELETE FROM accounts WHERE account_number = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, accountNumber);

            statement.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete account", e);
        }
    }

    @Override
    public void update(BankAccount account) {
        String sql = """
            UPDATE accounts
            SET balance = ?,
                failed_withdrawal_attempts = ?,
                locked = ?
            WHERE account_number = ?
            """;

        // Persists balance and lock state whenever an account is modified.
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setBigDecimal(1, account.getBalance());
            statement.setInt(2, account.getFailedWithdrawalAttempts());
            statement.setBoolean(3, account.isLocked());
            statement.setString(4, account.getAccountNumber());

            statement.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to update account", e);
        }
    }

    // Maps a database row to a BankAccount object.
    private BankAccount mapRow(ResultSet rs) throws SQLException {
        return new BankAccount(
                rs.getString("account_number"),
                rs.getString("account_holder_name"),
                rs.getBigDecimal("balance"),
                rs.getInt("failed_withdrawal_attempts"),
                rs.getBoolean("locked")
        );
    }

    @Override
    public int count() {
        String sql = "SELECT COUNT(*) FROM accounts";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }

            return 0;

        } catch (SQLException e) {
            throw new RuntimeException("Failed to count accounts", e);
        }
    }
}
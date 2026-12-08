package campusbank.atm.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import campusbank.atm.model.Account;
import campusbank.atm.service.PinHasher;

public class AccountDao {

    public Account findByCredentials(String number, String pin) throws SQLException {
        String sql = "SELECT account_id,account_number,customer_name,balance FROM accounts "
                   + "WHERE account_number=? AND pin_hash=?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, number);
            p.setString(2, PinHasher.sha256(pin));
            try (ResultSet r = p.executeQuery()) {
                if (r.next()) {
                    return toAccount(r);
                }
            }
        }
        return null;
    }

    public Account findById(int id) throws SQLException {
        String sql = "SELECT account_id,account_number,customer_name,balance FROM accounts "
                   + "WHERE account_id=?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, id);
            try (ResultSet r = p.executeQuery()) {
                if (r.next()) {
                    return toAccount(r);
                }
            }
        }
        return null;
    }

    // Reads AND locks the row, using the service's connection (same transaction).
    // Another ATM calling this for the same account waits until we commit or roll back.
    public Account findByIdForUpdate(Connection c, int id) throws SQLException {
        String sql = "SELECT account_id,account_number,customer_name,balance FROM accounts "
                   + "WHERE account_id=? FOR UPDATE";
        try (PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, id);
            try (ResultSet r = p.executeQuery()) {
                if (r.next()) {
                    return toAccount(r);
                }
            }
        }
        return null;
    }

    // Uses the service's connection, so it is part of the same transaction.
    public void updateBalance(Connection c, int id, BigDecimal newBalance) throws SQLException {
        String sql = "UPDATE accounts SET balance=? WHERE account_id=?";
        try (PreparedStatement p = c.prepareStatement(sql)) {
            p.setBigDecimal(1, newBalance);
            p.setInt(2, id);
            p.executeUpdate();
        }
    }

    private Account toAccount(ResultSet r) throws SQLException {
        return new Account(r.getInt("account_id"), r.getString("account_number"),
                r.getString("customer_name"), r.getBigDecimal("balance"));
    }
}

package campusbank.atm.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import campusbank.atm.model.BankTransaction;

public class TransactionDao {

    // Uses the service's connection, so it is part of the same transaction.
    public void insert(Connection c, int accountId, String type, BigDecimal amount,
                       BigDecimal balanceAfter) throws SQLException {
        String sql = "INSERT INTO transactions (account_id,transaction_type,amount,balance_after) "
                   + "VALUES (?,?,?,?)";
        try (PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, accountId);
            p.setString(2, type);
            p.setBigDecimal(3, amount);
            p.setBigDecimal(4, balanceAfter);
            p.executeUpdate();
        }
    }

    // Newest first
    public List<BankTransaction> findRecentByAccountId(int accountId) throws SQLException {
        String sql = "SELECT transaction_id,transaction_type,amount,balance_after,transaction_time "
                   + "FROM transactions WHERE account_id=? "
                   + "ORDER BY transaction_id DESC";
        List<BankTransaction> list = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, accountId);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    list.add(new BankTransaction(
                            r.getLong("transaction_id"),
                            r.getString("transaction_type"),
                            r.getBigDecimal("amount"),
                            r.getBigDecimal("balance_after"),
                            r.getTimestamp("transaction_time").toLocalDateTime()));
                }
            }
        }
        return list;
    }
}

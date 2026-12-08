package campusbank.atm.service;

import campusbank.atm.dao.AccountDao;
import campusbank.atm.dao.DatabaseConnection;
import campusbank.atm.dao.TransactionDao;
import campusbank.atm.model.Account;
import campusbank.atm.model.BankTransaction;
import campusbank.atm.model.Login;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class AtmService {
    // Slows each transaction down so the demo can show "Processing..."
    // and the second ATM waiting for the lock. Set to 0 to turn off.
    private static final int DEMO_DELAY_MS = 1500;

    private final AccountDao accounts = new AccountDao();
    // creating an object of AccountDao class.
    private final TransactionDao transactions = new TransactionDao();

    public Account login(Login login) throws SQLException {
        return accounts.findByCredentials(login.getAcctNo(), login.getPin());
    }

    public Account getAccount(int id) throws SQLException {
        return accounts.findById(id);
    }

    public List<BankTransaction> getRecentTransactions(int id) throws SQLException {
        return transactions.findRecentByAccountId(id);
    }

    public Account deposit(int id, BigDecimal amount) throws SQLException {
        return process(id, amount, "DEPOSIT");
    }

    public Account withdraw(int id, BigDecimal amount) throws SQLException {
        return process(id, amount, "WITHDRAWAL");
    }

    private Account process(int id, BigDecimal amount, String type) throws SQLException {
        validate(amount);

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // Lock the row with THIS connection. A second ATM waits here.
                Account current = accounts.findByIdForUpdate(conn, id);
                if (current == null) {
                    throw new IllegalArgumentException("Account not found.");
                }

                pauseForDemo();

                BigDecimal newBalance;
                if ("DEPOSIT".equals(type)) {
                    newBalance = current.getBalance().add(amount);
                } else {
                    if (current.getBalance().compareTo(amount) < 0) {
                        throw new IllegalArgumentException(
                                "Insufficient funds. Available balance: $" + current.getBalance());
                    }
                    newBalance = current.getBalance().subtract(amount);
                }

                accounts.updateBalance(conn, id, newBalance);
                transactions.insert(conn, id, type, amount, newBalance);

                conn.commit();
                return new Account(current.getAccountId(), current.getAccountNumber(),
                        current.getCustomerName(), newBalance);
            } catch (SQLException e) {
                conn.rollback(); // undo the update and the insert
                throw e;
            } catch (RuntimeException e) {
                conn.rollback(); // e.g. insufficient funds
                throw e;
            }
        }
    }

    private void validate(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }
        if (amount.scale() > 2) {
            throw new IllegalArgumentException("Use no more than 2 decimal places.");
        }
    }

    private void pauseForDemo() {
        try {
            Thread.sleep(DEMO_DELAY_MS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}

package campusbank.atm;

import java.math.BigDecimal;
import java.sql.SQLException;

import campusbank.atm.service.AtmService;

// Console test: two ATMs withdraw from the same account at the same time.
// Reset Bob's balance to 1000.00 before running (see the SQL script).
public class ConcurrencyTest {

    private static final AtmService service = new AtmService();

    public static void main(String[] args) throws SQLException, InterruptedException {
        int accountId = 2; // Bob Sample

        System.out.println("Starting balance: $" + service.getAccount(accountId).getBalance());
        System.out.println("Two ATMs will each try to withdraw $700.00");
        System.out.println("----------------------------------------");

        Thread atm1 = new Thread(() -> tryWithdraw("ATM-1", accountId, new BigDecimal("700.00")));
        Thread atm2 = new Thread(() -> tryWithdraw("ATM-2", accountId, new BigDecimal("700.00")));

        atm1.start();
        atm2.start();

        atm1.join(); // wait for both ATMs to finish
        atm2.join();

        System.out.println("----------------------------------------");
        System.out.println("Final balance: $" + service.getAccount(accountId).getBalance());
    }

    private static void tryWithdraw(String atmName, int accountId, BigDecimal amount) {
        System.out.println(atmName + " requests withdrawal of $" + amount);
        try {
            BigDecimal newBalance = service.withdraw(accountId, amount).getBalance();
            System.out.println(atmName + " SUCCESS. New balance: $" + newBalance);
        } catch (IllegalArgumentException e) {
            System.out.println(atmName + " REJECTED. " + e.getMessage());
        } catch (SQLException e) {
            System.out.println(atmName + " DATABASE ERROR. " + e.getMessage());
        }
    }
}

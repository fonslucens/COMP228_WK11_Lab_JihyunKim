package campusbank.atm.model;

import java.math.BigDecimal;

public class Account {
    private final int accountId;
    private final String accountNumber, customerName;
    private final BigDecimal balance;

    public Account(int accountId, String accountNumber, String customerName, BigDecimal balance) {
        if (balance == null || balance.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Balance cannot be negative.");
        }
        this.accountId = accountId;
        this.accountNumber = accountNumber;
        this.customerName = customerName;
        this.balance = balance;
    }

    public int getAccountId() {
        return accountId;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getCustomerName() {
        return customerName;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    // Shows only the last 4 digits, e.g. ******3456
    public String getMaskedNumber() {
        int length = accountNumber.length();
        if (length <= 4) {
            return accountNumber;
        }
        return "******" + accountNumber.substring(length - 4);
    }
}

# CampusBank ATM Banking Simulator

COMP228 Lab - Jihyun Kim

GitHub: https://github.com/fonslucens/COMP228_WK11_Lab_JihyunKim

A JavaFX desktop ATM simulator for a fictional bank. A user can log in with an
account number and PIN, check the balance, deposit, withdraw, and view
transaction history. Database work runs on background threads so the window
does not freeze. Educational simulation only: all accounts are fictional.

## Software Versions

| Software | Version |
|---|---|
| Java (JDK) | 25 |
| JavaFX SDK | 25.0.5.1 |
| MySQL Server | 8.0.46 |
| MySQL Connector/J | 9.7.0 |
| IDE | Eclipse |

## Project Structure

```
src/
  module-info.java
  campusbank/atm/
    MainApp.java            JavaFX screens (login, dashboard, history table)
    ConcurrencyTest.java    two threads withdraw from the same account
    model/                  Account, Login, BankTransaction
    dao/                    DatabaseConnection, AccountDao, TransactionDao
    service/                AtmService (validation, transactions), PinHasher
database/
  campus_atm_db.sql         creates the database, tables and sample accounts
```

## Setup

### 1. Database
1. Open MySQL Workbench.
2. Open and run `database/campus_atm_db.sql`.
   It creates the database `campus_atm_db` with two tables
   (`accounts`, `transactions`) and two sample accounts.
3. If your MySQL user or password is different, change them in
   `src/campusbank/atm/dao/DatabaseConnection.java`:

```java
private static final String URL = "jdbc:mysql://localhost:3306/campus_atm_db";
private static final String USER = "root";
private static final String PASSWORD = "class123";
```

### 2. Eclipse Build Path
The library paths in `.classpath` point to my computer, so please add them again:

1. Right-click the project > Build Path > Configure Build Path > Libraries.
2. **Modulepath**: Add External JARs > all JAR files in `javafx-sdk-25.0.5.1/lib`.
3. **Classpath**: Add External JARs > `mysql-connector-j-9.7.0.jar`.
4. Apply and Close.

### 3. Run
- Right-click `MainApp.java` > Run As > Java Application.
- **macOS only:** if the window does not appear, open Run Configurations >
  MainApp > Arguments and uncheck
  "Use the -XstartOnFirstThread argument when launching with SWT".

## Sample Test Accounts (fictional)

| Customer | Account Number | PIN | Starting Balance |
|---|---|---|---|
| Alice Test | 1000123456 | 1234 | $1000.00 |
| Bob Sample | 1000654321 | 5678 | $500.00 |

PINs are stored in the database as SHA-256 hashes, not as plain text.

## Features

- Login: account number and PIN are checked in the `Login` model
  (not empty, digits only, 4-digit PIN), then compared with the database.
- Dashboard: customer name, masked account number (`******3456`), balance.
- Deposit / Withdraw: positive amounts with at most 2 decimal places.
  Withdrawals larger than the balance are rejected.
- Transaction history: newest first, in a TableView.
- Status messages: Processing..., success, and error messages.

## Multithreading

Every database action runs in a JavaFX `Task` started on a new `Thread`.
`call()` runs in the background, and `setOnSucceeded` / `setOnFailed` update
the screen on the JavaFX Application Thread. Buttons are disabled while a task
is running to stop double submissions.

Each deposit or withdrawal waits 1.5 seconds on purpose (`DEMO_DELAY_MS` in
`AtmService`) so the "Processing..." status and the waiting ATM can be seen in
the demo. Set it to `0` to turn it off.

## Data Integrity and Concurrency Test

A deposit or withdrawal is one database transaction:

1. `setAutoCommit(false)`
2. `SELECT ... FOR UPDATE` locks the account row
3. check the balance
4. `UPDATE` the balance
5. `INSERT` the transaction row
6. `commit()`, or `rollback()` if anything fails

To run the concurrency test:

1. Reset Bob's balance in MySQL Workbench:
   ```sql
   UPDATE campus_atm_db.accounts SET balance = 1000.00 WHERE account_number = '1000654321';
   ```
2. Run `ConcurrencyTest.java` (Run As > Java Application).
3. Two threads try to withdraw $700.00 at the same time. Only one succeeds,
   and the final balance is $300.00, never negative.

## Submission Files

- `Explanation_JihyunKim.docx` - where threads are used, how the UI stays
  responsive, and how database consistency is protected.
- `screenshots/`

| File | What it shows |
|---|---|
| `01_login_invalid_pin.png` | Login screen with a wrong PIN message |
| `02_dashboard.png` | Dashboard after login (Alice, $1000.00) |
| `03_deposit.png` | Deposit of $50.00, balance $1050.00 |
| `04_withdrawal.png` | Withdrawal of $30.00, balance $1020.00 |
| `05_insufficient_funds.png` | Withdrawal larger than the balance is rejected |
| `06_invalid_amount.png` | Amount "abc" is rejected |
| `07_transaction_history.png` | Transaction history, newest first |
| `08_processing_buttons_disabled.png` | "Processing..." with buttons disabled |
| `09_database_unavailable.png` | MySQL stopped: friendly error, window still works |
| `10_concurrency_test.png` | Concurrency test: $1000.00 start, one $700.00 withdrawal succeeds, final $300.00 |
| `11_sql_script_run.png` | `campus_atm_db.sql` run in MySQL Workbench |

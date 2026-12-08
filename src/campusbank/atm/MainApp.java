package campusbank.atm;

import campusbank.atm.model.Account;
import campusbank.atm.model.BankTransaction;
import campusbank.atm.model.Login;
import campusbank.atm.service.AtmService;

import javafx.application.Application;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class MainApp extends Application {
    private final AtmService service = new AtmService();

    private Stage stage;
    private Account account;
    private Label status;

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        stage.setTitle("CampusBank ATM Simulator");
        showLogin();
        stage.show();
    }

    private void showLogin() {
        Label title = new Label("CampusBank ATM");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        TextField accountField = new TextField();
        accountField.setPromptText("Account Number");

        PasswordField pinField = new PasswordField();
        pinField.setPromptText("PIN");

        Button loginBtn = new Button("Login");
        loginBtn.setMaxWidth(Double.MAX_VALUE);

        ProgressIndicator progress = new ProgressIndicator();
        progress.setVisible(false);
        progress.setMaxSize(24, 24);

        status = new Label();
        status.setStyle("-fx-text-fill: red;");

        loginBtn.setOnAction(e -> {
            Login login;
            try {
                login = new Login(accountField.getText(), pinField.getText());
            } catch (IllegalArgumentException ex) {
                status.setText(ex.getMessage());
                return;
            }
            loginBtn.setDisable(true);
            progress.setVisible(true);
            status.setText("Processing...");

            Task<Account> task = new Task<>() {
                @Override
                protected Account call() throws Exception {
                    return service.login(login);
                }
            };

            task.setOnSucceeded(ev -> {
                loginBtn.setDisable(false);
                progress.setVisible(false);
                Account loggedIn = task.getValue();
                if (loggedIn != null) {
                    this.account = loggedIn;
                    showDashboard();
                } else {
                    status.setText("Invalid account number or PIN.");
                }
            });

            task.setOnFailed(ev -> {
                loginBtn.setDisable(false);
                progress.setVisible(false);
                status.setText(error(task.getException()));
            });

            runTask(task);
        });

        VBox root = new VBox(12, title, accountField, pinField, loginBtn, progress, status);
        root.setPadding(new Insets(24));
        root.setAlignment(Pos.CENTER);

        stage.setScene(new Scene(root, 360, 300));
    }

    private void showDashboard() {
        Label welcome = new Label("Welcome, " + account.getCustomerName()
                + " (" + account.getMaskedNumber() + ")");
        welcome.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        Label balanceLabel = new Label();
        balanceLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        updateBalance(balanceLabel);

        TextField amountField = new TextField();
        amountField.setPromptText("Enter amount");

        Button depBtn = new Button("Deposit");
        Button wdBtn = new Button("Withdraw");
        Button refBtn = new Button("Refresh Balance");
        Button histBtn = new Button("Load History");
        Button logoutBtn = new Button("Logout");

        ProgressIndicator progress = new ProgressIndicator();
        progress.setVisible(false);
        progress.setMaxSize(24, 24);

        status = new Label();
        TableView<BankTransaction> table = createHistoryTable();

        depBtn.setOnAction(e -> moneyOperation(amountField, true, depBtn, wdBtn, refBtn, histBtn, balanceLabel, table, progress));
        wdBtn.setOnAction(e -> moneyOperation(amountField, false, depBtn, wdBtn, refBtn, histBtn, balanceLabel, table, progress));
        refBtn.setOnAction(e -> refreshBalance(balanceLabel, refBtn, progress));
        histBtn.setOnAction(e -> loadHistory(table, histBtn, progress));
        logoutBtn.setOnAction(e -> {
            this.account = null;
            showLogin();
        });

        HBox actions = new HBox(8, amountField, depBtn, wdBtn, refBtn, histBtn, logoutBtn, progress);
        actions.setAlignment(Pos.CENTER_LEFT);

        VBox root = new VBox(12, welcome, balanceLabel, actions, status, table);
        root.setPadding(new Insets(20));

        stage.setScene(new Scene(root, 720, 480));
        loadHistory(table, histBtn, progress);
    }

    private TableView<BankTransaction> createHistoryTable() {
        TableView<BankTransaction> table = new TableView<>();

        TableColumn<BankTransaction, Long> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("transactionId"));

        TableColumn<BankTransaction, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(new PropertyValueFactory<>("transactionType"));

        TableColumn<BankTransaction, BigDecimal> amtCol = new TableColumn<>("Amount");
        amtCol.setCellValueFactory(new PropertyValueFactory<>("amount"));

        TableColumn<BankTransaction, BigDecimal> balCol = new TableColumn<>("Balance After");
        balCol.setCellValueFactory(new PropertyValueFactory<>("balanceAfter"));

        TableColumn<BankTransaction, LocalDateTime> timeCol = new TableColumn<>("Time");
        timeCol.setCellValueFactory(new PropertyValueFactory<>("transactionTime"));

        table.getColumns().addAll(idCol, typeCol, amtCol, balCol, timeCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        return table;
    }

    private void moneyOperation(TextField field, boolean isDeposit, Button dep, Button wd,
            Button ref, Button hist, Label balance, TableView<BankTransaction> table, ProgressIndicator progress) {
        BigDecimal amount;
        try {
            amount = new BigDecimal(field.getText().trim());
        } catch (NumberFormatException ex) {
            status.setText("Please enter a valid number.");
            return;
        }

        int id = account.getAccountId();
        setBusy(true, dep, wd, ref, hist, progress);
        status.setText("Processing...");

        Task<Account> task = new Task<>() {
            @Override
            protected Account call() throws Exception {
                return isDeposit
                        ? service.deposit(id, amount)
                        : service.withdraw(id, amount);
            }
        };

        task.setOnSucceeded(e -> {
            setBusy(false, dep, wd, ref, hist, progress);
            account = task.getValue();
            updateBalance(balance);
            field.clear();
            status.setText(isDeposit ? "Deposit successful." : "Withdrawal successful.");
            loadHistory(table, hist, progress);
        });

        task.setOnFailed(e -> {
            setBusy(false, dep, wd, ref, hist, progress);
            status.setText(error(task.getException()));
        });

        runTask(task);
    }

    private void refreshBalance(Label balance, Button button, ProgressIndicator progress) {
        int id = account.getAccountId();
        button.setDisable(true);
        progress.setVisible(true);

        Task<Account> task = new Task<>() {
            @Override
            protected Account call() throws Exception {
                return service.getAccount(id);
            }
        };

        task.setOnSucceeded(e -> {
            button.setDisable(false);
            progress.setVisible(false);
            account = task.getValue();
            updateBalance(balance);
        });

        task.setOnFailed(e -> {
            button.setDisable(false);
            progress.setVisible(false);
            status.setText(error(task.getException()));
        });

        runTask(task);
    }

    private void loadHistory(TableView<BankTransaction> table, Button button, ProgressIndicator progress) {
        int id = account.getAccountId();
        button.setDisable(true);
        progress.setVisible(true);

        Task<List<BankTransaction>> task = new Task<>() {
            @Override
            protected List<BankTransaction> call() throws Exception {
                return service.getRecentTransactions(id);
            }
        };

        task.setOnSucceeded(e -> {
            button.setDisable(false);
            progress.setVisible(false);
            table.getItems().setAll(task.getValue());
        });

        task.setOnFailed(e -> {
            button.setDisable(false);
            progress.setVisible(false);
            status.setText(error(task.getException()));
        });

        runTask(task);
    }

    private void setBusy(boolean busy, Button dep, Button wd, Button ref, Button hist, ProgressIndicator progress) {
        dep.setDisable(busy);
        wd.setDisable(busy);
        ref.setDisable(busy);
        hist.setDisable(busy);
        progress.setVisible(busy);
    }

    private void updateBalance(Label label) {
        label.setText("Current Balance: $" + account.getBalance());
    }

    private void runTask(Task<?> task) {
        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    private String error(Throwable t) {
        if (t instanceof SQLException) {
            return "Database is unavailable. Please try again later.";
        }
        if (t != null && t.getMessage() != null) {
            return t.getMessage();
        }
        return "An unexpected error occurred.";
    }

    public static void main(String[] args) {
        launch(args);
    }
}
package view;

import controller.AccountController;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import model.Account;
import model.Customer;
import model.Transaction;
import java.util.List;

public class AccountView {

    private final AccountController controller;
    private final Customer customer;
    private final Runnable onLogout;

    private final ListView<String> accountListView = new ListView<>();
    private final ListView<String> transactionListView = new ListView<>();
    private final Label messageLabel = new Label();
    private List<Account> currentAccounts = List.of();

    public AccountView(AccountController controller, Customer customer, Runnable onLogout) {
        this.controller = controller;
        this.customer = customer;
        this.onLogout = onLogout;
    }

    public Scene createScene(Stage stage) {
        Label headerLabel = new Label("Customer: " + customer.getFirstName() + " " + customer.getSurname()
                + " (" + customer.getCustomerId() + ")");
        headerLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        Button logoutBtn = new Button("Switch Customer / Logout");
        logoutBtn.setOnAction(e -> onLogout.run());

        HBox topBar = new HBox(15, headerLabel, logoutBtn);

        // Open Account section
        ComboBox<String> typeCombo = new ComboBox<>(
                FXCollections.observableArrayList("SAVINGS", "INVESTMENT", "CHEQUE"));
        typeCombo.setValue("SAVINGS");

        TextField accNumField = new TextField();
        accNumField.setPromptText("Account Number");

        TextField initAmountField = new TextField();
        initAmountField.setPromptText("Initial Deposit");

        TextField branchField = new TextField();
        branchField.setPromptText("Branch (default: Main)");

        TextField companyNameField = new TextField();
        companyNameField.setPromptText("Company Name (Cheque)");

        TextField companyAddrField = new TextField();
        companyAddrField.setPromptText("Company Address (Cheque)");

        Button openAccBtn = new Button("Open Account");
        openAccBtn.setOnAction(e -> {
            double initAmt = parseDoubleOrZero(initAmountField.getText());
            String result = controller.createAccount(
                    customer,
                    typeCombo.getValue(),
                    accNumField.getText(),
                    initAmt,
                    branchField.getText(),
                    companyNameField.getText(),
                    companyAddrField.getText()
            );
            if ("OK".equals(result)) {
                messageLabel.setText("Account created.");
                accNumField.clear();
                initAmountField.clear();
                companyNameField.clear();
                companyAddrField.clear();
                refreshAccounts();
            } else {
                messageLabel.setText(result);
            }
        });

        HBox createRow1 = new HBox(8, typeCombo, accNumField, initAmountField, branchField);
        HBox createRow2 = new HBox(8, companyNameField, companyAddrField, openAccBtn);

        // Account operations section
        accountListView.setPrefHeight(130);
        accountListView.getSelectionModel().selectedIndexProperty().addListener((obs, oldVal, newVal) -> {
            int idx = newVal.intValue();
            if (idx >= 0 && idx < currentAccounts.size()) {
                refreshTransactions(currentAccounts.get(idx).getAccountNumber());
            }
        });

        TextField amountField = new TextField();
        amountField.setPromptText("Amount");

        Button depositBtn = new Button("Deposit");
        Button withdrawBtn = new Button("Withdraw");
        Button interestBtn = new Button("Apply Interest");

        depositBtn.setOnAction(e -> runAccountAction("DEPOSIT", parseDoubleOrZero(amountField.getText())));
        withdrawBtn.setOnAction(e -> runAccountAction("WITHDRAW", parseDoubleOrZero(amountField.getText())));
        interestBtn.setOnAction(e -> runAccountAction("INTEREST", 0));

        HBox actionRow = new HBox(8, amountField, depositBtn, withdrawBtn, interestBtn);

        transactionListView.setPrefHeight(130);

        VBox root = new VBox(10,
                topBar,
                new Separator(),
                new Label("Open New Account:"),
                createRow1,
                createRow2,
                new Separator(),
                new Label("Your Accounts (select one to view transactions):"),
                accountListView,
                actionRow,
                new Label("Transaction History:"),
                transactionListView,
                messageLabel
        );
        root.setPadding(new Insets(16));

        refreshAccounts();
        stage.setTitle("CSE202 Banking — Accounts");
        return new Scene(root, 720, 560);
    }

    private void runAccountAction(String action, double amount) {
        int idx = accountListView.getSelectionModel().getSelectedIndex();
        if (idx < 0 || idx >= currentAccounts.size()) {
            messageLabel.setText("Please select an account first.");
            return;
        }
        String accNum = currentAccounts.get(idx).getAccountNumber();
        String result = switch (action) {
            case "DEPOSIT" -> controller.deposit(accNum, amount);
            case "WITHDRAW" -> controller.withdraw(accNum, amount);
            case "INTEREST" -> controller.applyMonthlyInterest(accNum);
            default -> "Unknown action.";
        };
        messageLabel.setText(result);
        refreshAccounts();
        accountListView.getSelectionModel().select(idx);
        refreshTransactions(accNum);
    }

    private void refreshAccounts() {
        currentAccounts = controller.getAccountsForCustomer(customer.getCustomerId());
        List<String> items = currentAccounts.stream()
                .map(a -> String.format("%s | %s | Balance: %.2f | Branch: %s",
                        a.getAccountNumber(),
                        a.getClass().getSimpleName(),
                        a.getBalance(),
                        a.getBranch()))
                .toList();
        accountListView.setItems(FXCollections.observableArrayList(items));
        if (!currentAccounts.isEmpty() && accountListView.getSelectionModel().getSelectedIndex() < 0) {
            accountListView.getSelectionModel().select(0);
            refreshTransactions(currentAccounts.get(0).getAccountNumber());
        } else if (currentAccounts.isEmpty()) {
            transactionListView.setItems(FXCollections.observableArrayList());
        }
    }

    private void refreshTransactions(String accountNumber) {
        List<Transaction> txs = controller.getTransactionsForAccount(accountNumber);
        List<String> items = txs.stream()
                .map(t -> String.format("[%s] %s: %.2f",
                        t.getTransactionId(),
                        t.getType(),
                        t.getAmount()))
                .toList();
        transactionListView.setItems(FXCollections.observableArrayList(items));
    }

    private double parseDoubleOrZero(String text) {
        try {
            return Double.parseDouble(text.trim());
        } catch (Exception ex) {
            return -1;
        }
    }
}
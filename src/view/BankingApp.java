package view;

import controller.AccountController;
import controller.LoginController;
import javafx.application.Application;
import javafx.stage.Stage;
import model.Customer;

public class BankingApp extends Application {

    private final LoginController loginController = new LoginController();
    private final AccountController accountController = new AccountController();

    @Override
    public void start(Stage primaryStage) {
        showLogin(primaryStage);
        primaryStage.show();
    }

    private void showLogin(Stage stage) {
        LoginView loginView = new LoginView(loginController, customer -> showAccounts(stage, customer));
        stage.setScene(loginView.createScene(stage));
    }

    private void showAccounts(Stage stage, Customer customer) {
        AccountView accountView = new AccountView(accountController, customer, () -> showLogin(stage));
        stage.setScene(accountView.createScene(stage));
    }

    public static void main(String[] args) {
        launch(args);
    }
}
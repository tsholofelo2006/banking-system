package view;

import controller.LoginController;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import model.Customer;
import java.util.function.Consumer;

public class LoginView {

    private final LoginController controller;
    private final Consumer<Customer> onLoginSuccess;

    public LoginView(LoginController controller, Consumer<Customer> onLoginSuccess) {
        this.controller = controller;
        this.onLoginSuccess = onLoginSuccess;
    }

    public Scene createScene(Stage stage) {
        Label titleLabel = new Label("CSE202 Banking System — Customer Login");
        titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        TextField loginIdField = new TextField();
        loginIdField.setPromptText("Enter Customer ID (e.g. C001)");

        Button loginBtn = new Button("Login");
        Label statusLabel = new Label();

        loginBtn.setOnAction(e -> {
            Customer customer = controller.loginById(loginIdField.getText());
            if (customer != null) {
                statusLabel.setText("");
                onLoginSuccess.accept(customer);
            } else {
                statusLabel.setText("Customer not found. Check ID or register below.");
            }
        });

        Label regTitle = new Label("New Customer Registration");
        regTitle.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

        TextField regIdField = new TextField();
        regIdField.setPromptText("New Customer ID");

        TextField firstNameField = new TextField();
        firstNameField.setPromptText("First Name");

        TextField surnameField = new TextField();
        surnameField.setPromptText("Surname");

        TextField addressField = new TextField();
        addressField.setPromptText("Address");

        Button registerBtn = new Button("Register & Continue");
        registerBtn.setOnAction(e -> {
            String result = controller.registerCustomer(
                    regIdField.getText(),
                    firstNameField.getText(),
                    surnameField.getText(),
                    addressField.getText()
            );
            if ("OK".equals(result)) {
                Customer created = controller.loginById(regIdField.getText());
                if (created != null) {
                    statusLabel.setText("");
                    onLoginSuccess.accept(created);
                }
            } else {
                statusLabel.setText(result);
            }
        });

        VBox root = new VBox(10,
                titleLabel,
                new Label("Existing Customer ID:"),
                loginIdField,
                loginBtn,
                new Separator(),
                regTitle,
                regIdField,
                firstNameField,
                surnameField,
                addressField,
                registerBtn,
                statusLabel
        );
        root.setPadding(new Insets(20));
        root.setAlignment(Pos.TOP_LEFT);

        stage.setTitle("CSE202 Banking — Login");
        return new Scene(root, 440, 480);
    }
}
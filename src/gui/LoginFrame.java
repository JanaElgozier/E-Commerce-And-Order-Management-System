package src.gui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import src.manager.AuthenticationManager;
import src.manager.UserManager;
import src.model.User;

import java.util.function.Consumer;

public class LoginFrame {

    private final Stage stage;
    private final AuthenticationManager authManager;
    private final UserManager userManager;
    private final Consumer<User> onLoginSuccess;

    private TextField usernameField;
    private PasswordField passwordField;
    private Label statusLabel;

    public LoginFrame(Stage stage,
                      AuthenticationManager authManager,
                      UserManager userManager,
                      Consumer<User> onLoginSuccess) {
        this.stage = stage;
        this.authManager = authManager;
        this.userManager = userManager;
        this.onLoginSuccess = onLoginSuccess;
    }

    public Scene createScene() {
        Label titleLabel = new Label("Sign In");
        titleLabel.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        Label subtitleLabel = new Label("Enter your credentials to access your account");
        subtitleLabel.setStyle("-fx-text-fill: #555555;");

        GridPane formGrid = new GridPane();
        formGrid.setHgap(10);
        formGrid.setVgap(12);
        formGrid.setAlignment(Pos.CENTER);

        Label usernameLabel = new Label("Username:");
        usernameField = new TextField();
        usernameField.setPromptText("Enter username");
        usernameField.setPrefWidth(220);

        Label passwordLabel = new Label("Password:");
        passwordField = new PasswordField();
        passwordField.setPromptText("Enter password");
        passwordField.setPrefWidth(220);

        formGrid.add(usernameLabel, 0, 0);
        formGrid.add(usernameField, 1, 0);
        formGrid.add(passwordLabel, 0, 1);
        formGrid.add(passwordField, 1, 1);

        statusLabel = new Label();
        statusLabel.setStyle("-fx-text-fill: #c62828; -fx-font-size: 12px;");

        Button loginButton = new Button("Login");
        loginButton.setDefaultButton(true);
        loginButton.setStyle("-fx-background-color: #1976d2; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 20;");
        loginButton.setOnAction(e -> handleLogin());

        Button clearButton = new Button("Clear");
        clearButton.setStyle("-fx-padding: 8 16;");
        clearButton.setOnAction(e -> {
            usernameField.clear();
            passwordField.clear();
            statusLabel.setText("");
        });

        HBox buttonBar = new HBox(10, loginButton, clearButton);
        buttonBar.setAlignment(Pos.CENTER);

        VBox root = new VBox(14, titleLabel, subtitleLabel, formGrid, statusLabel, buttonBar);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(28));
        root.setStyle("-fx-background-color: #f7f9fc;");

        Scene scene = new Scene(root, 420, 300);
        stage.setTitle("Login");
        return scene;
    }

    private void handleLogin() {
        String username = usernameField.getText() == null ? "" : usernameField.getText().trim();
        String password = passwordField.getText() == null ? "" : passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            statusLabel.setText("Please enter both username and password.");
            return;
        }

        // Ensure authManager sees current users if new ones were added while logged out
        if (authManager.login(username, password)) {
            statusLabel.setText("");
            User loggedIn = authManager.getCurrentUser();
            if (onLoginSuccess != null) {
                onLoginSuccess.accept(loggedIn);
            }
        } else {
            statusLabel.setText("Invalid username or password.");
        }
    }

    public void resetFields() {
        if (usernameField != null) usernameField.clear();
        if (passwordField != null) passwordField.clear();
        if (statusLabel != null) statusLabel.setText("");
    }
}

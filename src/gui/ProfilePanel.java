
package gui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import manager.UserManager;
import model.User;

public class ProfilePanel extends VBox {

    private final UserManager userManager;
    private User currentUser;

    private final Label idValueLabel = new Label();
    private final Label roleValueLabel = new Label();
    private final TextField fullnameField = new TextField();
    private final TextField usernameField = new TextField();
    private final TextField emailField = new TextField();
    private final TextField phoneField = new TextField();
    private final PasswordField passwordField = new PasswordField();
    private final Label feedbackLabel = new Label();

    public ProfilePanel(UserManager userManager, User currentUser) {
        this.userManager = userManager;
        this.currentUser = currentUser;

        setSpacing(16);
        setPadding(new Insets(24));
        setStyle("-fx-background-color: #ffffff;");

        Label header = new Label("My Profile");
        header.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);

        idValueLabel.setStyle("-fx-font-weight: bold;");
        roleValueLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #1976d2;");

        fullnameField.setPrefWidth(260);
        usernameField.setPrefWidth(260);
        emailField.setPrefWidth(260);
        phoneField.setPrefWidth(260);
        passwordField.setPrefWidth(260);

        grid.add(new Label("User ID:"), 0, 0);
        grid.add(idValueLabel, 1, 0);

        grid.add(new Label("Role:"), 0, 1);
        grid.add(roleValueLabel, 1, 1);

        grid.add(new Label("Full Name:"), 0, 2);
        grid.add(fullnameField, 1, 2);

        grid.add(new Label("Username:"), 0, 3);
        grid.add(usernameField, 1, 3);

        grid.add(new Label("Email:"), 0, 4);
        grid.add(emailField, 1, 4);

        grid.add(new Label("Phone:"), 0, 5);
        grid.add(phoneField, 1, 5);

        grid.add(new Label("Password:"), 0, 6);
        grid.add(passwordField, 1, 6);

        Button saveButton = new Button("Save Changes");
        saveButton.setStyle("-fx-background-color: #2e7d32; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 18;");
        saveButton.setOnAction(e -> saveProfile());

        Button revertButton = new Button("Revert");
        revertButton.setStyle("-fx-padding: 8 14;");
        revertButton.setOnAction(e -> loadUserData());

        HBox actions = new HBox(10, saveButton, revertButton);
        actions.setAlignment(Pos.CENTER_LEFT);

        feedbackLabel.setStyle("-fx-font-size: 12px;");

        getChildren().addAll(header, grid, actions, feedbackLabel);
        loadUserData();
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
        feedbackLabel.setText("");
        loadUserData();
    }

    private void loadUserData() {
        if (currentUser == null) {
            idValueLabel.setText("-");
            roleValueLabel.setText("-");
            fullnameField.clear();
            usernameField.clear();
            emailField.clear();
            phoneField.clear();
            passwordField.clear();
            return;
        }
        idValueLabel.setText(currentUser.getId());
        roleValueLabel.setText(currentUser.getRole());
        fullnameField.setText(currentUser.getFullname());
        usernameField.setText(currentUser.getUsername());
        emailField.setText(currentUser.getEmail());
        phoneField.setText(currentUser.getPhone());
        passwordField.setText(currentUser.getPassword());
    }

    private void saveProfile() {
        if (currentUser == null) {
            feedbackLabel.setStyle("-fx-text-fill: #c62828;");
            feedbackLabel.setText("No active user.");
            return;
        }

        String fullname = fullnameField.getText().trim();
        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String password = passwordField.getText();

        if (fullname.isEmpty() || username.isEmpty() || password.isEmpty()) {
            feedbackLabel.setStyle("-fx-text-fill: #c62828;");
            feedbackLabel.setText("Full name, username, and password cannot be empty.");
            return;
        }

        boolean ok = userManager.updateProfile(currentUser, fullname, username, email, phone, password);

        if (!ok) {
            feedbackLabel.setStyle("-fx-text-fill: #c62828;");
            feedbackLabel.setText("Could not update profile (username may already be used).");
            return;
        }

        feedbackLabel.setStyle("-fx-text-fill: #2e7d32;");
        feedbackLabel.setText("Profile updated successfully.");
    }
}

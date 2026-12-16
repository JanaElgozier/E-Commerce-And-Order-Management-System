
package gui;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import manager.UserManager;
import model.Admin;
import model.Customer;
import model.Employee;
import model.User;

import java.util.List;
import java.util.Optional;

public class UserManagementPanel extends VBox {

    private final UserManager userManager;
    private User currentUser;

    private final ObservableList<User> tableItems = FXCollections.observableArrayList();
    private final TableView<User> userTable = new TableView<>(tableItems);

    private final TextField searchField = new TextField();
    private final TextField idField = new TextField();
    private final TextField fullnameField = new TextField();
    private final TextField usernameField = new TextField();
    private final TextField emailField = new TextField();
    private final TextField phoneField = new TextField();
    private final PasswordField passwordField = new PasswordField();
    private final ComboBox<String> roleComboBox = new ComboBox<>();
    private final Label statusLabel = new Label();

    private final Button addButton = new Button("Add User");
    private final Button updateButton = new Button("Update Selected");
    private final Button deleteButton = new Button("Delete Selected");
    private final Button clearButton = new Button("Clear Form");

    public UserManagementPanel(UserManager userManager, User currentUser) {
        this.userManager = userManager;
        this.currentUser = currentUser;

        setSpacing(14);
        setPadding(new Insets(20));
        setStyle("-fx-background-color: #ffffff;");

        Label header = new Label("User Management");
        header.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        HBox searchBar = buildSearchBar();
        setupTable();
        GridPane formGrid = buildFormGrid();
        HBox actionButtons = buildActionButtons();

        VBox.setVgrow(userTable, Priority.ALWAYS);
        getChildren().addAll(header, searchBar, userTable, formGrid, actionButtons, statusLabel);

        refreshTable(userManager.getUsers());
        applyPermissions();
    }

    public void setCurrentUser(User currentUser) {
        this.currentUser = currentUser;
        applyPermissions();
        refreshTable(userManager.getUsers());
    }

    private void applyPermissions() {
        boolean canManage = currentUser != null &&
                ("Admin".equalsIgnoreCase(currentUser.getRole()) ||
                        userManager.hasPermission(currentUser, "Manage_Users"));

        addButton.setDisable(!canManage);
        updateButton.setDisable(!canManage);
        deleteButton.setDisable(!canManage);

        if (!canManage) {
            statusLabel.setStyle("-fx-text-fill: #d84315;");
            statusLabel.setText("Read-only mode: Only Admin users can add, edit, or delete accounts.");
        } else {
            statusLabel.setStyle("-fx-text-fill: #2e7d32;");
            statusLabel.setText("");
        }
    }

    private HBox buildSearchBar() {
        searchField.setPromptText("Search by name, username, or role...");
        searchField.setPrefWidth(280);
        searchField.textProperty().addListener((obs, oldVal, newVal) -> handleSearch());

        Button searchBtn = new Button("Search");
        searchBtn.setOnAction(e -> handleSearch());

        Button resetBtn = new Button("Show All");
        resetBtn.setOnAction(e -> {
            searchField.clear();
            refreshTable(userManager.getUsers());
        });

        HBox box = new HBox(10, searchField, searchBtn, resetBtn);
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }

    private void setupTable() {
        TableColumn<User, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getId()));
        idCol.setPrefWidth(80);

        TableColumn<User, String> nameCol = new TableColumn<>("Full Name");
        nameCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getFullname()));
        nameCol.setPrefWidth(160);

        TableColumn<User, String> userCol = new TableColumn<>("Username");
        userCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getUsername()));
        userCol.setPrefWidth(130);

        TableColumn<User, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getEmail()));
        emailCol.setPrefWidth(180);

        TableColumn<User, String> phoneCol = new TableColumn<>("Phone");
        phoneCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getPhone()));
        phoneCol.setPrefWidth(120);

        TableColumn<User, String> roleCol = new TableColumn<>("Role");
        roleCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getRole()));
        roleCol.setPrefWidth(100);

        userTable.getColumns().add(idCol);
        userTable.getColumns().add(nameCol);
        userTable.getColumns().add(userCol);
        userTable.getColumns().add(emailCol);
        userTable.getColumns().add(phoneCol);
        userTable.getColumns().add(roleCol);
        userTable.setPrefHeight(220);

        userTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, selected) -> {
            if (selected != null) {
                populateForm(selected);
            }
        });
    }

    private GridPane buildFormGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(10, 0, 4, 0));

        roleComboBox.setItems(FXCollections.observableArrayList("Customer", "Employee", "Admin"));
        roleComboBox.setValue("Customer");

        grid.add(new Label("ID:"), 0, 0);
        grid.add(idField, 1, 0);

        grid.add(new Label("Full Name:"), 2, 0);
        grid.add(fullnameField, 3, 0);

        grid.add(new Label("Username:"), 0, 1);
        grid.add(usernameField, 1, 1);

        grid.add(new Label("Password:"), 2, 1);
        grid.add(passwordField, 3, 1);

        grid.add(new Label("Email:"), 0, 2);
        grid.add(emailField, 1, 2);

        grid.add(new Label("Phone:"), 2, 2);
        grid.add(phoneField, 3, 2);

        grid.add(new Label("Role:"), 0, 3);
        grid.add(roleComboBox, 1, 3);

        return grid;
    }

    private HBox buildActionButtons() {
        addButton.setStyle("-fx-background-color: #1976d2; -fx-text-fill: white; -fx-font-weight: bold;");
        addButton.setOnAction(e -> handleAddUser());

        updateButton.setStyle("-fx-background-color: #2e7d32; -fx-text-fill: white; -fx-font-weight: bold;");
        updateButton.setOnAction(e -> handleUpdateUser());

        deleteButton.setStyle("-fx-background-color: #c62828; -fx-text-fill: white; -fx-font-weight: bold;");
        deleteButton.setOnAction(e -> handleDeleteUser());

        clearButton.setOnAction(e -> clearForm());

        HBox box = new HBox(10, addButton, updateButton, deleteButton, clearButton);
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }

    private void handleSearch() {
        String keyword = searchField.getText() == null ? "" : searchField.getText().trim();
        if (keyword.isEmpty()) {
            refreshTable(userManager.getUsers());
        } else {
            refreshTable(userManager.search(currentUser, keyword));
        }
    }

    private void handleAddUser() {
        String id = idField.getText().trim();
        String fullname = fullnameField.getText().trim();
        String username = usernameField.getText().trim();
        String password = passwordField.getText();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String role = roleComboBox.getValue();

        if (id.isEmpty() || fullname.isEmpty() || username.isEmpty() || password.isEmpty()) {
            showError("ID, Full Name, Username, and Password are required.");
            return;
        }
        if (userManager.findById(id) != null) {
            showError("A user with ID '" + id + "' already exists.");
            return;
        }

        User newUser = createUserByRole(role, id, username, password, fullname, email, phone);
        if (!userManager.addUser(currentUser, newUser)) {
            showError("Could not add user (duplicate username/ID or access denied).");
            return;
        }
        refreshTable(userManager.getUsers());
        clearForm();
        showSuccess("User added.");
    }

    private void handleUpdateUser() {
        User selected = userTable.getSelectionModel().getSelectedItem();
        String targetId = selected != null ? selected.getId() : idField.getText().trim();

        if (targetId.isEmpty() || userManager.findById(targetId) == null) {
            showError("Select a user from the table to update.");
            return;
        }

        String fullname = fullnameField.getText().trim();
        String username = usernameField.getText().trim();
        String password = passwordField.getText();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();

        if (fullname.isEmpty() || username.isEmpty() || password.isEmpty()) {
            showError("Full Name, Username, and Password cannot be empty.");
            return;
        }

        if (!userManager.updateUser(currentUser, targetId, fullname, username, email, phone, password)) {
            showError("Could not update user (username already used or access denied).");
            return;
        }
        refreshTable(userManager.getUsers());
        showSuccess("User '" + targetId + "' updated.");
    }

    private void handleDeleteUser() {
        User selected = userTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Select a user from the table to delete.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("Delete User: " + selected.getUsername() + " (" + selected.getId() + ")?");
        confirm.setContentText("This action cannot be undone.");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            boolean deleted = userManager.deleteUser(currentUser, selected.getId());
            if (deleted) {
                refreshTable(userManager.getUsers());
                clearForm();
                showSuccess("User deleted.");
            } else {
                showError("Could not delete user.");
            }
        }
    }

    private User createUserByRole(String role, String id, String username, String password,
                                  String fullname, String email, String phone) {
        if ("Admin".equalsIgnoreCase(role)) {
            return new Admin(id, username, password, fullname, email, phone);
        } else if ("Employee".equalsIgnoreCase(role)) {
            return new Employee(id, username, password, fullname, email, phone);
        } else {
            return new Customer(id, username, password, fullname, email, phone);
        }
    }

    private void populateForm(User user) {
        idField.setText(user.getId());
        idField.setDisable(true);
        fullnameField.setText(user.getFullname());
        usernameField.setText(user.getUsername());
        passwordField.setText(user.getPassword());
        emailField.setText(user.getEmail());
        phoneField.setText(user.getPhone());
        roleComboBox.setValue(user.getRole());
        roleComboBox.setDisable(true);
    }

    private void clearForm() {
        userTable.getSelectionModel().clearSelection();
        idField.clear();
        idField.setDisable(false);
        fullnameField.clear();
        usernameField.clear();
        passwordField.clear();
        emailField.clear();
        phoneField.clear();
        roleComboBox.setValue("Customer");
        roleComboBox.setDisable(false);
    }

    public void refreshTable(List<User> users) {
        tableItems.setAll(users);
    }

    private void showError(String msg) {
        statusLabel.setStyle("-fx-text-fill: #c62828;");
        statusLabel.setText(msg);
    }

    private void showSuccess(String msg) {
        statusLabel.setStyle("-fx-text-fill: #2e7d32;");
        statusLabel.setText(msg);
    }
}

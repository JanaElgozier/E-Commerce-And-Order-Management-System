package gui;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import manager.CategoryManager;
import model.Category;

import java.util.List;

public class CategoryPanel extends VBox {

    private final CategoryManager categoryManager;
    private final ObservableList<Category> categoryList;

    private TextField txtId;
    private TextField txtName;
    private TextField txtDescription;
    private TextField txtSearch;
    private TableView<Category> table;

    public CategoryPanel(CategoryManager categoryManager) {
        this.categoryManager = categoryManager;
        this.categoryList = FXCollections.observableArrayList();

        setSpacing(15);
        setPadding(new Insets(20));

        Label title = new Label("Category Management");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        GridPane formGrid = new GridPane();
        formGrid.setHgap(10);
        formGrid.setVgap(10);

        txtId = new TextField();
        txtId.setPromptText("e.g. C101");

        txtName = new TextField();
        txtName.setPromptText("Enter category name");

        txtDescription = new TextField();
        txtDescription.setPromptText("Enter category description");

        formGrid.add(new Label("Category ID:"), 0, 0);
        formGrid.add(txtId, 1, 0);
        formGrid.add(new Label("Name:"), 0, 1);
        formGrid.add(txtName, 1, 1);
        formGrid.add(new Label("Description:"), 0, 2);
        formGrid.add(txtDescription, 1, 2);

        ColumnConstraints col1 = new ColumnConstraints(110);
        ColumnConstraints col2 = new ColumnConstraints(280);
        formGrid.getColumnConstraints().addAll(col1, col2);

        Button btnAdd = new Button("Add Category");
        Button btnUpdate = new Button("Update Category");
        Button btnDelete = new Button("Delete Category");
        Button btnClear = new Button("Clear");

        HBox buttonBox = new HBox(10, btnAdd, btnUpdate, btnDelete, btnClear);
        buttonBox.setAlignment(Pos.CENTER_LEFT);

        txtSearch = new TextField();
        txtSearch.setPromptText("Search by name or ID...");
        txtSearch.setPrefWidth(260);
        Button btnSearch = new Button("Search");
        Button btnReset = new Button("Show All");

        HBox searchBox = new HBox(10, new Label("Search:"), txtSearch, btnSearch, btnReset);
        searchBox.setAlignment(Pos.CENTER_LEFT);

        table = new TableView<>(categoryList);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<Category, String> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCategoryId()));

        TableColumn<Category, String> colName = new TableColumn<>("Name");
        colName.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getName()));

        TableColumn<Category, String> colDesc = new TableColumn<>("Description");
        colDesc.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDescription()));

        table.getColumns().add(colId);
        table.getColumns().add(colName);
        table.getColumns().add(colDesc);

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                txtId.setText(newSel.getCategoryId());
                txtId.setEditable(false);
                txtName.setText(newSel.getName());
                txtDescription.setText(newSel.getDescription());
            }
        });

        btnAdd.setOnAction(e -> handleAdd());
        btnUpdate.setOnAction(e -> handleUpdate());
        btnDelete.setOnAction(e -> handleDelete());
        btnClear.setOnAction(e -> clearFields());
        btnSearch.setOnAction(e -> handleSearch());
        btnReset.setOnAction(e -> {
            txtSearch.clear();
            loadData(categoryManager.getAllCategories());
        });

        getChildren().addAll(title, formGrid, buttonBox, new Separator(), searchBox, table);
        loadData(categoryManager.getAllCategories());
    }

    private void handleAdd() {
        String id = txtId.getText().trim();
        String name = txtName.getText().trim();
        String desc = txtDescription.getText().trim();

        if (id.isEmpty() || name.isEmpty() || desc.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Validation Error", "ID, Name, and Description are required.");
            return;
        }

        Category category = new Category(name, id, desc);
        if (categoryManager.addCategory(category)) {
            loadData(categoryManager.getAllCategories());
            clearFields();
            showAlert(Alert.AlertType.INFORMATION, "Success", "Category added successfully.");
        } else {
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to add category. ID may already exist.");
        }
    }

    private void handleUpdate() {
        String id = txtId.getText().trim();
        String name = txtName.getText().trim();
        String desc = txtDescription.getText().trim();

        if (id.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Selection Required", "Please select a category from the table first.");
            return;
        }

        if (categoryManager.updateCategory(id, name, desc)) {
            loadData(categoryManager.getAllCategories());
            clearFields();
            showAlert(Alert.AlertType.INFORMATION, "Success", "Category updated successfully.");
        } else {
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to update category. Check your inputs.");
        }
    }

    private void handleDelete() {
        String id = txtId.getText().trim();
        if (id.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Selection Required", "Please select a category to delete.");
            return;
        }

        if (categoryManager.deleteCategory(id)) {
            loadData(categoryManager.getAllCategories());
            clearFields();
            showAlert(Alert.AlertType.INFORMATION, "Success", "Category deleted successfully.");
        } else {
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to delete category.");
        }
    }

    private void handleSearch() {
        String keyword = txtSearch.getText().trim();
        if (keyword.isEmpty()) {
            loadData(categoryManager.getAllCategories());
        } else {
            loadData(categoryManager.searchCategories(keyword));
        }
    }

    private void loadData(List<Category> list) {
        categoryList.setAll(list);
    }

    private void clearFields() {
        txtId.clear();
        txtId.setEditable(true);
        txtName.clear();
        txtDescription.clear();
        table.getSelectionModel().clearSelection();
    }

    private void showAlert(Alert.AlertType type, String title, String msg) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
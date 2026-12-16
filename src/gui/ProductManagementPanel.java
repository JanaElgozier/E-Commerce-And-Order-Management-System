package gui;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.StringConverter;
import manager.CategoryManager;
import manager.ProductManager;
import model.Category;
import model.Product;

import java.util.ArrayList;
import java.util.List;

public class ProductManagementPanel extends VBox {

    private final ProductManager productManager;
    private final CategoryManager categoryManager;
    private final ObservableList<Product> productList;

    private TextField txtCode;
    private TextField txtName;
    private TextField txtDescription;
    private TextField txtPrice;
    private TextField txtQuantity;
    private ComboBox<Category> cmbCategory;

    private TextField txtSearch;
    private TextField txtMinPrice;
    private TextField txtMaxPrice;
    private ComboBox<Category> cmbFilterCategory;

    private TableView<Product> table;

    public ProductManagementPanel(ProductManager productManager, CategoryManager categoryManager) {
        this.productManager = productManager;
        this.categoryManager = categoryManager;
        this.productList = FXCollections.observableArrayList();

        setSpacing(15);
        setPadding(new Insets(20));

        Label title = new Label("Product Management");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        GridPane formGrid = new GridPane();
        formGrid.setHgap(12);
        formGrid.setVgap(10);

        txtCode = new TextField();
        txtCode.setPromptText("e.g. P101");

        txtName = new TextField();
        txtName.setPromptText("Product name");

        txtDescription = new TextField();
        txtDescription.setPromptText("Product description");

        txtPrice = new TextField();
        txtPrice.setPromptText("Price (> 0)");

        txtQuantity = new TextField();
        txtQuantity.setPromptText("Available quantity (>= 0)");

        cmbCategory = new ComboBox<>();
        cmbCategory.setPrefWidth(220);
        configureCategoryCombo(cmbCategory);

        formGrid.add(new Label("Product Code:"), 0, 0);
        formGrid.add(txtCode, 1, 0);
        formGrid.add(new Label("Name:"), 2, 0);
        formGrid.add(txtName, 3, 0);

        formGrid.add(new Label("Price:"), 0, 1);
        formGrid.add(txtPrice, 1, 1);
        formGrid.add(new Label("Quantity:"), 2, 1);
        formGrid.add(txtQuantity, 3, 1);

        formGrid.add(new Label("Category:"), 0, 2);
        formGrid.add(cmbCategory, 1, 2);
        formGrid.add(new Label("Description:"), 2, 2);
        formGrid.add(txtDescription, 3, 2);

        Button btnAdd = new Button("Add Product");
        Button btnUpdate = new Button("Update Product");
        Button btnDelete = new Button("Delete Product");
        Button btnClear = new Button("Clear");
        Button btnRefreshCats = new Button("Refresh Categories");

        HBox actionBox = new HBox(10, btnAdd, btnUpdate, btnDelete, btnClear, btnRefreshCats);
        actionBox.setAlignment(Pos.CENTER_LEFT);

        txtSearch = new TextField();
        txtSearch.setPromptText("Search name/code...");
        txtSearch.setPrefWidth(150);

        cmbFilterCategory = new ComboBox<>();
        cmbFilterCategory.setPrefWidth(150);
        cmbFilterCategory.setPromptText("All Categories");
        configureCategoryCombo(cmbFilterCategory);

        txtMinPrice = new TextField();
        txtMinPrice.setPromptText("Min Price");
        txtMinPrice.setPrefWidth(80);

        txtMaxPrice = new TextField();
        txtMaxPrice.setPromptText("Max Price");
        txtMaxPrice.setPrefWidth(80);

        Button btnFilter = new Button("Search / Filter");
        Button btnReset = new Button("Reset");

        HBox filterBox = new HBox(8,
                new Label("Search:"), txtSearch,
                new Label("Category:"), cmbFilterCategory,
                new Label("Price:"), txtMinPrice, new Label("-"), txtMaxPrice,
                btnFilter, btnReset
        );
        filterBox.setAlignment(Pos.CENTER_LEFT);

        table = new TableView<>(productList);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<Product, String> colCode = new TableColumn<>("Code");
        colCode.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getProductCode()));

        TableColumn<Product, String> colName = new TableColumn<>("Name");
        colName.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getName()));

        TableColumn<Product, String> colPrice = new TableColumn<>("Price");
        colPrice.setCellValueFactory(d -> new SimpleStringProperty(String.format("%.2f", d.getValue().getPrice())));

        TableColumn<Product, String> colQty = new TableColumn<>("Quantity");
        colQty.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getAvailableQuantity())));

        TableColumn<Product, String> colCat = new TableColumn<>("Category");
        colCat.setCellValueFactory(d -> {
            Category c = d.getValue().getCategory();
            return new SimpleStringProperty(c != null ? c.getName() : "N/A");
        });

        TableColumn<Product, String> colDesc = new TableColumn<>("Description");
        colDesc.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDescription()));

        table.getColumns().add(colCode);
        table.getColumns().add(colName);
        table.getColumns().add(colPrice);
        table.getColumns().add(colQty);
        table.getColumns().add(colCat);
        table.getColumns().add(colDesc);

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                txtCode.setText(newSel.getProductCode());
                txtCode.setEditable(false);
                txtName.setText(newSel.getName());
                txtDescription.setText(newSel.getDescription());
                txtPrice.setText(String.valueOf(newSel.getPrice()));
                txtQuantity.setText(String.valueOf(newSel.getAvailableQuantity()));
                cmbCategory.setValue(newSel.getCategory());
            }
        });

        btnAdd.setOnAction(e -> handleAdd());
        btnUpdate.setOnAction(e -> handleUpdate());
        btnDelete.setOnAction(e -> handleDelete());
        btnClear.setOnAction(e -> clearFields());
        btnRefreshCats.setOnAction(e -> refreshCategories());
        btnFilter.setOnAction(e -> handleFilter());
        btnReset.setOnAction(e -> {
            txtSearch.clear();
            txtMinPrice.clear();
            txtMaxPrice.clear();
            cmbFilterCategory.setValue(null);
            loadTableData(productManager.getAllProducts());
        });

        getChildren().addAll(title, formGrid, actionBox, new Separator(), filterBox, table);

        refreshCategories();
        loadTableData(productManager.getAllProducts());
    }

    private void configureCategoryCombo(ComboBox<Category> combo) {
        combo.setConverter(new StringConverter<Category>() {
            @Override
            public String toString(Category c) {
                return c == null ? "" : c.getName();
            }

            @Override
            public Category fromString(String string) {
                return null;
            }
        });
    }

    public void refreshCategories() {
        List<Category> cats = categoryManager.getAllCategories();
        cmbCategory.setItems(FXCollections.observableArrayList(cats));
        cmbFilterCategory.setItems(FXCollections.observableArrayList(cats));
    }

    private void handleAdd() {
        try {
            String code = txtCode.getText().trim();
            String name = txtName.getText().trim();
            String desc = txtDescription.getText().trim();
            double price = Double.parseDouble(txtPrice.getText().trim());
            int qty = Integer.parseInt(txtQuantity.getText().trim());
            Category cat = cmbCategory.getValue();

            Product product = new Product(name, code, desc, cat, price, qty);
            if (productManager.addProduct(product)) {
                loadTableData(productManager.getAllProducts());
                clearFields();
                showAlert(Alert.AlertType.INFORMATION, "Success", "Product added successfully.");
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to add product. Check inputs or duplicate code.");
            }
        } catch (NumberFormatException ex) {
            showAlert(Alert.AlertType.WARNING, "Invalid Input", "Price and Quantity must be valid numbers.");
        }
    }

    private void handleUpdate() {
        try {
            String code = txtCode.getText().trim();
            if (code.isEmpty()) {
                showAlert(Alert.AlertType.WARNING, "Selection Required", "Please select a product from the table.");
                return;
            }
            String name = txtName.getText().trim();
            String desc = txtDescription.getText().trim();
            double price = Double.parseDouble(txtPrice.getText().trim());
            int qty = Integer.parseInt(txtQuantity.getText().trim());
            Category cat = cmbCategory.getValue();

            if (productManager.updateProduct(code, name, desc, price, qty, cat)) {
                loadTableData(productManager.getAllProducts());
                clearFields();
                showAlert(Alert.AlertType.INFORMATION, "Success", "Product updated successfully.");
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to update product. Check your inputs.");
            }
        } catch (NumberFormatException ex) {
            showAlert(Alert.AlertType.WARNING, "Invalid Input", "Price and Quantity must be valid numbers.");
        }
    }

    private void handleDelete() {
        String code = txtCode.getText().trim();
        if (code.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Selection Required", "Please select a product to delete.");
            return;
        }

        if (productManager.deleteProduct(code)) {
            loadTableData(productManager.getAllProducts());
            clearFields();
            showAlert(Alert.AlertType.INFORMATION, "Success", "Product deleted successfully.");
        } else {
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to delete product.");
        }
    }

    private void handleFilter() {
        try {
            String keyword = txtSearch.getText().trim().toLowerCase();
            Category selectedCat = cmbFilterCategory.getValue();
            String minStr = txtMinPrice.getText().trim();
            String maxStr = txtMaxPrice.getText().trim();

            Double min = minStr.isEmpty() ? null : Double.parseDouble(minStr);
            Double max = maxStr.isEmpty() ? null : Double.parseDouble(maxStr);

            List<Product> baseList;
            if (selectedCat != null) {
                baseList = productManager.getProductsByCategory(selectedCat.getCategoryId());
            } else if (!keyword.isEmpty()) {
                baseList = productManager.searchProducts(keyword);
            } else if (min != null && max != null) {
                baseList = productManager.searchByPriceRange(min, max);
            } else {
                baseList = productManager.getAllProducts();
            }

            List<Product> filtered = new ArrayList<>();
            for (Product p : baseList) {
                boolean matchKeyword = keyword.isEmpty()
                        || p.getName().toLowerCase().contains(keyword)
                        || p.getProductCode().toLowerCase().contains(keyword);
                boolean matchCat = selectedCat == null
                        || (p.getCategory() != null && p.getCategory().getCategoryId().equalsIgnoreCase(selectedCat.getCategoryId()));
                boolean matchMin = min == null || p.getPrice() >= min;
                boolean matchMax = max == null || p.getPrice() <= max;

                if (matchKeyword && matchCat && matchMin && matchMax) {
                    filtered.add(p);
                }
            }

            loadTableData(filtered);
        } catch (NumberFormatException ex) {
            showAlert(Alert.AlertType.WARNING, "Invalid Price", "Min and Max price must be valid numbers.");
        }
    }

    private void loadTableData(List<Product> list) {
        productList.setAll(list);
    }

    private void clearFields() {
        txtCode.clear();
        txtCode.setEditable(true);
        txtName.clear();
        txtDescription.clear();
        txtPrice.clear();
        txtQuantity.clear();
        cmbCategory.setValue(null);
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
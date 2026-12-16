package gui;

import java.util.List;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import manager.CategoryManager;
import manager.InventoryManager;
import manager.ProductManager;
import model.Cart;
import model.Category;
import model.Product;

/**
 * Customer-facing catalog: search by name, filter by category and price,
 * view product details and add products to the cart (with stock validation).
 * Pass cart = null for browse-only mode (e.g. employees).
 */
public class ProductBrowsePanel extends BorderPane {

    private static final String INK = "#1f2937";
    private static final String MUTED = "#6b7280";
    private static final String ACCENT = "#0f766e";
    private static final String DANGER = "#b91c1c";

    private final ProductManager productManager;
    private final CategoryManager categoryManager;
    private final InventoryManager inventoryManager;
    private final Cart cart;
    private final Runnable onCartChanged;

    private final ObservableList<Product> data = FXCollections.observableArrayList();
    private final TableView<Product> table = new TableView<>(data);

    private final TextField searchField = new TextField();
    private final ComboBox<Category> categoryBox = new ComboBox<>();
    private final TextField minPriceField = new TextField();
    private final TextField maxPriceField = new TextField();
    private final Label countLabel = new Label();
    private final Label statusLabel = new Label();

    private final TextField qtyField = new TextField("1");
    private final Button addBtn = new Button("Add to cart");
    private final Button detailsBtn = new Button("View details");

    private boolean loadingCategories = false;

    public ProductBrowsePanel(ProductManager productManager, CategoryManager categoryManager,
                              InventoryManager inventoryManager, Cart cart, Runnable onCartChanged) {
        this.productManager = productManager;
        this.categoryManager = categoryManager;
        this.inventoryManager = inventoryManager;
        this.cart = cart;
        this.onCartChanged = onCartChanged;

        setPadding(new Insets(20));
        setStyle("-fx-background-color: white;");

        setTop(buildHeader());
        setCenter(buildTable());
        setBottom(buildFooter());

        refresh();
    }

    // ------------------------------------------------------------------
    // Layout
    // ------------------------------------------------------------------

    private VBox buildHeader() {
        Label title = new Label("Browse products");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: " + INK + ";");
        countLabel.setStyle("-fx-text-fill: " + MUTED + ";");

        searchField.setPromptText("Search by name or code");
        searchField.setPrefWidth(240);
        searchField.textProperty().addListener((o, a, b) -> applyFilters());

        categoryBox.setPrefWidth(180);
        categoryBox.setCellFactory(lv -> new CategoryCell());
        categoryBox.setButtonCell(new CategoryCell());
        categoryBox.valueProperty().addListener((o, a, b) -> {
            if (!loadingCategories) applyFilters();
        });

        minPriceField.setPromptText("Min price");
        minPriceField.setPrefWidth(90);
        maxPriceField.setPromptText("Max price");
        maxPriceField.setPrefWidth(90);
        minPriceField.textProperty().addListener((o, a, b) -> applyFilters());
        maxPriceField.textProperty().addListener((o, a, b) -> applyFilters());

        Button clear = new Button("Clear filters");
        clear.setStyle("-fx-background-color: transparent; -fx-text-fill: " + MUTED
                + "; -fx-border-color: #d1d5db; -fx-border-radius: 4; -fx-cursor: hand;");
        clear.setOnAction(e -> clearFilters());

        HBox filters = new HBox(10, searchField, categoryBox, minPriceField,
                new Label("\u2013"), maxPriceField, clear);
        filters.setAlignment(Pos.CENTER_LEFT);

        VBox box = new VBox(10, new VBox(2, title, countLabel), filters);
        box.setPadding(new Insets(0, 0, 14, 0));
        return box;
    }

    private TableView<Product> buildTable() {
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPlaceholder(new Label("No products match your filters."));

        TableColumn<Product, String> nameCol = new TableColumn<>("Product");
        nameCol.setCellValueFactory(cd -> new ReadOnlyStringWrapper(cd.getValue().getName()));

        TableColumn<Product, String> codeCol = new TableColumn<>("Code");
        codeCol.setCellValueFactory(cd -> new ReadOnlyStringWrapper(cd.getValue().getProductCode()));

        TableColumn<Product, String> catCol = new TableColumn<>("Category");
        catCol.setCellValueFactory(cd -> new ReadOnlyStringWrapper(
                cd.getValue().getCategory() != null ? cd.getValue().getCategory().getName() : "None"));

        TableColumn<Product, String> priceCol = new TableColumn<>("Price");
        priceCol.setCellValueFactory(cd -> new ReadOnlyStringWrapper(
                ProductDetailsDialog.money(cd.getValue().getPrice())));

        TableColumn<Product, String> stockCol = new TableColumn<>("Availability");
        stockCol.setCellValueFactory(cd -> new ReadOnlyStringWrapper(
                ProductDetailsDialog.availabilityText(cd.getValue().getAvailableQuantity())));
        stockCol.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                    return;
                }
                setText(item);
                Product p = getTableRow() == null ? null : getTableRow().getItem();
                int qty = p == null ? 0 : p.getAvailableQuantity();
                setStyle("-fx-text-fill: " + ProductDetailsDialog.availabilityColor(qty)
                        + "; -fx-font-weight: bold;");
            }
        });

        table.getColumns().setAll(List.of(nameCol, codeCol, catCol, priceCol, stockCol));

        table.setRowFactory(tv -> {
            TableRow<Product> row = new TableRow<>();
            row.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !row.isEmpty()) {
                    openDetails(row.getItem());
                }
            });
            return row;
        });

        table.getSelectionModel().selectedItemProperty().addListener((o, a, b) -> updateButtons());
        return table;
    }

    private VBox buildFooter() {
        detailsBtn.setStyle("-fx-background-color: #f3f4f6; -fx-text-fill: " + INK
                + "; -fx-padding: 8 18; -fx-background-radius: 4; -fx-cursor: hand;");
        detailsBtn.setOnAction(e -> openDetails(table.getSelectionModel().getSelectedItem()));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox bar = new HBox(10, detailsBtn, spacer);
        bar.setAlignment(Pos.CENTER_LEFT);

        if (cart != null) {
            qtyField.setPrefWidth(60);
            qtyField.setAlignment(Pos.CENTER);
            qtyField.setOnAction(e -> addSelectedToCart());

            addBtn.setStyle("-fx-background-color: " + ACCENT + "; -fx-text-fill: white;"
                    + "-fx-font-weight: bold; -fx-padding: 8 22; -fx-background-radius: 4; -fx-cursor: hand;");
            addBtn.setOnAction(e -> addSelectedToCart());

            Label qtyLabel = new Label("Quantity");
            qtyLabel.setStyle("-fx-text-fill: " + MUTED + ";");
            bar.getChildren().addAll(qtyLabel, qtyField, addBtn);
        }

        statusLabel.setWrapText(true);
        VBox box = new VBox(8, statusLabel, bar);
        box.setPadding(new Insets(14, 0, 0, 0));
        updateButtons();
        return box;
    }

    // ------------------------------------------------------------------
    // Behaviour
    // ------------------------------------------------------------------

    /** Reloads categories and products (call after other panels change data). */
    public void refresh() {
        reloadCategories();
        applyFilters();
    }

    private void reloadCategories() {
        Category previous = categoryBox.getValue();
        String previousId = previous == null ? null : previous.getCategoryId();

        loadingCategories = true;
        List<Category> all = categoryManager.getAllCategories();
        categoryBox.getItems().clear();
        categoryBox.getItems().add(null); // null = "All categories"
        categoryBox.getItems().addAll(all);

        Category toSelect = null;
        if (previousId != null) {
            for (Category c : all) {
                if (c.getCategoryId().equalsIgnoreCase(previousId)) {
                    toSelect = c;
                    break;
                }
            }
        }
        categoryBox.setValue(toSelect);
        loadingCategories = false;
    }

    private void applyFilters() {
        Double min = parsePrice(minPriceField.getText());
        Double max = parsePrice(maxPriceField.getText());
        boolean badMin = min == null && !minPriceField.getText().trim().isEmpty();
        boolean badMax = max == null && !maxPriceField.getText().trim().isEmpty();
        if (badMin || badMax) {
            showStatus("Price must be a number (for example 99.5).", true);
            return;
        }

        List<Product> result = productManager.getAllProducts();

        String keyword = searchField.getText() == null ? "" : searchField.getText().trim();
        if (!keyword.isEmpty()) {
            result.retainAll(productManager.searchProducts(keyword));
        }

        Category category = categoryBox.getValue();
        if (category != null) {
            result.retainAll(productManager.getProductsByCategory(category.getCategoryId()));
        }

        if (min != null || max != null) {
            double lo = min == null ? 0 : min;
            double hi = max == null ? Double.MAX_VALUE : max;
            if (hi < lo) {
                showStatus("Max price must be greater than or equal to min price.", true);
                return;
            }
            result.retainAll(productManager.searchByPriceRange(lo, hi));
        }

        String selectedCode = null;
        Product selected = table.getSelectionModel().getSelectedItem();
        if (selected != null) selectedCode = selected.getProductCode();

        data.setAll(result);
        countLabel.setText(result.size() == 1 ? "1 product" : result.size() + " products");
        showStatus(null, false);

        if (selectedCode != null) {
            for (Product p : data) {
                if (p.getProductCode().equalsIgnoreCase(selectedCode)) {
                    table.getSelectionModel().select(p);
                    break;
                }
            }
        }
        table.refresh();
        updateButtons();
    }

    private void clearFilters() {
        searchField.clear();
        minPriceField.clear();
        maxPriceField.clear();
        categoryBox.setValue(null);
        applyFilters();
    }

    private void addSelectedToCart() {
        Product p = table.getSelectionModel().getSelectedItem();
        if (p == null) {
            showStatus("Select a product first.", true);
            return;
        }
        int qty;
        try {
            qty = Integer.parseInt(qtyField.getText().trim());
        } catch (NumberFormatException ex) {
            showStatus("Enter a whole number for the quantity.", true);
            return;
        }

        String error = ProductDetailsDialog.tryAddToCart(cart, inventoryManager, p, qty);
        if (error != null) {
            showStatus(error, true);
            return;
        }
        showStatus("Added " + qty + " \u00d7 \"" + p.getName() + "\" to your cart.", false);
        qtyField.setText("1");
        if (onCartChanged != null) onCartChanged.run();
    }

    private void openDetails(Product p) {
        if (p == null) {
            showStatus("Select a product first.", true);
            return;
        }
        new ProductDetailsDialog(p, inventoryManager, cart, onCartChanged).showAndWait();
        applyFilters();
    }

    private void updateButtons() {
        Product p = table.getSelectionModel().getSelectedItem();
        detailsBtn.setDisable(p == null);
        addBtn.setDisable(p == null || p.getAvailableQuantity() <= 0);
    }

    private Double parsePrice(String text) {
        if (text == null || text.trim().isEmpty()) return null;
        try {
            double v = Double.parseDouble(text.trim());
            return v < 0 ? null : v;
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private void showStatus(String msg, boolean error) {
        statusLabel.setText(msg == null ? "" : msg);
        statusLabel.setStyle("-fx-text-fill: " + (error ? DANGER : ACCENT) + ";");
    }

    /** Shows "All categories" for the null entry. */
    private static class CategoryCell extends ListCell<Category> {
        @Override
        protected void updateItem(Category item, boolean empty) {
            super.updateItem(item, empty);
            if (empty) {
                setText(null);
            } else {
                setText(item == null ? "All categories" : item.getName());
            }
        }
    }
}
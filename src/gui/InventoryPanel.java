package gui;

import java.util.ArrayList;
import java.util.List;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import manager.InventoryManager;
import manager.ProductManager;
import model.Product;

/**
 * Staff view of the inventory: see stock levels, find low / out-of-stock products,
 * set the stock to an exact number or add new stock.
 */
public class InventoryPanel extends BorderPane {

    private static final String INK = "#1f2937";
    private static final String MUTED = "#6b7280";
    private static final String ACCENT = "#0f766e";
    private static final String DANGER = "#b91c1c";
    private static final String WARNING = "#b45309";

    private static final String FILTER_ALL = "All products";
    private static final String FILTER_LOW = "Low stock (\u2264 " + InventoryManager.LOW_STOCK_THRESHOLD + ")";
    private static final String FILTER_OUT = "Out of stock";

    private final InventoryManager inventoryManager;
    private final ProductManager productManager;

    private final ObservableList<Product> data = FXCollections.observableArrayList();
    private final TableView<Product> table = new TableView<>(data);

    private final TextField searchField = new TextField();
    private final ComboBox<String> filterBox = new ComboBox<>();
    private final Label totalLabel = new Label();
    private final Label lowLabel = new Label();
    private final Label outLabel = new Label();
    private final Label selectedLabel = new Label("Select a product to update its stock.");
    private final TextField qtyField = new TextField();
    private final Button setBtn = new Button("Set stock");
    private final Button addBtn = new Button("Add stock");
    private final Label statusLabel = new Label();

    public InventoryPanel(InventoryManager inventoryManager, ProductManager productManager) {
        this.inventoryManager = inventoryManager;
        this.productManager = productManager;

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
        Label title = new Label("Inventory");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: " + INK + ";");

        totalLabel.setStyle("-fx-text-fill: " + INK + "; -fx-font-weight: bold;");
        lowLabel.setStyle("-fx-text-fill: " + WARNING + "; -fx-font-weight: bold;");
        outLabel.setStyle("-fx-text-fill: " + DANGER + "; -fx-font-weight: bold;");
        HBox summary = new HBox(24, totalLabel, lowLabel, outLabel);

        searchField.setPromptText("Search by name or code");
        searchField.setPrefWidth(240);
        searchField.textProperty().addListener((o, a, b) -> applyFilters());

        filterBox.getItems().addAll(FILTER_ALL, FILTER_LOW, FILTER_OUT);
        filterBox.setValue(FILTER_ALL);
        filterBox.setPrefWidth(160);
        filterBox.valueProperty().addListener((o, a, b) -> applyFilters());

        Button refreshBtn = new Button("Refresh");
        refreshBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: " + MUTED
                + "; -fx-border-color: #d1d5db; -fx-border-radius: 4; -fx-cursor: hand;");
        refreshBtn.setOnAction(e -> refresh());

        HBox filters = new HBox(10, searchField, filterBox, refreshBtn);
        filters.setAlignment(Pos.CENTER_LEFT);

        VBox box = new VBox(10, title, summary, filters);
        box.setPadding(new Insets(0, 0, 14, 0));
        return box;
    }

    private TableView<Product> buildTable() {
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("No products to show."));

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

        TableColumn<Product, String> qtyCol = new TableColumn<>("In stock");
        qtyCol.setCellValueFactory(cd -> new ReadOnlyStringWrapper(
                String.valueOf(cd.getValue().getAvailableQuantity())));

        TableColumn<Product, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(cd -> new ReadOnlyStringWrapper(statusOf(cd.getValue())));
        statusCol.setCellFactory(c -> new TableCell<>() {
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

        table.getColumns().addAll(nameCol, codeCol, catCol, priceCol, qtyCol, statusCol);
        table.getSelectionModel().selectedItemProperty().addListener((o, a, b) -> onSelectionChanged());
        return table;
    }

    private VBox buildFooter() {
        selectedLabel.setStyle("-fx-text-fill: " + INK + "; -fx-font-weight: bold;");

        qtyField.setPromptText("Quantity");
        qtyField.setPrefWidth(110);

        setBtn.setStyle("-fx-background-color: " + ACCENT + "; -fx-text-fill: white;"
                + "-fx-font-weight: bold; -fx-padding: 8 18; -fx-background-radius: 4; -fx-cursor: hand;");
        setBtn.setOnAction(e -> setStock());

        addBtn.setStyle("-fx-background-color: #f3f4f6; -fx-text-fill: " + INK
                + "; -fx-padding: 8 18; -fx-background-radius: 4; -fx-cursor: hand;");
        addBtn.setOnAction(e -> addStock());

        HBox bar = new HBox(10, qtyField, setBtn, addBtn);
        bar.setAlignment(Pos.CENTER_LEFT);

        statusLabel.setWrapText(true);
        VBox box = new VBox(8, selectedLabel, bar, statusLabel);
        box.setPadding(new Insets(14, 0, 0, 0));
        onSelectionChanged();
        return box;
    }

    // ------------------------------------------------------------------
    // Behaviour
    // ------------------------------------------------------------------

    /** Reloads the data from the managers (call when products changed elsewhere). */
    public void refresh() {
        applyFilters();
    }

    private void applyFilters() {
        List<Product> result;
        String filter = filterBox.getValue();
        if (FILTER_LOW.equals(filter)) {
            result = inventoryManager.getLowStockProducts(InventoryManager.LOW_STOCK_THRESHOLD);
        } else if (FILTER_OUT.equals(filter)) {
            result = inventoryManager.getOutOfStockProducts();
        } else {
            result = productManager.getAllProducts();
        }

        String keyword = searchField.getText() == null ? "" : searchField.getText().trim();
        if (!keyword.isEmpty()) {
            result.retainAll(productManager.searchProducts(keyword));
        }

        String selectedCode = null;
        Product selected = table.getSelectionModel().getSelectedItem();
        if (selected != null) selectedCode = selected.getProductCode();

        data.setAll(result);

        if (selectedCode != null) {
            for (Product p : data) {
                if (p.getProductCode().equalsIgnoreCase(selectedCode)) {
                    table.getSelectionModel().select(p);
                    break;
                }
            }
        }
        table.refresh();
        updateSummary();
        onSelectionChanged();
    }

    private void updateSummary() {
        int total = productManager.getAllProducts().size();
        int out = inventoryManager.getOutOfStockProducts().size();
        int low = inventoryManager.getLowStockProducts(InventoryManager.LOW_STOCK_THRESHOLD).size() - out;
        totalLabel.setText("Products: " + total);
        lowLabel.setText("Low stock: " + low);
        outLabel.setText("Out of stock: " + out);
    }

    private void setStock() {
        Product p = table.getSelectionModel().getSelectedItem();
        Integer qty = readQuantity(true);
        if (p == null || qty == null) return;

        if (inventoryManager.updateStock(p.getProductCode(), qty)) {
            showStatus("Stock of \"" + p.getName() + "\" set to " + qty + ".", false);
            qtyField.clear();
            applyFilters();
        } else {
            showStatus("Could not update the stock of \"" + p.getName() + "\".", true);
        }
    }

    private void addStock() {
        Product p = table.getSelectionModel().getSelectedItem();
        Integer qty = readQuantity(false);
        if (p == null || qty == null) return;

        if (inventoryManager.addStock(p.getProductCode(), qty)) {
            showStatus("Added " + qty + " to \"" + p.getName() + "\". New stock: "
                    + p.getAvailableQuantity() + ".", false);
            qtyField.clear();
            applyFilters();
        } else {
            showStatus("Could not add stock to \"" + p.getName() + "\".", true);
        }
    }

    /**
     * Reads the quantity field. When allowZero is true 0 is accepted (set stock to 0),
     * otherwise the number must be at least 1 (add stock).
     * Returns null (and shows a message) when the input is not valid.
     */
    private Integer readQuantity(boolean allowZero) {
        String text = qtyField.getText() == null ? "" : qtyField.getText().trim();
        int value;
        try {
            value = Integer.parseInt(text);
        } catch (NumberFormatException ex) {
            showStatus("Enter a whole number for the quantity.", true);
            return null;
        }
        if (value < 0) {
            showStatus("Quantity cannot be negative.", true);
            return null;
        }
        if (!allowZero && value == 0) {
            showStatus("The amount to add must be at least 1.", true);
            return null;
        }
        return value;
    }

    private void onSelectionChanged() {
        Product p = table.getSelectionModel().getSelectedItem();
        boolean none = p == null;
        setBtn.setDisable(none);
        addBtn.setDisable(none);
        qtyField.setDisable(none);
        if (none) {
            selectedLabel.setText("Select a product to update its stock.");
        } else {
            selectedLabel.setText(p.getName() + " (" + p.getProductCode() + ") \u2014 current stock: "
                    + p.getAvailableQuantity());
        }
    }

    private String statusOf(Product p) {
        int qty = p.getAvailableQuantity();
        if (qty <= 0) return "Out of stock";
        if (qty <= InventoryManager.LOW_STOCK_THRESHOLD) return "Low stock";
        return "OK";
    }

    private void showStatus(String msg, boolean error) {
        statusLabel.setText(msg == null ? "" : msg);
        statusLabel.setStyle("-fx-text-fill: " + (error ? DANGER : ACCENT) + ";");
    }
}
package gui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import manager.InventoryManager;
import model.Cart;
import model.CartItem;
import model.Product;

/**
 * Shows the full details of one product.
 * If a Cart is given (customer mode) it also lets the customer add the product
 * to the cart, with stock validation. Pass cart = null to show details only.
 */
public class ProductDetailsDialog extends Dialog<Void> {

    private static final String INK = "#1f2937";
    private static final String MUTED = "#6b7280";
    private static final String ACCENT = "#0f766e";
    private static final String DANGER = "#b91c1c";
    private static final String WARNING = "#b45309";

    private final Product product;
    private final InventoryManager inventoryManager;
    private final Cart cart;
    private final Runnable onCartChanged;

    private final Label stockValue = new Label();
    private final Label inCartValue = new Label();
    private final Label statusLabel = new Label();
    private final TextField qtyField = new TextField("1");
    private final Button addBtn = new Button("Add to cart");

    public ProductDetailsDialog(Product product, InventoryManager inventoryManager,
                                Cart cart, Runnable onCartChanged) {
        if (product == null || inventoryManager == null) {
            throw new IllegalArgumentException("Product and InventoryManager are required");
        }
        this.product = product;
        this.inventoryManager = inventoryManager;
        this.cart = cart;
        this.onCartChanged = onCartChanged;

        setTitle("Product details");
        setHeaderText(null);
        getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        getDialogPane().setContent(buildContent());
        getDialogPane().setPrefWidth(440);

        refreshStock();
    }

    private VBox buildContent() {
        Label name = new Label(product.getName());
        name.setWrapText(true);
        name.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: " + INK + ";");

        Label price = new Label(money(product.getPrice()));
        price.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: " + ACCENT + ";");

        String categoryName = product.getCategory() != null ? product.getCategory().getName() : "None";

        GridPane grid = new GridPane();
        grid.setHgap(14);
        grid.setVgap(8);
        addRow(grid, 0, "Product code", valueLabel(product.getProductCode()));
        addRow(grid, 1, "Category", valueLabel(categoryName));
        addRow(grid, 2, "Availability", stockValue);
        if (cart != null) {
            addRow(grid, 3, "In your cart", inCartValue);
        }

        Label descTitle = new Label("Description");
        descTitle.setStyle("-fx-text-fill: " + MUTED + ";");
        Label desc = new Label(product.getDescription());
        desc.setWrapText(true);
        desc.setStyle("-fx-text-fill: " + INK + ";");

        VBox box = new VBox(12, name, price, grid, new VBox(4, descTitle, desc));
        box.setPadding(new Insets(10));

        if (cart != null) {
            box.getChildren().add(buildAddBar());
        }
        return box;
    }

    private VBox buildAddBar() {
        qtyField.setPrefWidth(60);
        qtyField.setAlignment(Pos.CENTER);

        addBtn.setStyle("-fx-background-color: " + ACCENT + "; -fx-text-fill: white;"
                + "-fx-font-weight: bold; -fx-padding: 8 20; -fx-background-radius: 4; -fx-cursor: hand;");
        addBtn.setOnAction(e -> addToCart());
        qtyField.setOnAction(e -> addToCart());

        Label qtyLabel = new Label("Quantity");
        qtyLabel.setStyle("-fx-text-fill: " + MUTED + ";");

        HBox bar = new HBox(10, qtyLabel, qtyField, addBtn);
        bar.setAlignment(Pos.CENTER_LEFT);

        statusLabel.setWrapText(true);
        VBox box = new VBox(6, bar, statusLabel);
        box.setPadding(new Insets(8, 0, 0, 0));
        return box;
    }

    private void addToCart() {
        int qty;
        try {
            qty = Integer.parseInt(qtyField.getText().trim());
        } catch (NumberFormatException ex) {
            showStatus("Enter a whole number for the quantity.", true);
            return;
        }

        String error = tryAddToCart(cart, inventoryManager, product, qty);
        if (error != null) {
            showStatus(error, true);
            return;
        }
        showStatus("Added " + qty + " \u00d7 \"" + product.getName() + "\" to your cart.", false);
        qtyField.setText("1");
        refreshStock();
        if (onCartChanged != null) onCartChanged.run();
    }

    private void refreshStock() {
        int available = inventoryManager.getAvailableQuantity(product.getProductCode());
        stockValue.setText(availabilityText(available));
        stockValue.setStyle("-fx-font-weight: bold; -fx-text-fill: " + availabilityColor(available) + ";");
        if (cart != null) {
            inCartValue.setText(String.valueOf(quantityInCart(cart, product.getProductCode())));
            inCartValue.setStyle("-fx-font-weight: bold; -fx-text-fill: " + INK + ";");
            addBtn.setDisable(available <= 0);
        }
    }

    private void showStatus(String msg, boolean error) {
        statusLabel.setText(msg == null ? "" : msg);
        statusLabel.setStyle("-fx-text-fill: " + (error ? DANGER : ACCENT) + ";");
    }

    // ------------------------------------------------------------------
    // Shared helpers (also used by ProductBrowsePanel and InventoryPanel)
    // ------------------------------------------------------------------

    /**
     * Validates stock and adds the product to the cart.
     * Returns null on success, otherwise a message that explains why it was refused.
     * Counts what is already in the cart, so the total can never exceed the stock.
     */
    static String tryAddToCart(Cart cart, InventoryManager inventory, Product product, int qty) {
        if (cart == null || product == null) {
            return "Log in as a customer to add products to the cart.";
        }
        String code = product.getProductCode();

        String error = inventory.validateQuantity(code, qty);
        if (error != null) {
            return error;
        }

        int available = inventory.getAvailableQuantity(code);
        int inCart = quantityInCart(cart, code);
        if (inCart + qty > available) {
            return "You already have " + inCart + " in your cart. Only " + available
                    + " of \"" + product.getName() + "\" available.";
        }

        if (!cart.addToCart(product, qty)) {
            return "Could not add the product to the cart.";
        }
        return null;
    }

    static int quantityInCart(Cart cart, String productCode) {
        if (cart == null || productCode == null) return 0;
        for (CartItem item : cart.getItems()) {
            if (item.getProduct() != null
                    && productCode.equalsIgnoreCase(item.getProduct().getProductCode())) {
                return item.getQuantity();
            }
        }
        return 0;
    }

    static String availabilityText(int qty) {
        if (qty <= 0) return "Out of stock";
        if (qty <= InventoryManager.LOW_STOCK_THRESHOLD) return "Only " + qty + " left";
        return "In stock (" + qty + ")";
    }

    static String availabilityColor(int qty) {
        if (qty <= 0) return DANGER;
        if (qty <= InventoryManager.LOW_STOCK_THRESHOLD) return WARNING;
        return ACCENT;
    }

    static String money(double v) {
        return String.format("%.2f", v);
    }

    private void addRow(GridPane grid, int row, String title, Label value) {
        Label t = new Label(title);
        t.setStyle("-fx-text-fill: " + MUTED + ";");
        grid.add(t, 0, row);
        grid.add(value, 1, row);
    }

    private Label valueLabel(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-font-weight: bold; -fx-text-fill: " + INK + ";");
        return l;
    }
}
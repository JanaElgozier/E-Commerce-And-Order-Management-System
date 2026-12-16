package gui;

import java.util.function.Function;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import manager.OrderManager;
import model.Cart;
import model.CartItem;
import model.Customer;
import model.Order;

public class CartPanel extends BorderPane {

    private static final String INK = "#1f2937";
    private static final String MUTED = "#6b7280";
    private static final String ACCENT = "#0f766e";
    private static final String DANGER = "#b91c1c";

    private final Cart cart;
    private final Customer customer;
    private final OrderManager orderManager;
    private final Runnable onOrderPlaced; // optional callback (e.g. go back to products)

    private final ObservableList<CartItem> data = FXCollections.observableArrayList();
    private final TableView<CartItem> table = new TableView<>(data);
    private final Label totalLabel = new Label();
    private final Label countLabel = new Label();
    private final Label statusLabel = new Label();
    private final Button checkoutBtn = new Button("Place order");
    private final Button clearBtn = new Button("Clear cart");

    public CartPanel(Cart cart, Customer customer, OrderManager orderManager, Runnable onOrderPlaced) {
        this.cart = cart;
        this.customer = customer;
        this.orderManager = orderManager;
        this.onOrderPlaced = onOrderPlaced;

        setPadding(new Insets(20));
        setStyle("-fx-background-color: white;");

        setTop(buildHeader());
        setCenter(buildTable());
        setBottom(buildFooter());

        refresh();
    }

    // ---------- UI building ----------

    private VBox buildHeader() {
        Label title = new Label("Your cart");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: " + INK + ";");
        countLabel.setStyle("-fx-text-fill: " + MUTED + ";");
        VBox box = new VBox(2, title, countLabel);
        box.setPadding(new Insets(0, 0, 14, 0));
        return box;
    }

    @SuppressWarnings({ "deprecation", "unchecked" })
    private TableView<CartItem> buildTable() {
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("Your cart is empty. Add products to get started."));
        table.setSelectionModel(null);

        TableColumn<CartItem, String> nameCol =
                textColumn("Product", i -> i.getProduct().getName());
        TableColumn<CartItem, String> codeCol =
                textColumn("Code", i -> i.getProduct().getProductCode());
        TableColumn<CartItem, String> priceCol =
                textColumn("Price", i -> money(i.getProduct().getPrice()));
        TableColumn<CartItem, String> subtotalCol =
                textColumn("Subtotal", i -> money(i.getSubtotal()));

        TableColumn<CartItem, CartItem> qtyCol = new TableColumn<>("Quantity");
        qtyCol.setCellValueFactory(cd -> new ReadOnlyObjectWrapper<>(cd.getValue()));
        qtyCol.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(CartItem item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    return;
                }
                String code = item.getProduct().getProductCode();
                int qty = item.getQuantity();

                Button minus = smallButton("\u2212");
                Button plus = smallButton("+");
                Label q = new Label(String.valueOf(qty));
                q.setMinWidth(28);
                q.setAlignment(Pos.CENTER);

                minus.setOnAction(e -> {
                    cart.updateQuantity(code, qty - 1); // 0 removes the item
                    showStatus(null, false);
                    refresh();
                });
                plus.setOnAction(e -> {
                    if (!cart.updateQuantity(code, qty + 1)) {
                        showStatus("Only " + item.getProduct().getAvailableQuantity()
                                + " of \"" + item.getProduct().getName() + "\" in stock.", true);
                    } else {
                        showStatus(null, false);
                        refresh();
                    }
                });

                HBox box = new HBox(6, minus, q, plus);
                box.setAlignment(Pos.CENTER_LEFT);
                setGraphic(box);
            }
        });

        TableColumn<CartItem, CartItem> removeCol = new TableColumn<>("");
        removeCol.setCellValueFactory(cd -> new ReadOnlyObjectWrapper<>(cd.getValue()));
        removeCol.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(CartItem item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    return;
                }
                Button remove = new Button("Remove");
                remove.setStyle("-fx-background-color: transparent; -fx-text-fill: " + DANGER
                        + "; -fx-cursor: hand;");
                remove.setOnAction(e -> {
                    cart.removeFromCart(item.getProduct().getProductCode());
                    showStatus(null, false);
                    refresh();
                });
                setGraphic(remove);
            }
        });
        removeCol.setMaxWidth(90);
        removeCol.setMinWidth(90);

        table.getColumns().addAll(nameCol, codeCol, priceCol, qtyCol, subtotalCol, removeCol);
        return table;
    }

    private VBox buildFooter() {
        totalLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: " + INK + ";");

        clearBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: " + MUTED
                + "; -fx-border-color: #d1d5db; -fx-border-radius: 4; -fx-cursor: hand;");
        clearBtn.setOnAction(e -> confirmClear());

        checkoutBtn.setStyle("-fx-background-color: " + ACCENT + "; -fx-text-fill: white;"
                + "-fx-font-weight: bold; -fx-padding: 9 22; -fx-background-radius: 4; -fx-cursor: hand;");
        checkoutBtn.setOnAction(e -> placeOrder());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox bar = new HBox(12, clearBtn, spacer, totalLabel, checkoutBtn);
        bar.setAlignment(Pos.CENTER_LEFT);

        VBox box = new VBox(8, statusLabel, bar);
        box.setPadding(new Insets(14, 0, 0, 0));
        return box;
    }

    // ---------- Actions ----------

    private void placeOrder() {
        if (customer == null) {
            showStatus("Log in as a customer to place an order.", true);
            return;
        }
        CheckoutDialog dialog = new CheckoutDialog(customer, cart, orderManager);
        dialog.showAndWait().ifPresent(order -> {
            refresh(); // createOrder already cleared the cart
            showStatus("Order " + order.getOrderId() + " placed. Total: "
                    + money(order.calculateTotalPrice()), false);
            if (onOrderPlaced != null) onOrderPlaced.run();
        });
        refresh(); // also covers the case where stock changed while the dialog was open
    }

    private void confirmClear() {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, "Remove all items from your cart?",
                ButtonType.CANCEL, ButtonType.OK);
        a.setHeaderText(null);
        a.showAndWait().ifPresent(b -> {
            if (b == ButtonType.OK) {
                cart.clearCart();
                showStatus(null, false);
                refresh();
            }
        });
    }

    /** Re-read the cart and update every part of the panel. Call this after adding items from outside. */
    public void refresh() {
        data.setAll(cart.getItems());
        int units = 0;
        for (CartItem i : data) units += i.getQuantity();
        countLabel.setText(units == 0 ? "No items" : units + (units == 1 ? " item" : " items"));
        totalLabel.setText("Total: " + money(cart.calcTotalPrice()));
        boolean empty = data.isEmpty();
        checkoutBtn.setDisable(empty);
        clearBtn.setDisable(empty);
        table.refresh();
    }

    // ---------- Helpers ----------

    private TableColumn<CartItem, String> textColumn(String title, Function<CartItem, String> f) {
        TableColumn<CartItem, String> col = new TableColumn<>(title);
        col.setCellValueFactory(cd -> new ReadOnlyStringWrapper(f.apply(cd.getValue())));
        return col;
    }

    private Button smallButton(String text) {
        Button b = new Button(text);
        b.setMinWidth(28);
        b.setStyle("-fx-background-color: #f3f4f6; -fx-text-fill: " + INK + "; -fx-cursor: hand;");
        return b;
    }

    private void showStatus(String msg, boolean error) {
        statusLabel.setText(msg == null ? "" : msg);
        statusLabel.setStyle("-fx-text-fill: " + (error ? DANGER : MUTED) + ";");
    }

    private String money(double v) {
        return String.format("%.2f", v);
    }
}
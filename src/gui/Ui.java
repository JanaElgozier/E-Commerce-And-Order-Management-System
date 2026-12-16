package gui;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.scene.control.*;
import model.Order;
import model.OrderItem;
import model.OrderStatus;

/** Small shared helpers for the order screens (colors, formatting, common tables). */
final class Ui {

    static final String INK = "#1f2937";
    static final String MUTED = "#6b7280";
    static final String ACCENT = "#0f766e";
    static final String DANGER = "#b91c1c";

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm");

    private Ui() {
    }

    // ---------- formatting ----------

    static String money(double v) {
        return String.format("%.2f", v);
    }

    static String date(LocalDateTime d) {
        return d == null ? "" : DATE.format(d);
    }

    /** PENDING -> Pending */
    static String label(OrderStatus s) {
        String n = s.name();
        return n.charAt(0) + n.substring(1).toLowerCase();
    }

    static String statusColor(OrderStatus s) {
        switch (s) {
            case PENDING:    return "#b45309";
            case CONFIRMED:  return "#1d4ed8";
            case PROCESSING: return "#6d28d9";
            case SHIPPED:    return "#0369a1";
            case DELIVERED:  return "#15803d";
            case CANCELLED:  return "#b91c1c";
            default:         return INK;
        }
    }

    static boolean isCancellable(OrderStatus s) {
        return s == OrderStatus.PENDING || s == OrderStatus.CONFIRMED;
    }

    /** The next step in the fulfilment flow after CONFIRMED, or null if there is none. */
    static OrderStatus nextStatus(OrderStatus s) {
        switch (s) {
            case CONFIRMED:  return OrderStatus.PROCESSING;
            case PROCESSING: return OrderStatus.SHIPPED;
            case SHIPPED:    return OrderStatus.DELIVERED;
            default:         return null;
        }
    }

    static void sortNewestFirst(List<Order> orders) {
        orders.sort(Comparator.comparing(Order::getOrderDate).reversed());
    }

    // ---------- controls ----------

    static Button primary(String text) {
        Button b = new Button(text);
        b.setStyle("-fx-background-color: " + ACCENT + "; -fx-text-fill: white; -fx-font-weight: bold;"
                + "-fx-padding: 8 18; -fx-background-radius: 4; -fx-cursor: hand;");
        return b;
    }

    static Button ghost(String text, String color) {
        Button b = new Button(text);
        b.setStyle("-fx-background-color: transparent; -fx-text-fill: " + color + ";"
                + "-fx-border-color: " + color + "; -fx-border-radius: 4; -fx-padding: 8 16; -fx-cursor: hand;");
        return b;
    }

    static Label title(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: " + INK + ";");
        return l;
    }

    static void setStatus(Label l, String msg, boolean error) {
        l.setText(msg == null ? "" : msg);
        l.setStyle("-fx-text-fill: " + (error ? DANGER : MUTED) + ";");
    }

    // ---------- tables ----------

    static <T> TableColumn<T, String> textCol(String title, Function<T, String> f) {
        TableColumn<T, String> c = new TableColumn<>(title);
        c.setCellValueFactory(cd -> new ReadOnlyStringWrapper(f.apply(cd.getValue())));
        return c;
    }

    static TableView<Order> ordersTable(boolean showCustomer) {
        TableView<Order> t = new TableView<>();
        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        t.setPlaceholder(new Label("No orders to show."));

        t.getColumns().add(Ui.<Order>textCol("Order", Order::getOrderId));
        if (showCustomer) {
            t.getColumns().add(Ui.<Order>textCol("Customer",
                    o -> o.getCustomer() == null ? "Unknown" : o.getCustomer().getFullname()));
        }
        t.getColumns().add(Ui.<Order>textCol("Date", o -> date(o.getOrderDate())));

        TableColumn<Order, OrderStatus> st = new TableColumn<>("Status");
        st.setCellValueFactory(cd -> new ReadOnlyObjectWrapper<>(cd.getValue().getStatus()));
        st.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(OrderStatus s, boolean empty) {
                super.updateItem(s, empty);
                if (empty || s == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(label(s));
                    setStyle("-fx-text-fill: " + statusColor(s) + "; -fx-font-weight: bold;");
                }
            }
        });
        t.getColumns().add(st);

        t.getColumns().add(Ui.<Order>textCol("Items", o -> String.valueOf(o.getItems().size())));
        t.getColumns().add(Ui.<Order>textCol("Total", o -> money(o.calculateTotalPrice())));
        return t;
    }

    static TableView<OrderItem> itemsTable() {
        TableView<OrderItem> t = new TableView<>();
        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        t.setPlaceholder(new Label("Select an order to see its items."));
        t.getColumns().add(Ui.<OrderItem>textCol("Product",
                i -> i.getProduct() == null ? "Removed product" : i.getProduct().getName()));
        t.getColumns().add(Ui.<OrderItem>textCol("Quantity", i -> String.valueOf(i.getQuantity())));
        t.getColumns().add(Ui.<OrderItem>textCol("Price", i -> money(i.getPriceAtPurchase())));
        t.getColumns().add(Ui.<OrderItem>textCol("Subtotal", i -> money(i.getSubtotal())));
        return t;
    }
}
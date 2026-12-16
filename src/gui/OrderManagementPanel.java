package gui;

import java.util.ArrayList;
import java.util.List;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import manager.OrderManager;
import model.Order;
import model.OrderItem;
import model.OrderStatus;

/** Staff screen: browse all orders, filter them, confirm, move through fulfilment, or cancel. */
public class OrderManagementPanel extends BorderPane {

    private static final String ALL = "All statuses";

    private final OrderManager orderManager;

    private final ObservableList<Order> data = FXCollections.observableArrayList();
    private final FilteredList<Order> filtered = new FilteredList<>(data, o -> true);
    private final TableView<Order> table = Ui.ordersTable(true);
    private final TableView<OrderItem> itemsTable = Ui.itemsTable();

    private final TextField searchField = new TextField();
    private final ComboBox<String> statusFilter = new ComboBox<>();

    private final Label detailTitle = new Label("Order details");
    private final Label customerInfo = new Label();
    private final Label detailTotal = new Label();
    private final Label statusLabel = new Label();

    private final Button confirmBtn = Ui.primary("Confirm order");
    private final Button advanceBtn = Ui.ghost("Advance status", Ui.ACCENT);
    private final Button cancelBtn = Ui.ghost("Cancel order", Ui.DANGER);

    public OrderManagementPanel(OrderManager orderManager) {
        this.orderManager = orderManager;

        setPadding(new Insets(20));
        setStyle("-fx-background-color: white;");

        setTop(buildHeader());
        setCenter(buildBody());

        refresh();
    }

    // ---------- UI building ----------

    private VBox buildHeader() {
        searchField.setPromptText("Search by order ID or customer");
        searchField.setPrefWidth(280);
        searchField.textProperty().addListener((obs, o, n) -> applyFilter());

        statusFilter.getItems().add(ALL);
        for (OrderStatus s : OrderStatus.values()) statusFilter.getItems().add(Ui.label(s));
        statusFilter.setValue(ALL);
        statusFilter.valueProperty().addListener((obs, o, n) -> applyFilter());

        Button refreshBtn = Ui.ghost("Refresh", Ui.MUTED);
        refreshBtn.setOnAction(e -> refresh());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox filters = new HBox(10, searchField, statusFilter, spacer, refreshBtn);
        filters.setAlignment(Pos.CENTER_LEFT);

        VBox box = new VBox(12, Ui.title("Order management"), filters);
        box.setPadding(new Insets(0, 0, 14, 0));
        return box;
    }

    private SplitPane buildBody() {
        table.setItems(filtered);
        table.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> showDetail(sel));

        detailTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + Ui.INK + ";");
        customerInfo.setStyle("-fx-text-fill: " + Ui.MUTED + ";");
        detailTotal.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + Ui.INK + ";");

        confirmBtn.setOnAction(e -> confirmSelected());
        advanceBtn.setOnAction(e -> advanceSelected());
        cancelBtn.setOnAction(e -> cancelSelected());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox actions = new HBox(10, confirmBtn, advanceBtn, cancelBtn, spacer, detailTotal);
        actions.setAlignment(Pos.CENTER_LEFT);

        VBox details = new VBox(6, detailTitle, customerInfo, itemsTable, statusLabel, actions);
        details.setPadding(new Insets(12, 0, 0, 0));
        VBox.setVgrow(itemsTable, Priority.ALWAYS);

        SplitPane split = new SplitPane(table, details);
        split.setOrientation(Orientation.VERTICAL);
        split.setDividerPositions(0.5);
        return split;
    }

    // ---------- data ----------

    /** Reload all orders from the manager, keeping the current selection and filters. */
    public void refresh() {
        Order selected = table.getSelectionModel().getSelectedItem();
        String selectedId = selected == null ? null : selected.getOrderId();

        List<Order> list = new ArrayList<>(orderManager.getAllOrders());
        Ui.sortNewestFirst(list);
        data.setAll(list);

        if (selectedId != null) {
            for (Order o : table.getItems()) {
                if (o.getOrderId().equals(selectedId)) {
                    table.getSelectionModel().select(o);
                    break;
                }
            }
        }
        table.refresh();
        showDetail(table.getSelectionModel().getSelectedItem());
    }

    private void applyFilter() {
        String q = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();
        String st = statusFilter.getValue();
        filtered.setPredicate(o -> {
            boolean statusOk = st == null || ALL.equals(st) || Ui.label(o.getStatus()).equals(st);
            boolean textOk = q.isEmpty()
                    || o.getOrderId().toLowerCase().contains(q)
                    || customerName(o).toLowerCase().contains(q);
            return statusOk && textOk;
        });
    }

    private String customerName(Order o) {
        return o.getCustomer() == null || o.getCustomer().getFullname() == null
                ? "" : o.getCustomer().getFullname();
    }

    // ---------- details ----------

    private void showDetail(Order o) {
        if (o == null) {
            itemsTable.getItems().clear();
            detailTitle.setText("Order details");
            customerInfo.setText("");
            detailTotal.setText("");
            confirmBtn.setDisable(true);
            advanceBtn.setDisable(true);
            advanceBtn.setText("Advance status");
            cancelBtn.setDisable(true);
            return;
        }
        itemsTable.getItems().setAll(o.getItems());
        detailTitle.setText("Order " + o.getOrderId() + " \u2022 " + Ui.label(o.getStatus()));
        if (o.getCustomer() != null) {
            customerInfo.setText(o.getCustomer().getFullname() + "  |  " + o.getCustomer().getPhone()
                    + "  |  " + o.getCustomer().getEmail() + "  |  " + Ui.date(o.getOrderDate()));
        } else {
            customerInfo.setText(Ui.date(o.getOrderDate()));
        }
        detailTotal.setText("Total: " + Ui.money(o.calculateTotalPrice()));

        OrderStatus next = Ui.nextStatus(o.getStatus());
        confirmBtn.setDisable(o.getStatus() != OrderStatus.PENDING);
        advanceBtn.setDisable(next == null);
        advanceBtn.setText(next == null ? "Advance status" : "Mark as " + Ui.label(next));
        cancelBtn.setDisable(!Ui.isCancellable(o.getStatus()));
    }

    // ---------- actions ----------

    private void confirmSelected() {
        Order o = table.getSelectionModel().getSelectedItem();
        if (o == null) return;
        if (orderManager.confirmOrder(o.getOrderId())) {
            Ui.setStatus(statusLabel, "Order " + o.getOrderId() + " confirmed and stock updated.", false);
        } else {
            Ui.setStatus(statusLabel, "Could not confirm. Check that every item is still in stock.", true);
        }
        refresh();
    }

    private void advanceSelected() {
        Order o = table.getSelectionModel().getSelectedItem();
        if (o == null) return;
        OrderStatus next = Ui.nextStatus(o.getStatus());
        if (next != null && orderManager.updateOrderStatus(o.getOrderId(), next)) {
            Ui.setStatus(statusLabel, "Order " + o.getOrderId() + " is now " + Ui.label(next) + ".", false);
        } else {
            Ui.setStatus(statusLabel, "Could not update the status.", true);
        }
        refresh();
    }

    private void cancelSelected() {
        Order o = table.getSelectionModel().getSelectedItem();
        if (o == null) return;

        String msg = o.getStatus() == OrderStatus.CONFIRMED
                ? "Cancel order " + o.getOrderId() + "? The items will go back into stock."
                : "Cancel order " + o.getOrderId() + "?";
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, msg, ButtonType.NO, ButtonType.YES);
        a.setHeaderText(null);
        a.showAndWait().ifPresent(b -> {
            if (b != ButtonType.YES) return;
            if (orderManager.cancelOrder(o.getOrderId())) {
                Ui.setStatus(statusLabel, "Order " + o.getOrderId() + " was cancelled.", false);
            } else {
                Ui.setStatus(statusLabel, "This order can no longer be cancelled.", true);
            }
            refresh();
        });
    }
}
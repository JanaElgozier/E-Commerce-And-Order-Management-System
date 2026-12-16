package gui;

import java.util.ArrayList;
import java.util.List;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import manager.OrderManager;
import model.Customer;
import model.Order;
import model.OrderItem;

/** Shows the logged-in customer's orders, with the items of the selected order. */
public class MyOrderPanel extends BorderPane {

    private final Customer customer;
    private final OrderManager orderManager;

    private final ObservableList<Order> data = FXCollections.observableArrayList();
    private final TableView<Order> table = Ui.ordersTable(false);
    private final TableView<OrderItem> itemsTable = Ui.itemsTable();

    private final Label detailTitle = new Label("Order details");
    private final Label detailTotal = new Label();
    private final Label statusLabel = new Label();
    private final Button cancelBtn = Ui.ghost("Cancel order", Ui.DANGER);

    public MyOrderPanel(Customer customer, OrderManager orderManager) {
        this.customer = customer;
        this.orderManager = orderManager;

        setPadding(new Insets(20));
        setStyle("-fx-background-color: white;");

        // header
        Button refreshBtn = Ui.ghost("Refresh", Ui.MUTED);
        refreshBtn.setOnAction(e -> refresh());
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox header = new HBox(10, Ui.title("My orders"), spacer, refreshBtn);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(0, 0, 14, 0));
        setTop(header);

        // list + details
        table.setItems(data);
        table.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> showDetail(sel));

        detailTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + Ui.INK + ";");
        detailTotal.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + Ui.INK + ";");
        cancelBtn.setOnAction(e -> cancelSelected());

        Region spacer2 = new Region();
        HBox.setHgrow(spacer2, Priority.ALWAYS);
        HBox actions = new HBox(10, cancelBtn, spacer2, detailTotal);
        actions.setAlignment(Pos.CENTER_LEFT);

        VBox details = new VBox(8, detailTitle, itemsTable, statusLabel, actions);
        details.setPadding(new Insets(12, 0, 0, 0));
        VBox.setVgrow(itemsTable, Priority.ALWAYS);

        SplitPane split = new SplitPane(table, details);
        split.setOrientation(Orientation.VERTICAL);
        split.setDividerPositions(0.5);
        setCenter(split);

        refresh();
    }

    /** Reload the customer's orders (call when the tab is shown or after placing an order). */
    public void refresh() {
        Order selected = table.getSelectionModel().getSelectedItem();
        String selectedId = selected == null ? null : selected.getOrderId();

        List<Order> list = new ArrayList<>(orderManager.getOrdersByCustomer(customer.getId()));
        Ui.sortNewestFirst(list);
        data.setAll(list);

        if (selectedId != null) {
            for (Order o : data) {
                if (o.getOrderId().equals(selectedId)) {
                    table.getSelectionModel().select(o);
                    break;
                }
            }
        }
        table.refresh();
        showDetail(table.getSelectionModel().getSelectedItem());
    }

    private void showDetail(Order o) {
        if (o == null) {
            itemsTable.getItems().clear();
            detailTitle.setText("Order details");
            detailTotal.setText("");
            cancelBtn.setDisable(true);
            return;
        }
        itemsTable.getItems().setAll(o.getItems());
        detailTitle.setText("Order " + o.getOrderId() + " \u2022 " + Ui.label(o.getStatus()));
        detailTotal.setText("Total: " + Ui.money(o.calculateTotalPrice()));
        cancelBtn.setDisable(!Ui.isCancellable(o.getStatus()));
    }

    private void cancelSelected() {
        Order o = table.getSelectionModel().getSelectedItem();
        if (o == null) return;

        Alert a = new Alert(Alert.AlertType.CONFIRMATION,
                "Cancel order " + o.getOrderId() + "?", ButtonType.NO, ButtonType.YES);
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
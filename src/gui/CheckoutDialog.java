package gui;

import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.layout.*;
import manager.OrderManager;
import model.Cart;
import model.CartItem;
import model.Customer;
import model.Order;

/**
 * Review-and-confirm step before an order is created.
 * showAndWait() returns the created Order, or empty if the customer cancelled.
 */
public class CheckoutDialog extends Dialog<Order> {

    private Order createdOrder;

    public CheckoutDialog(Customer customer, Cart cart, OrderManager orderManager) {
        setTitle("Checkout");
        setHeaderText("Review your order");

        DialogPane pane = getDialogPane();
        ButtonType confirmType = new ButtonType("Place order", ButtonData.OK_DONE);
        pane.getButtonTypes().addAll(ButtonType.CANCEL, confirmType);
        pane.setPrefWidth(520);

        // customer details
        GridPane info = new GridPane();
        info.setHgap(12);
        info.setVgap(4);
        addInfoRow(info, 0, "Name", customer.getFullname());
        addInfoRow(info, 1, "Phone", customer.getPhone());
        addInfoRow(info, 2, "Email", customer.getEmail());

        // items
        TableView<CartItem> items = new TableView<>();
        items.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        items.setPrefHeight(190);
        items.getColumns().add(Ui.<CartItem>textCol("Product", i -> i.getProduct().getName()));
        items.getColumns().add(Ui.<CartItem>textCol("Quantity", i -> String.valueOf(i.getQuantity())));
        items.getColumns().add(Ui.<CartItem>textCol("Subtotal", i -> Ui.money(i.getSubtotal())));
        items.getItems().setAll(cart.getItems());

        Label total = new Label("Total: " + Ui.money(cart.calcTotalPrice()));
        total.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: " + Ui.INK + ";");

        Label error = new Label();
        error.setWrapText(true);

        VBox content = new VBox(12, info, items, total, error);
        content.setPadding(new Insets(10, 0, 0, 0));
        pane.setContent(content);

        // create the order when the button is pressed; keep the dialog open if it fails
        Button confirmBtn = (Button) pane.lookupButton(confirmType);
        confirmBtn.setStyle("-fx-background-color: " + Ui.ACCENT + "; -fx-text-fill: white; -fx-font-weight: bold;");
        confirmBtn.addEventFilter(ActionEvent.ACTION, e -> {
            Order order = orderManager.createOrder(customer, cart);
            if (order == null) {
                Ui.setStatus(error, "Could not place the order. Check that every item is still in stock.", true);
                e.consume();
            } else {
                createdOrder = order;
            }
        });

        setResultConverter(bt -> bt == confirmType ? createdOrder : null);
    }

    private void addInfoRow(GridPane grid, int row, String label, String value) {
        Label l = new Label(label);
        l.setStyle("-fx-text-fill: " + Ui.MUTED + ";");
        grid.add(l, 0, row);
        grid.add(new Label(value == null ? "" : value), 1, row);
    }
}
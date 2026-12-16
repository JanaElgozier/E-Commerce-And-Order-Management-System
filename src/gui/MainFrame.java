package gui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import manager.OrderManager;
import model.Cart;
import model.Customer;
import model.User;

/**
 * Main window shown after login. The tabs depend on who is logged in:
 *  - Customer: Products (if provided), Cart, My orders
 *  - Employee / Admin (Manage_Orders permission): Orders management
 */
public class MainFrame extends BorderPane {

    private final TabPane tabs = new TabPane();
    private Tab myOrdersTab;

    /**
     * @param productsView an existing products screen to show as the first tab (may be null)
     * @param onLogout     called when the user presses Log out (e.g. go back to the login screen)
     */
    public MainFrame(User user, Cart cart, OrderManager orderManager, Node productsView, Runnable onLogout) {
        setStyle("-fx-background-color: white;");
        setTop(buildHeader(user, onLogout));

        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabs.getSelectionModel().selectedItemProperty().addListener((obs, old, tab) -> {
            if (tab != null && tab.getUserData() instanceof Runnable) {
                ((Runnable) tab.getUserData()).run(); // refresh the screen being opened
            }
        });
        setCenter(tabs);

        if (productsView != null) {
            addTab("Products", productsView, null);
        }

        if (user instanceof Customer) {
            Customer customer = (Customer) user;

            MyOrderPanel myOrders = new MyOrderPanel(customer, orderManager);
            CartPanel cartPanel = new CartPanel(cart, customer, orderManager,
                    () -> tabs.getSelectionModel().select(myOrdersTab));

            addTab("Cart", cartPanel, cartPanel::refresh);
            myOrdersTab = addTab("My orders", myOrders, myOrders::refresh);
        }

        if (user.hasPermission("Manage_Orders")) {
            OrderManagementPanel management = new OrderManagementPanel(orderManager);
            addTab("Orders", management, management::refresh);
        }

        if (tabs.getTabs().isEmpty()) {
            tabs.getTabs().add(new Tab("Home", new Label("There is nothing to show for this account yet.")));
        }
    }

    /** Lets the application add extra screens (profile, admin tools...) after construction. */
    public Tab addScreen(String title, Node content, Runnable onShow) {
        return addTab(title, content, onShow);
    }

    private Tab addTab(String title, Node content, Runnable onShow) {
        Tab tab = new Tab(title, content);
        tab.setUserData(onShow);
        tabs.getTabs().add(tab);
        return tab;
    }

    private HBox buildHeader(User user, Runnable onLogout) {
        Label brand = new Label("Store");
        brand.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: " + Ui.INK + ";");

        Label who = new Label(user.getFullname() + " (" + user.getRole() + ")");
        who.setStyle("-fx-text-fill: " + Ui.MUTED + ";");

        Button logout = Ui.ghost("Log out", Ui.MUTED);
        logout.setOnAction(e -> {
            if (onLogout != null) onLogout.run();
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox bar = new HBox(14, brand, spacer, who, logout);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(12, 20, 12, 20));
        bar.setStyle("-fx-border-color: transparent transparent #e5e7eb transparent;");
        return bar;
    }
}
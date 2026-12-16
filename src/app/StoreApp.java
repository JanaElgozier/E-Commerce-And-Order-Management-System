package app;

import gui.*;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import model.Cart;
import model.Customer;
import model.User;

public class StoreApp extends Application {

    private Stage stage;
    private AppContext ctx;

    @Override
    public void start(Stage primaryStage) {
        this.stage = primaryStage;
        this.ctx = new AppContext();
        showLogin();
        stage.show();
    }

    private void showLogin() {
        ctx.auth.logout();
        LoginFrame login = new LoginFrame(stage, ctx.auth, ctx.userManager, this::showMain);
        stage.setScene(login.createScene());
        stage.setTitle("E-Commerce & Order Management - Login");
        stage.setWidth(420);
        stage.setHeight(340);
        stage.centerOnScreen();
    }

    private void showMain(User user) {
        boolean isCustomer = user instanceof Customer;
        boolean isAdmin = "Admin".equalsIgnoreCase(user.getRole());

        Cart cart = isCustomer ? new Cart(null) : null;

        ProductBrowsePanel browse = new ProductBrowsePanel(
                ctx.productManager, ctx.categoryManager, ctx.inventoryManager, cart, () -> { });

        MainFrame frame = new MainFrame(user, cart, ctx.orderManager, browse, this::showLogin);

        if (isAdmin) {
            ProductManagementPanel productMgmt =
                    new ProductManagementPanel(ctx.productManager, ctx.categoryManager);
            frame.addScreen("Manage Products", productMgmt, productMgmt::refreshCategories);

            frame.addScreen("Categories", new CategoryPanel(ctx.categoryManager), null);

            InventoryPanel inventory = new InventoryPanel(ctx.inventoryManager, ctx.productManager);
            frame.addScreen("Inventory", inventory, inventory::refresh);

            frame.addScreen("Users", new UserManagementPanel(ctx.userManager, user), null);
            frame.addScreen("Reports", new ReportsPanel(ctx.reportManager), null);
        }

        frame.addScreen("Profile", new ProfilePanel(ctx.userManager, user), null);

        stage.setScene(new Scene(frame, 1100, 700));
        stage.setTitle("E-Commerce & Order Management - " + user.getFullname());
        stage.centerOnScreen();
    }
}

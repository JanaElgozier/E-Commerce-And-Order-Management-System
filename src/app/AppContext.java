package app;
import manager.*;
import model.Admin;

public class AppContext {
    public final UserManager userManager;
    public final CategoryManager categoryManager;
    public final ProductManager productManager;
    public final InventoryManager inventoryManager;
    public final OrderManager orderManager;
    public final ReportManager reportManager;
    public final AuthenticationManager auth;

    public AppContext(){
        userManager = new UserManager();
        categoryManager = new CategoryManager();
        productManager = new ProductManager(categoryManager);
        inventoryManager = new InventoryManager(productManager);
        orderManager = new OrderManager(inventoryManager, productManager);
        reportManager = new ReportManager(orderManager, inventoryManager, productManager);
        auth = new AuthenticationManager(userManager.getUsers());

        if(userManager.getUsers().isEmpty()){
            Admin defaultAdmin = new Admin("A1", "admin123", "System Admin", "admin@example.com","01000000000");
            userManager.addUser(defaultAdmin, defaultAdmin);
    }

}
}


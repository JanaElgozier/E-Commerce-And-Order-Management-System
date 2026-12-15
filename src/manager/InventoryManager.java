package manager;
 
import model.Product;
import java.util.ArrayList;
import java.util.List;
 
public class InventoryManager {
    public static final int LOW_STOCK_THRESHOLD = 5;
 
    private ProductManager productManager;
 
    public InventoryManager(ProductManager productManager) {
    if (productManager == null) {
        throw new IllegalArgumentException("ProductManager cannot be null");
    }

    this.productManager = productManager;
}
 
    // Get Available Quantity (-1 if product does not exist)
    public int getAvailableQuantity(String productCode) {
        Product p = productManager.findByProductCode(productCode);
        if (p == null) return -1;
        return p.getAvailableQuantity();
    }
 
    // Check If Product Is In Stock
    public boolean isInStock(String productCode) {
        return getAvailableQuantity(productCode) > 0;
    }
 
    // Check If Requested Quantity Is Available
    public boolean hasEnoughStock(String productCode, int requestedQty) {
        Product p = productManager.findByProductCode(productCode);
        if (p == null || requestedQty <= 0) return false;
        return requestedQty <= p.getAvailableQuantity();
    }
 
    // Stock Validation: returns null if valid, otherwise an error message
    public String validateQuantity(String productCode, int requestedQty) {
        Product p = productManager.findByProductCode(productCode);
        if (p == null) {
            return "This Product Does Not Exist.";
        }
        if (requestedQty <= 0) {
            return "Quantity must be at least 1.";
        }
        if (p.getAvailableQuantity() == 0) {
            return "\"" + p.getName() + "\" is out of stock.";
        }
        if (requestedQty > p.getAvailableQuantity()) {
            return "Only " + p.getAvailableQuantity() + " of \"" + p.getName()
                    + "\" available. You requested " + requestedQty + ".";
        }
        return null;
    }
 
    // Set Stock To A New Value
    public boolean updateStock(String productCode, int newQuantity) {
        Product p = productManager.findByProductCode(productCode);
        if (p == null) {
            System.out.println("This Product Does Not Exist.");
            return false;
        }
        if (newQuantity < 0) {
            System.out.println("Quantity cannot be negative.");
            return false;
        }
        p.setAvailableQuantity(newQuantity);
        productManager.saveProducts();
        return true;
    }
 
    // Add New Stock (restock)
    public boolean addStock(String productCode, int amount) {
        Product p = productManager.findByProductCode(productCode);
        if (p == null || amount <= 0) {
            System.out.println("Incorrect Input Operations.");
            return false;
        }
        p.setAvailableQuantity(p.getAvailableQuantity() + amount);
        productManager.saveProducts();
        return true;
    }
 
    // Reduce Stock (used when an order is confirmed); refuses if not enough stock
    public boolean reduceStock(String productCode, int quantity) {
        if (validateQuantity(productCode, quantity) != null) {
            return false;
        }
        Product p = productManager.findByProductCode(productCode);
        p.setAvailableQuantity(p.getAvailableQuantity() - quantity);
        productManager.saveProducts();
        return true;
    }
 
    // Products With Stock <= threshold
    public List<Product> getLowStockProducts(int threshold) {
        List<Product> results = new ArrayList<>();
        for (Product p : productManager.getAllProducts()) {
            if (p.getAvailableQuantity() <= threshold)
                results.add(p);
        }
        return results;
    }
 
    // Out Of Stock Products
    public List<Product> getOutOfStockProducts() {
        return getLowStockProducts(0);
    }
}
 
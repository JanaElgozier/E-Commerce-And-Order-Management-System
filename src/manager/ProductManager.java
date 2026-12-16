package manager;
import io.FileHandler;
import model.Product;
import model.Category;
import java.util.ArrayList;
import java.util.List;

public class ProductManager{
    private List<Product> products = new ArrayList<>();
    private CategoryManager categoryManager;
    public ProductManager(CategoryManager categoryManager) {
    if (categoryManager == null) {
        throw new IllegalArgumentException("CategoryManager cannot be null");
    }

    this.categoryManager = categoryManager;
    loadProducts();
}

    
    public boolean addProduct(Product p){
        if(p == null || p.getName() == null || p.getName().trim().isEmpty() || 
        p.getProductCode() == null || p.getProductCode().trim().isEmpty() || 
        p.getDescription() == null || p.getDescription().trim().isEmpty()){
            System.out.println("Incorrect Input Operations.");
            return false;
        }

        if(p.getPrice() <= 0 || p.getAvailableQuantity() < 0){
            System.out.println("Price must be greater than 0 and quantity cannot be negative.");
            return false;
        }

        if(p.getCategory() == null || categoryManager.findById(p.getCategory().getCategoryId()) == null){
            System.out.println("Invalid or Non-Existent Category.");
            return false;
        }

        if(findByProductCode(p.getProductCode()) != null){
            System.out.println("This Product Already Exists.");
            return false;
        }

        products.add(p);
        saveProducts();
        return true;
    }

    // Search & Find By ProductCode
    public Product findByProductCode(String productCode){
        if(productCode == null) return null;

        for(Product p: products){
            if(p.getProductCode().equalsIgnoreCase(productCode.trim()))
                return p;
        }

        return null;
    }

    
    public boolean updateProduct(String productCode, String newName, String newDescription, double newPrice, int newAvailableQuantity, Category newCategory){
        Product p = findByProductCode(productCode);
        if(p == null){
            System.out.println("This Product Does Not Exist.");
            return false;
        }

        if(newName == null || newName.trim().isEmpty() || newDescription == null || newDescription.trim().isEmpty() || newPrice <=0 || newAvailableQuantity < 0){
            System.out.println("Incorrect Input Operations.");
            return false;
        }

        if(newCategory == null || categoryManager.findById(newCategory.getCategoryId()) == null){
            System.out.println("Invalid or Non-Existent Category.");
            return false;
        }

        p.setName(newName.trim());
        p.setDescription(newDescription.trim());
        p.setPrice(newPrice);
        p.setAvailableQuantity(newAvailableQuantity);
        p.setCategory(newCategory);
        saveProducts();
        return true;
    }

    
    public boolean deleteProduct(String productCode){
        Product p = findByProductCode(productCode);
        if(p == null){
            System.out.println("This Product Does Not Exist.");
            return false;
        }

        products.remove(p);
        saveProducts();
        return true;
    }

    
    public List<Product> getAllProducts(){
        return new ArrayList<>(products);
    }

    public List<Product> getProductsByCategory(String categoryId) {
        List<Product> results = new ArrayList<>();
        if (categoryId == null || categoryId.trim().isEmpty()) {
            return results;
        }

        for (Product p : products) {
            if (p.getCategory() != null && p.getCategory().getCategoryId().equalsIgnoreCase(categoryId.trim()))
                results.add(p);
        }
        return results;
    }

    
    public List<Product> searchProducts(String keyword) {
        List<Product> results = new ArrayList<>();
        if (keyword == null || keyword.trim().isEmpty()) {
            return results;
        }

        String lowerKey = keyword.toLowerCase().trim();
        for (Product p : products) {
            if (p.getName().toLowerCase().contains(lowerKey) ||
                p.getProductCode().toLowerCase().contains(lowerKey)) {
                results.add(p);
            }
        }
        return results;
    }

    
    public List<Product> searchByPriceRange(double minPrice, double maxPrice) {
        List<Product> results = new ArrayList<>();
        if (minPrice < 0 || maxPrice < minPrice) {
            return results;
        }

        for (Product p : products) {
            if (p.getPrice() >= minPrice && p.getPrice() <= maxPrice) {
                results.add(p);
            }
        }
        return results;
    }
    public void saveProducts() {
    FileHandler.saveToFile(products, "data/products.dat");
}

@SuppressWarnings("unchecked")
private void loadProducts() {
    Object data = FileHandler.readFromFile("data/products.dat");
    if (data instanceof List<?>) {
        products = (List<Product>) data;
        for (Product p : products) {
            if (p.getCategory() != null) {
                Category real = categoryManager.findById(p.getCategory().getCategoryId());
                if (real != null) p.setCategory(real);
            }
        }
    }
}
}
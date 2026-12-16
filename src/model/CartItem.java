package model;

public class CartItem {
    private Product product;
    private int quantity;

    public CartItem(){
        this.product = null;
        this.quantity = 0;
    }

    public CartItem(Product product, int quantity) {
        if (product == null || quantity <= 0 || quantity > product.getAvailableQuantity()) {
            throw new IllegalArgumentException("Invalid product or quantity exceeds available stock.");
        }
        this.product = product;
        this.quantity = quantity;
    }

    public Product getProduct(){
        return product;
    }

    public void setProduct(Product product){
        if(product != null && quantity > 0 && quantity <= product.getAvailableQuantity()){
            this.product = product;
        }
    }

    public int getQuantity(){
        return quantity;
    }

    public void setQuantity(int quantity){
        if(this.product != null){
            if (quantity > 0 && quantity <= this.product.getAvailableQuantity()){
                this.quantity = quantity;
            }
        }
    }

    public double getSubtotal(){
        if (this.product != null){
            return this.quantity * this.product.getPrice();
        }
        return 0;        
    }
}
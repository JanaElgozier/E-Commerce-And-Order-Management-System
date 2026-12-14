package src.model;

import java.util.*;
import src.manager.ProductManager;

public class Cart {
    private final List<CartItem> items = new Arraylist<>();

    public Cart(){
    }
    
    public Cart (List<CartItem> items){
        if (items != null) 
            this.items.addAll(items);
    }
    
    public boolean addToCart( Product product , int quantity ){
        if ( product == null || quantity <= 0 ){
            return false;
        }
        
        CartItem findingItem = findItemByCode(product.getProductCode());
        if(findingItem != null){
            int newQuantity = findingItem.getQuantity() + quantity ;
            if(newQuantity > product.getAvailableQuantity()){
                return false;
            }
            findingItem.setQuantity(newQuantity);
            return true;
        }
        
        if (quantity > product.getAvailableQuantity()){
            return false;
        }

        items.add (new CartItem(product , quantity));
        return true;
    }

    public boolean removeFromCart(String productCode){
        if (productCode == null || productCode.trim().isEmpty()){
            return false;
        }
        CartItem findingItem = findItemByCode(productCode.trim());
        if (findingItem == null){
            return false;
        }
        return items.remove(findingItem);
    }

    public boolean updateQuantity(String productCode , int newQuantity){
        if (productCode == null || productCode.trim().isEmpty()){
            return false;
        }

        CartItem findingItem = findItemByCode(productCode.trim());
        if(findingItem == null){
            return false;
        }
        if(newQuantity <= 0){
            return items.remove(findingItem);
        }
        if(newQuantity > findingItem.getProduct().getAvailableQuantity()){
            return false;
        }
        findingItem.setQuantity(newQuantity);
        return true;
    }

    public double calcTotalPrice(){
        double total = 0.0;
        for (CartItem item : items) {
            total += item.getSubtotal();
        }
        return total;
    }

    public void displayCart(){
        if(items.isEmpty()){
            System.out.println("cart is empty.");
        }
        else{
            System.out.println("Cart contents");
            System.out.println("_______________________");
            int i = 1;
            for(CartItem item : items){
                Product p = item.getProduct(); 
                System.out.println(i + "_" + "Product Name: "+ p.getName() + "\nProductCode: " + p.getProductCode() 
                                    + "\nPrice: " + p.getPrice() + "\nQuantity: " + item.getQuantity() + 
                                    "Total Price" + item.getSubtotal());
                System.out.println("___________________________________");
                i++;
            }
            System.out.println("Total Price: " + calcTotalPrice());
        }
    }

    public List<CartItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public void clearCart(){
        items.clear();
    }

    private CartItem findItemByCode(String productCode) {
        if (productCode == null || productCode.trim().isEmpty()) {
            return null;
        }
        for (CartItem item : items) {
            if(item != null && item.getProduct() != null){
                if (item.getProduct().getProductCode() != null
                        && item.getProduct().getProductCode().equalsIgnoreCase(productCode.trim())) {
                    return item;
                }
            }
        }
        return null;
    }
}
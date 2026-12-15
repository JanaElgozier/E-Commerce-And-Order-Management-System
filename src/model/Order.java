package model;
import java.util.*;
import java.io.Serializable;
import java.time.LocalDateTime;
public class Order implements Serializable {
    private String orderId;
    private Customer customer;
    private List<OrderItem> items;
    private OrderStatus status;
    private LocalDateTime orderDate;

    public Order(String orderId, Customer customer, List<OrderItem> items) {
        this.orderId = orderId;
        this.customer = customer;
        this.items=new ArrayList<>();
        if (items != null) {
            for (OrderItem item : items) {
                if (item != null) {
                    this.items.add(item);
                }
            }
        }
        this.status = OrderStatus.PENDING;
        this.orderDate = LocalDateTime.now();
    }

    public String getOrderId() {
        return orderId;
    }
    public Customer getCustomer() {
        return customer;
    }
    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }
    public OrderStatus getStatus() {
        return status;
    }
    public void setStatus(OrderStatus status) {
        if(status !=null){
            this.status = status;
        }
    }
    public LocalDateTime getOrderDate() {
        return orderDate;
    }

    public double calculateTotalPrice(){
        double total = 0.0;
        for (OrderItem item : items) {
            if (item != null) {
                total += item.getSubtotal();
            }
        }
        return total;
    }

    public void displayOrder(){
        System.out.println("Order ID: " + orderId);
        System.out.println("Customer: " + (customer != null ? customer.getFullname() : "Unknown"));
        System.out.println("Order Date: " + orderDate);
        System.out.println("Order Status: " + status);
        System.out.println("--------Items:--------");
        for (OrderItem item : items) {
            if(item != null && item.getProduct() != null){
                System.out.println(item.getProduct().getName()+" - Quantity: " + item.getQuantity() + " - Price at Purchase: " + item.getPriceAtPurchase() + " - Subtotal: " + item.getSubtotal());
            }
        }
        System.out.println("Total Price: " + calculateTotalPrice());






    }

}
package manager;
import model.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import io.FileHandler;

public class OrderManager  {

    private List<Order> orders = new ArrayList<>();

    private InventoryManager inventoryManager;

    public OrderManager(InventoryManager inventoryManager) {
        if (inventoryManager == null) {
        throw new IllegalArgumentException("InventoryManager cannot be null");
    }

    this.inventoryManager = inventoryManager;
    loadOrders();
}
    private String generateOrderId() {
        return "ORD-" + UUID.randomUUID().toString().substring(0, 8);
    }

    
    public Order createOrder(Customer customer, Cart cart) {

        if (customer == null || cart == null || cart.getItems().isEmpty()) {
            return null;
        }

        List<OrderItem> orderItems = new ArrayList<>();

        
        for (CartItem item : cart.getItems()) {

            if (item == null || item.getProduct() == null) {
                return null;
            }

            String error = inventoryManager.validateQuantity(
                item.getProduct().getProductCode(),
                item.getQuantity()
            );

            if (error != null) {
                System.out.println(error);
                return null;
            }

            orderItems.add(new OrderItem(item.getProduct(), item.getQuantity()));
        }

        
        Order order = new Order(
            generateOrderId(),
            customer,
            orderItems
        );

        orders.add(order);
        saveOrders();

        cart.clearCart();

        return order;
    }

    
    public boolean confirmOrder(String orderId) {

        Order order = getOrderById(orderId);

        if (order == null || order.getStatus() != OrderStatus.PENDING) {
            return false;
        }

        
        for (OrderItem item : order.getItems()) {

            String error = inventoryManager.validateQuantity(
                item.getProduct().getProductCode(),
                item.getQuantity()
            );

            if (error != null) {
                System.out.println(error);
                return false;
            }
        }

        
        List<OrderItem> reducedItems = new ArrayList<>();

        for (OrderItem item : order.getItems()) {

            boolean reduced = inventoryManager.reduceStock(
                item.getProduct().getProductCode(),
                item.getQuantity()
            );

            if (!reduced) {

                
                for (OrderItem reducedItem : reducedItems) {
                    inventoryManager.addStock(
                        reducedItem.getProduct().getProductCode(),
                        reducedItem.getQuantity()
                    );
                }

                return false;
            }

            reducedItems.add(item);
        }

        order.setStatus(OrderStatus.CONFIRMED);
        saveOrders();

        return true;
    }

    
    public boolean cancelOrder(String orderId) {

        Order order = getOrderById(orderId);

        if (order == null) {
            return false;
        }

        if (order.getStatus() != OrderStatus.PENDING &&
            order.getStatus() != OrderStatus.CONFIRMED) {
            return false;
        }

        
        if (order.getStatus() == OrderStatus.CONFIRMED) {

            for (OrderItem item : order.getItems()) {

                inventoryManager.addStock(
                    item.getProduct().getProductCode(),
                    item.getQuantity()
                );
            }
        }

        order.setStatus(OrderStatus.CANCELLED);
        saveOrders();

        return true;
    }

    
    public boolean updateOrderStatus(String orderId, OrderStatus newStatus) {
    Order order = getOrderById(orderId);
    if (order == null || newStatus == null) return false;

    OrderStatus cur = order.getStatus();
    if (cur == newStatus) return false;

    switch (newStatus) {
        case CONFIRMED:
            return confirmOrder(orderId);      
        case CANCELLED:
            return cancelOrder(orderId);       
        case PROCESSING:
            if (cur != OrderStatus.CONFIRMED) return false;
            break;
        case SHIPPED:
            if (cur != OrderStatus.PROCESSING) return false;
            break;
        case DELIVERED:
            if (cur != OrderStatus.SHIPPED) return false;
            break;
        default:
            return false;
    }

    order.setStatus(newStatus);
    saveOrders();
    return true;
}


public boolean cancelOrderByCustomer(String orderId, String customerId) {
    Order order = getOrderById(orderId);
    if (order == null || order.getCustomer() == null || customerId == null) return false;
    if (!order.getCustomer().getId().equalsIgnoreCase(customerId.trim())) return false;
    return cancelOrder(orderId);   
}

    
    public Order getOrderById(String orderId) {

        if (orderId == null) {
            return null;
        }

        for (Order order : orders) {

            if (order.getOrderId().equalsIgnoreCase(orderId.trim())) {
                return order;
            }
        }

        return null;
    }

    
    public List<Order> getAllOrders() {
        return new ArrayList<>(orders);
    }

    
    public List<Order> getOrdersByCustomer(String customerId) {

        List<Order> results = new ArrayList<>();

        if (customerId == null) {
            return results;
        }

        for (Order order : orders) {

            if (order.getCustomer() != null &&
                order.getCustomer().getId().equalsIgnoreCase(customerId.trim())) {

                results.add(order);
            }
        }

        return results;
    }

    private void saveOrders() {
    FileHandler.saveToFile(orders, "data/orders.dat");
}

@SuppressWarnings("unchecked")
private void loadOrders() {

    Object data = FileHandler.readFromFile("data/orders.dat");

    if (data instanceof List<?>) {
        orders = (List<Order>) data;
    }
}
}
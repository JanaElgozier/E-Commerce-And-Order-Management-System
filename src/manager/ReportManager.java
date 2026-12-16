package manager;

import java.time.LocalDate;
import java.util.*;
import model.*;

public class ReportManager {
    private final OrderManager orderManager;
    private final ProductManager productManager;
    private final InventoryManager inventoryManager;

    public ReportManager(OrderManager om, ProductManager pm, InventoryManager im) {
        this.orderManager = om;
        this.productManager = pm;
        this.inventoryManager = im;
    }

    public List<Order> getAllOrders() {
        return orderManager.getAllOrders();
    }

    public double calculateTotalSales() {
        double total = 0;
        for (Order o : orderManager.getAllOrders()) {
            if (o.getStatus() != OrderStatus.PENDING && o.getStatus() != OrderStatus.CANCELLED)
                total += o.calculateTotalPrice();
        }
        return total;
    }

    public List<Order> getOrdersByDate(LocalDate from, LocalDate to) {
        List<Order> result = new ArrayList<>();
        if (from == null || to == null || to.isBefore(from)) return result;
        for (Order o : orderManager.getAllOrders()) {
            LocalDate d = o.getOrderDate().toLocalDate();
            if (!d.isBefore(from) && !d.isAfter(to)) result.add(o);
        }
        return result;
    }

    public List<Order> getOrdersByCustomer(String customerId) {
        return orderManager.getOrdersByCustomer(customerId);
    }

    public List<Order> getOrdersByStatus(OrderStatus status) {
        List<Order> result = new ArrayList<>();
        if (status == null) return result;
        for (Order o : orderManager.getAllOrders())
            if (o.getStatus() == status) result.add(o);
        return result;
    }


    public double calculateTotalSales(LocalDate from, LocalDate to) {
        double total = 0;
        for (Order o : getOrdersByDate(from, to)) {
            if (o.getStatus() != OrderStatus.PENDING && o.getStatus() != OrderStatus.CANCELLED)
                total += o.calculateTotalPrice();
        }
        return total;
    }

    public List<Map.Entry<String, Integer>> getMostOrderedProducts(int topN) {
        Map<String, Integer> counts = new HashMap<>();
        for (Order o : orderManager.getAllOrders()) {
            if (o.getStatus() == OrderStatus.CANCELLED) continue;
            for (OrderItem it : o.getItems()) {
                String code = it.getProduct().getProductCode();
                counts.merge(code, it.getQuantity(), Integer::sum);
            }
        }
        List<Map.Entry<String, Integer>> list = new ArrayList<>(counts.entrySet());
        list.sort((a, b) -> b.getValue() - a.getValue());
        return list.size() > topN ? new ArrayList<>(list.subList(0, topN)) : list;
    }

    public String getProductName(String code) {
        Product p = productManager.findByProductCode(code);
        return p != null ? p.getName() : code;
    }

    
    public List<Product> getStockLevels() {
        return productManager.getAllProducts();
    }

    public List<Product> getLowStock() {
        return inventoryManager.getLowStockProducts(InventoryManager.LOW_STOCK_THRESHOLD);
    }

    public List<Order> getCustomerOrderHistory(String customerId) {
        return orderManager.getOrdersByCustomer(customerId);
    }
}
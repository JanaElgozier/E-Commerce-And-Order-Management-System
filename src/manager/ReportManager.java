package src.manager;

import src.model.*;
import java.util.*;
import java.util.stream.Collectors;

public class ReportManager {
    private final OrderManager orderManager;
    private final InventoryManager inventoryManager;

    public ReportManager(OrderManager orderManager, InventoryManager inventoryManager) {
        if (orderManager == null || inventoryManager == null)
            throw new IllegalArgumentException("Managers cannot be null");
        this.orderManager = orderManager;
        this.inventoryManager = inventoryManager;
    }

    // Order Report (status = null يعني كل الطلبات)
    public List<Order> getOrderReport(OrderStatus status) {
        return orderManager.getAllOrders().stream()
                .filter(o -> status == null || o.getStatus() == status)
                .collect(Collectors.toList());
    }

    // الطلبات المحسوبة كمبيعات (مش PENDING ولا CANCELLED)
    private List<Order> getSoldOrders() {
        return orderManager.getAllOrders().stream()
                .filter(o -> o.getStatus() != OrderStatus.PENDING && o.getStatus() != OrderStatus.CANCELLED)
                .collect(Collectors.toList());
    }

    // Sales Report: إجمالي المبيعات
    public double getTotalSales() {
        return getSoldOrders().stream().mapToDouble(Order::calculateTotalPrice).sum();
    }

    // Product Report: أكثر المنتجات طلباً
    public List<Map.Entry<String, Integer>> getTopProducts(int limit) {
        Map<String, Integer> counts = new HashMap<>();
        for (Order o : getSoldOrders())
            for (OrderItem item : o.getItems())
                if (item != null && item.getProduct() != null)
                    counts.merge(item.getProduct().getName(), item.getQuantity(), Integer::sum);

        return counts.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(limit)
                .collect(Collectors.toList());
    }

    // Product Report: المنتجات قليلة المخزون
    public List<Product> getLowStockProducts() {
        return inventoryManager.getLowStockProducts(InventoryManager.LOW_STOCK_THRESHOLD);
    }

    // Customer Report: تاريخ طلبات عميل
    public List<Order> getCustomerOrderHistory(String customerId) {
        return orderManager.getOrdersByCustomer(customerId);
    }
}
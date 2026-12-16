
package gui;
 
import manager.ReportManager;
import model.*;
 
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
 
import java.util.Map;
 
public class ReportsPanel extends BorderPane {
 
    private final ReportManager reportManager;
 
    private final ComboBox<String> reportType = new ComboBox<>();
    private final TextField customerIdField = new TextField();
    private final TextArea output = new TextArea();
 
    public ReportsPanel(ReportManager reportManager) {
        this.reportManager = reportManager;
 
        reportType.getItems().addAll(
                "All Orders",
                "Total Sales",
                "Top Products",
                "Low Stock Products",
                "Customer Order History");
        reportType.getSelectionModel().selectFirst();
 
        customerIdField.setPromptText("Customer ID");
 
        Button generate = new Button("Generate");
        generate.setOnAction(e -> generateReport());
 
        HBox top = new HBox(10, new Label("Report:"), reportType, customerIdField, generate);
        top.setPadding(new Insets(10));
 
        output.setEditable(false);
        output.setFont(Font.font("Monospaced", 13));
 
        setTop(top);
        setCenter(output);
    }
 
    private void generateReport() {
        StringBuilder sb = new StringBuilder();
 
        switch (reportType.getSelectionModel().getSelectedIndex()) {
            case 0 -> reportManager.getAllOrders().forEach(o -> appendOrder(sb, o));
 
            case 1 -> sb.append(String.format("Total Sales: %.2f", reportManager.calculateTotalSales()));
 
            case 2 -> {
                for (Map.Entry<String, Integer> e : reportManager.getMostOrderedProducts(5))
                    sb.append(reportManager.getProductName(e.getKey())).append(" (").append(e.getKey()).append(") - Sold: ").append(e.getValue()).append("\n");
            }
 
            case 3 -> {
                for (Product p : reportManager.getLowStock())
                    sb.append(p.getName()).append(" - Stock: ").append(p.getAvailableQuantity()).append("\n");
            }
 
            case 4 -> {
                String id = customerIdField.getText().trim();
                if (id.isEmpty()) {
                    new Alert(Alert.AlertType.WARNING, "Please enter a Customer ID.").showAndWait();
                    return;
                }
                reportManager.getCustomerOrderHistory(id).forEach(o -> appendOrder(sb, o));
            }
        }
 
        output.setText(sb.length() == 0 ? "No data found." : sb.toString());
    }
 
    private void appendOrder(StringBuilder sb, Order o) {
        sb.append(o.getOrderId()).append(" | ")
          .append(o.getCustomer() != null ? o.getCustomer().getFullname() : "Unknown").append(" | ")
          .append(o.getOrderDate().toLocalDate()).append(" | ")
          .append(o.getStatus()).append(" | ")
          .append(String.format("%.2f", o.calculateTotalPrice())).append("\n");
    }
}
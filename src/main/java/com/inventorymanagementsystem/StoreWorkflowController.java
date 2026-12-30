package com.inventorymanagementsystem;

import com.inventorymanagementsystem.entity.StoreOrder;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.net.URL;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;

public class StoreWorkflowController implements Initializable {
    @FXML private TextField stockItemNumber;
    @FXML private TextField stockItemName;
    @FXML private TextField stockCategory;
    @FXML private TextField stockPrice;
    @FXML private TextField stockQuantity;
    @FXML private TextField orderItemNumber;
    @FXML private TextField orderQuantity;
    @FXML private TextField customerPhone;
    @FXML private ListView<String> orderDraft;
    @FXML private TableView<StoreOrder> ordersTable;
    @FXML private TableView<StoreOrder> pendingOrdersTable;
    @FXML private TableColumn<StoreOrder, Integer> orderIdColumn;
    @FXML private TableColumn<StoreOrder, String> orderNumberColumn;
    @FXML private TableColumn<StoreOrder, String> orderCustomerColumn;
    @FXML private TableColumn<StoreOrder, String> orderDateColumn;
    @FXML private TableColumn<StoreOrder, BigDecimal> orderTotalColumn;
    @FXML private TableColumn<StoreOrder, String> orderStatusColumn;
    @FXML private TableColumn<StoreOrder, Integer> pendingIdColumn;
    @FXML private TableColumn<StoreOrder, String> pendingNumberColumn;
    @FXML private TableColumn<StoreOrder, String> pendingCustomerColumn;
    @FXML private TableColumn<StoreOrder, String> pendingDateColumn;
    @FXML private TableColumn<StoreOrder, BigDecimal> pendingTotalColumn;
    @FXML private ComboBox<Integer> reportMonth;
    @FXML private ComboBox<Integer> reportYear;
    @FXML private Label reportRevenue;
    @FXML private Label reportTransactions;

    private final StoreWorkflowService service = new StoreWorkflowService();
    private final Map<String, Integer> draftItems = new LinkedHashMap<>();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        configureOrderTables();
        int currentYear = LocalDate.now().getYear();
        reportMonth.setItems(FXCollections.observableArrayList(
                1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12));
        reportYear.setItems(FXCollections.observableArrayList(
                currentYear, currentYear - 1, currentYear - 2, currentYear - 3, currentYear - 4,
                currentYear - 5, currentYear - 6, currentYear - 7, currentYear - 8, currentYear - 9,
                currentYear - 10));
        reportMonth.setValue(LocalDate.now().getMonthValue());
        reportYear.setValue(currentYear);
        refreshOrders();
        refreshReport();
    }

    @FXML
    private void saveStock() {
        try {
            BigDecimal price = stockPrice.getText().trim().isEmpty()
                    ? null : new BigDecimal(stockPrice.getText().trim());
            service.addStock(stockItemNumber.getText(), stockItemName.getText(), stockCategory.getText(),
                    price, Integer.parseInt(stockQuantity.getText().trim()));
            stockItemNumber.clear();
            stockItemName.clear();
            stockCategory.clear();
            stockPrice.clear();
            stockQuantity.clear();
            showInformation("Stok barang berhasil disimpan dan riwayat stok masuk telah dicatat.");
        } catch (SQLException | IllegalArgumentException exception) {
            showError(exception);
        }
    }

    @FXML
    private void addOrderItem() {
        String itemNumber = orderItemNumber.getText().trim();
        try {
            if (itemNumber.isEmpty()) {
                throw new IllegalArgumentException("Kode barang wajib diisi.");
            }
            int quantity = Integer.parseInt(orderQuantity.getText().trim());
            if (quantity <= 0) {
                throw new IllegalArgumentException("Jumlah harus lebih besar dari nol.");
            }
            draftItems.merge(itemNumber, quantity, Math::addExact);
            orderDraft.setItems(FXCollections.observableArrayList(
                    draftItems.entrySet().stream()
                            .map(entry -> entry.getKey() + "  x  " + entry.getValue())
                            .collect(java.util.stream.Collectors.toList())));
            orderItemNumber.clear();
            orderQuantity.clear();
        } catch (IllegalArgumentException | ArithmeticException exception) {
            showError(exception);
        }
    }

    @FXML
    private void saveOrder() {
        try {
            String orderNumber = service.createOrder(draftItems, customerPhone.getText());
            draftItems.clear();
            orderDraft.getItems().clear();
            customerPhone.clear();
            refreshOrders();
            showInformation("Pesanan " + orderNumber + " tersimpan dengan status Menunggu Pembayaran.");
        } catch (SQLException | IllegalArgumentException | IllegalStateException exception) {
            showError(exception);
        }
    }

    @FXML
    private void confirmSelectedPayment() {
        StoreOrder selected = pendingOrdersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showInformation("Pilih pesanan yang akan dikonfirmasi.");
            return;
        }
        try {
            service.confirmPayment(selected.getId());
            refreshOrders();
            refreshReport();
            showInformation("Pembayaran berhasil dikonfirmasi. Stok dan pendapatan telah diperbarui.");
        } catch (SQLException | IllegalArgumentException | IllegalStateException exception) {
            showError(exception);
        }
    }

    @FXML
    private void cancelSelectedOrder() {
        StoreOrder selected = pendingOrdersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showInformation("Pilih pesanan yang akan dibatalkan.");
            return;
        }
        try {
            service.cancelOrder(selected.getId());
            refreshOrders();
            showInformation("Pesanan dibatalkan. Stok dan pendapatan tidak berubah.");
        } catch (SQLException | IllegalArgumentException exception) {
            showError(exception);
        }
    }

    @FXML
    private void refreshOrders() {
        try {
            var orders = FXCollections.observableArrayList(service.listOrders());
            ordersTable.setItems(orders);
            pendingOrdersTable.setItems(FXCollections.observableArrayList(
                    orders.filtered(order -> "PENDING".equals(order.getStatusCode()))));
        } catch (SQLException | IllegalArgumentException exception) {
            showError(exception);
        }
    }

    @FXML
    private void refreshReport() {
        if (reportMonth.getValue() == null || reportYear.getValue() == null) {
            return;
        }
        try {
            StoreWorkflowService.MonthlySummary summary =
                    service.getMonthlySummary(reportYear.getValue(), reportMonth.getValue());
            NumberFormat currency = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));
            reportRevenue.setText(currency.format(summary.getRevenue()));
            reportTransactions.setText(String.valueOf(summary.getTransactionCount()));
        } catch (Exception exception) {
            showError(exception);
        }
    }

    @FXML
    private void openInvoiceSearch() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("bills.fxml"));
            Stage stage = new Stage();
            stage.setTitle("Cari dan Cetak Faktur");
            stage.setScene(new Scene(root));
            stage.initOwner(ordersTable.getScene().getWindow());
            stage.show();
        } catch (java.io.IOException | RuntimeException exception) {
            showError(exception);
        }
    }

    private void configureOrderTables() {
        orderIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        orderNumberColumn.setCellValueFactory(new PropertyValueFactory<>("orderNumber"));
        orderCustomerColumn.setCellValueFactory(new PropertyValueFactory<>("customerName"));
        orderDateColumn.setCellValueFactory(new PropertyValueFactory<>("createdAt"));
        orderTotalColumn.setCellValueFactory(new PropertyValueFactory<>("totalAmount"));
        orderStatusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        pendingIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        pendingNumberColumn.setCellValueFactory(new PropertyValueFactory<>("orderNumber"));
        pendingCustomerColumn.setCellValueFactory(new PropertyValueFactory<>("customerName"));
        pendingDateColumn.setCellValueFactory(new PropertyValueFactory<>("createdAt"));
        pendingTotalColumn.setCellValueFactory(new PropertyValueFactory<>("totalAmount"));
    }

    private void showInformation(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Informasi");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showError(Exception exception) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Pesan Kesalahan");
        alert.setHeaderText(null);
        alert.setContentText(exception.getMessage() == null ? "Operasi tidak berhasil." : exception.getMessage());
        alert.showAndWait();
    }
}

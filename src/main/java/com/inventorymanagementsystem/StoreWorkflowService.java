package com.inventorymanagementsystem;

import com.inventorymanagementsystem.config.Database;
import com.inventorymanagementsystem.entity.StoreOrder;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;

public class StoreWorkflowService {
    private final Supplier<Connection> connectionProvider;

    public StoreWorkflowService() {
        this(() -> Database.getInstance().connectDB());
    }

    StoreWorkflowService(Supplier<Connection> connectionProvider) {
        this.connectionProvider = connectionProvider;
    }

    public void addStock(String itemNumber, String itemName, String category,
                         BigDecimal price, int quantity) throws SQLException {
        String normalizedNumber = requireText(itemNumber, "Kode barang wajib diisi.");
        requirePositiveQuantity(quantity);

        try (Connection connection = openConnection()) {
            connection.setAutoCommit(false);
            try {
                Integer productId = findProductId(connection, normalizedNumber);
                if (productId == null) {
                    String normalizedName = requireText(itemName, "Nama barang wajib diisi untuk barang baru.");
                    String normalizedCategory = requireText(category, "Kategori wajib diisi untuk barang baru.");
                    if (price == null || price.signum() <= 0) {
                        throw new IllegalArgumentException("Harga jual barang baru harus lebih dari nol.");
                    }

                    String insertProduct = "INSERT INTO products(item_number,item_name,item_group,quantity,price) VALUES(?,?,?,?,?)";
                    try (PreparedStatement statement = connection.prepareStatement(insertProduct, Statement.RETURN_GENERATED_KEYS)) {
                        statement.setString(1, normalizedNumber);
                        statement.setString(2, normalizedName);
                        statement.setString(3, normalizedCategory);
                        statement.setInt(4, quantity);
                        statement.setBigDecimal(5, price);
                        statement.executeUpdate();
                        try (ResultSet keys = statement.getGeneratedKeys()) {
                            if (!keys.next()) {
                                throw new SQLException("ID barang baru tidak diperoleh.");
                            }
                            productId = keys.getInt(1);
                        }
                    }
                    insertStockMovement(connection, productId, "IN", quantity, "RESTOCK", null,
                            "Stok awal barang baru");
                } else {
                    try (PreparedStatement statement = connection.prepareStatement(
                            "UPDATE products SET quantity=quantity+? WHERE id=?")) {
                        statement.setInt(1, quantity);
                        statement.setInt(2, productId);
                        if (statement.executeUpdate() != 1) {
                            throw new SQLException("Stok barang tidak berhasil diperbarui.");
                        }
                    }
                    insertStockMovement(connection, productId, "IN", quantity, "RESTOCK", null,
                            "Penambahan stok");
                }
                connection.commit();
            } catch (SQLException | RuntimeException exception) {
                rollback(connection, exception);
                throw exception;
            }
        }
    }

    public String createOrder(Map<String, Integer> requestedItems, String customerPhone) throws SQLException {
        if (requestedItems == null || requestedItems.isEmpty()) {
            throw new IllegalArgumentException("Pesanan harus memiliki sedikitnya satu barang.");
        }

        Map<String, Integer> items = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> entry : requestedItems.entrySet()) {
            String itemNumber = requireText(entry.getKey(), "Kode barang wajib diisi.");
            if (entry.getValue() == null) {
                throw new IllegalArgumentException("Jumlah barang wajib diisi.");
            }
            requirePositiveQuantity(entry.getValue());
            items.merge(itemNumber, entry.getValue(), Math::addExact);
        }

        try (Connection connection = openConnection()) {
            connection.setAutoCommit(false);
            try {
                Integer customerId = findCustomerId(connection, customerPhone);
                BigDecimal total = BigDecimal.ZERO;
                List<OrderLine> lines = new ArrayList<>();
                for (Map.Entry<String, Integer> item : items.entrySet()) {
                    try (PreparedStatement statement = connection.prepareStatement(
                            "SELECT id,quantity,price FROM products WHERE item_number=? FOR UPDATE")) {
                        statement.setString(1, item.getKey());
                        try (ResultSet result = statement.executeQuery()) {
                            if (!result.next()) {
                                throw new IllegalArgumentException("Barang " + item.getKey() + " tidak ditemukan.");
                            }
                            int available = result.getInt("quantity");
                            if (available < item.getValue()) {
                                throw new IllegalStateException("Stok " + item.getKey() + " tersisa " + available + ".");
                            }
                            BigDecimal unitPrice = result.getBigDecimal("price");
                            BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(item.getValue()));
                            total = total.add(lineTotal);
                            lines.add(new OrderLine(result.getInt("id"), item.getKey(), item.getValue(),
                                    unitPrice, lineTotal));
                        }
                    }
                }

                String orderNumber = "ORD-" + UUID.randomUUID().toString().toUpperCase();
                int orderId;
                String insertOrder = "INSERT INTO store_orders(order_number,cust_id,status,total_amount) VALUES(?,?,'PENDING',?)";
                try (PreparedStatement statement = connection.prepareStatement(insertOrder, Statement.RETURN_GENERATED_KEYS)) {
                    statement.setString(1, orderNumber);
                    if (customerId == null) {
                        statement.setNull(2, java.sql.Types.INTEGER);
                    } else {
                        statement.setInt(2, customerId);
                    }
                    statement.setBigDecimal(3, total);
                    statement.executeUpdate();
                    try (ResultSet keys = statement.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("ID pesanan baru tidak diperoleh.");
                        }
                        orderId = keys.getInt(1);
                    }
                }

                String insertLine = "INSERT INTO store_order_items(order_id,product_id,item_number,quantity,unit_price,total_amount) VALUES(?,?,?,?,?,?)";
                try (PreparedStatement statement = connection.prepareStatement(insertLine)) {
                    for (OrderLine line : lines) {
                        statement.setInt(1, orderId);
                        statement.setInt(2, line.productId);
                        statement.setString(3, line.itemNumber);
                        statement.setInt(4, line.quantity);
                        statement.setBigDecimal(5, line.unitPrice);
                        statement.setBigDecimal(6, line.total);
                        statement.addBatch();
                    }
                    statement.executeBatch();
                }
                connection.commit();
                return orderNumber;
            } catch (SQLException | RuntimeException exception) {
                rollback(connection, exception);
                throw exception;
            }
        }
    }

    public void cancelOrder(int orderId) throws SQLException {
        try (Connection connection = openConnection()) {
            connection.setAutoCommit(false);
            try {
                String status = lockOrderStatus(connection, orderId);
                if (!"PENDING".equals(status)) {
                    throw new IllegalStateException("Hanya pesanan yang menunggu pembayaran yang dapat dibatalkan.");
                }
                try (PreparedStatement statement = connection.prepareStatement(
                        "UPDATE store_orders SET status='CANCELLED' WHERE id=? AND status='PENDING'")) {
                    statement.setInt(1, orderId);
                    if (statement.executeUpdate() != 1) {
                        throw new IllegalStateException("Status pesanan berubah. Muat ulang daftar pesanan.");
                    }
                }
                connection.commit();
            } catch (SQLException | RuntimeException exception) {
                rollback(connection, exception);
                throw exception;
            }
        }
    }

    public void confirmPayment(int orderId) throws SQLException {
        try (Connection connection = openConnection()) {
            connection.setAutoCommit(false);
            try {
                String orderNumber;
                Integer customerId;
                try (PreparedStatement statement = connection.prepareStatement(
                        "SELECT order_number,cust_id,status FROM store_orders WHERE id=? FOR UPDATE")) {
                    statement.setInt(1, orderId);
                    try (ResultSet result = statement.executeQuery()) {
                        if (!result.next()) {
                            throw new IllegalArgumentException("Pesanan tidak ditemukan.");
                        }
                        if (!"PENDING".equals(result.getString("status"))) {
                            throw new IllegalStateException("Pesanan ini sudah dibayar atau dibatalkan.");
                        }
                        orderNumber = result.getString("order_number");
                        int id = result.getInt("cust_id");
                        customerId = result.wasNull() ? null : id;
                    }
                }

                List<OrderLine> lines = getOrderLines(connection, orderId);
                if (lines.isEmpty()) {
                    throw new IllegalStateException("Pesanan tidak memiliki barang.");
                }

                for (OrderLine line : lines) {
                    int available;
                    try (PreparedStatement statement = connection.prepareStatement(
                            "SELECT quantity FROM products WHERE id=? FOR UPDATE")) {
                        statement.setInt(1, line.productId);
                        try (ResultSet result = statement.executeQuery()) {
                            if (!result.next()) {
                                throw new IllegalStateException("Barang " + line.itemNumber + " tidak ditemukan lagi.");
                            }
                            available = result.getInt("quantity");
                        }
                    }
                    if (available < line.quantity) {
                        throw new IllegalStateException("Stok " + line.itemNumber + " tersisa " + available + ".");
                    }
                }

                try (PreparedStatement updateStock = connection.prepareStatement(
                        "UPDATE products SET quantity=quantity-? WHERE id=? AND quantity>=?");
                     PreparedStatement insertSale = connection.prepareStatement(
                             "INSERT INTO sales(inv_num,cust_id,price,quantity,total_amount,date,item_number) VALUES(?,?,?,?,?,?,?)")) {
                    for (OrderLine line : lines) {
                        updateStock.setInt(1, line.quantity);
                        updateStock.setInt(2, line.productId);
                        updateStock.setInt(3, line.quantity);
                        if (updateStock.executeUpdate() != 1) {
                            throw new IllegalStateException("Stok " + line.itemNumber + " berubah. Pesanan belum dibayar.");
                        }

                        insertStockMovement(connection, line.productId, "OUT", line.quantity, "ORDER", orderId,
                                "Pembayaran " + orderNumber);
                        insertSale.setString(1, orderNumber);
                        if (customerId == null) {
                            insertSale.setNull(2, java.sql.Types.INTEGER);
                        } else {
                            insertSale.setInt(2, customerId);
                        }
                        insertSale.setBigDecimal(3, line.unitPrice);
                        insertSale.setInt(4, line.quantity);
                        insertSale.setBigDecimal(5, line.total);
                        insertSale.setString(6, LocalDate.now().toString());
                        insertSale.setString(7, line.itemNumber);
                        insertSale.addBatch();
                    }
                    insertSale.executeBatch();
                }

                try (PreparedStatement statement = connection.prepareStatement(
                        "UPDATE store_orders SET status='PAID',paid_at=CURRENT_TIMESTAMP WHERE id=? AND status='PENDING'")) {
                    statement.setInt(1, orderId);
                    if (statement.executeUpdate() != 1) {
                        throw new IllegalStateException("Pesanan sudah diproses oleh pengguna lain.");
                    }
                }
                connection.commit();
            } catch (SQLException | RuntimeException exception) {
                rollback(connection, exception);
                throw exception;
            }
        }
    }

    public List<StoreOrder> listOrders() throws SQLException {
        List<StoreOrder> orders = new ArrayList<>();
        String sql = "SELECT o.id,o.order_number,COALESCE(c.Name,'Pelanggan umum') AS customer_name," +
                "DATE_FORMAT(o.created_at,'%Y-%m-%d %H:%i') AS created_at,o.total_amount,o.status " +
                "FROM store_orders o LEFT JOIN customers c ON c.id=o.cust_id ORDER BY o.id DESC";
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                orders.add(new StoreOrder(result.getInt("id"), result.getString("order_number"),
                        result.getString("customer_name"), result.getString("created_at"),
                        result.getBigDecimal("total_amount"), result.getString("status")));
            }
        }
        return orders;
    }

    public MonthlySummary getMonthlySummary(int year, int month) throws SQLException {
        if (month < 1 || month > 12) {
            throw new IllegalArgumentException("Bulan harus berada antara 1 dan 12.");
        }
        String sql = "SELECT COALESCE(SUM(total_amount),0) AS revenue,COUNT(DISTINCT inv_num) AS transactions " +
                "FROM sales WHERE YEAR(STR_TO_DATE(date,'%Y-%m-%d'))=? AND MONTH(STR_TO_DATE(date,'%Y-%m-%d'))=?";
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, year);
            statement.setInt(2, month);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    throw new SQLException("Ringkasan pendapatan tidak dapat dihitung.");
                }
                return new MonthlySummary(result.getBigDecimal("revenue"), result.getInt("transactions"));
            }
        }
    }

    private Connection openConnection() throws SQLException {
        Connection connection = connectionProvider.get();
        if (connection == null) {
            throw new SQLException("Koneksi database tidak tersedia.");
        }
        return connection;
    }

    private static Integer findProductId(Connection connection, String itemNumber) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT id FROM products WHERE item_number=? FOR UPDATE")) {
            statement.setString(1, itemNumber);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getInt("id") : null;
            }
        }
    }

    private static Integer findCustomerId(Connection connection, String customerPhone) throws SQLException {
        if (customerPhone == null || customerPhone.trim().isEmpty()) {
            return null;
        }
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT id FROM customers WHERE PhoneNumber=?")) {
            statement.setString(1, customerPhone.trim());
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    throw new IllegalArgumentException("Nomor telepon pelanggan tidak terdaftar.");
                }
                return result.getInt("id");
            }
        }
    }

    private static String lockOrderStatus(Connection connection, int orderId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT status FROM store_orders WHERE id=? FOR UPDATE")) {
            statement.setInt(1, orderId);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    throw new IllegalArgumentException("Pesanan tidak ditemukan.");
                }
                return result.getString("status");
            }
        }
    }

    private static List<OrderLine> getOrderLines(Connection connection, int orderId) throws SQLException {
        List<OrderLine> lines = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT product_id,item_number,quantity,unit_price,total_amount FROM store_order_items WHERE order_id=? ORDER BY product_id FOR UPDATE")) {
            statement.setInt(1, orderId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    lines.add(new OrderLine(result.getInt("product_id"), result.getString("item_number"),
                            result.getInt("quantity"), result.getBigDecimal("unit_price"),
                            result.getBigDecimal("total_amount")));
                }
            }
        }
        return lines;
    }

    private static void insertStockMovement(Connection connection, int productId, String movementType,
                                            int quantity, String referenceType, Integer referenceId,
                                            String note) throws SQLException {
        String sql = "INSERT INTO stock_movements(product_id,movement_type,quantity,reference_type,reference_id,note) VALUES(?,?,?,?,?,?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, productId);
            statement.setString(2, movementType);
            statement.setInt(3, quantity);
            statement.setString(4, referenceType);
            if (referenceId == null) {
                statement.setNull(5, java.sql.Types.INTEGER);
            } else {
                statement.setInt(5, referenceId);
            }
            statement.setString(6, note);
            statement.executeUpdate();
        }
    }

    private static String requireText(String value, String message) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(message);
        }
        return value.trim();
    }

    private static void requirePositiveQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Jumlah harus lebih besar dari nol.");
        }
    }

    private static void rollback(Connection connection, Exception original) {
        try {
            connection.rollback();
        } catch (SQLException rollbackError) {
            original.addSuppressed(rollbackError);
        }
    }

    private static final class OrderLine {
        private final int productId;
        private final String itemNumber;
        private final int quantity;
        private final BigDecimal unitPrice;
        private final BigDecimal total;

        private OrderLine(int productId, String itemNumber, int quantity, BigDecimal unitPrice, BigDecimal total) {
            this.productId = productId;
            this.itemNumber = itemNumber;
            this.quantity = quantity;
            this.unitPrice = unitPrice;
            this.total = total;
        }
    }

    public static final class MonthlySummary {
        private final BigDecimal revenue;
        private final int transactionCount;

        public MonthlySummary(BigDecimal revenue, int transactionCount) {
            this.revenue = revenue;
            this.transactionCount = transactionCount;
        }

        public BigDecimal getRevenue() {
            return revenue;
        }

        public int getTransactionCount() {
            return transactionCount;
        }
    }
}

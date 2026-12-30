package com.inventorymanagementsystem.entity;

import java.math.BigDecimal;

public class StoreOrder {
    private final int id;
    private final String orderNumber;
    private final String customerName;
    private final String createdAt;
    private final BigDecimal totalAmount;
    private final String status;

    public StoreOrder(int id, String orderNumber, String customerName, String createdAt,
                      BigDecimal totalAmount, String status) {
        this.id = id;
        this.orderNumber = orderNumber;
        this.customerName = customerName;
        this.createdAt = createdAt;
        this.totalAmount = totalAmount;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public String getStatus() {
        switch (status) {
            case "PENDING":
                return "Menunggu Pembayaran";
            case "PAID":
                return "Lunas";
            case "CANCELLED":
                return "Dibatalkan";
            default:
                return status;
        }
    }

    public String getStatusCode() {
        return status;
    }
}

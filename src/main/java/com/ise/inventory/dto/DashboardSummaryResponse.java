package com.ise.inventory.dto;

import java.math.BigDecimal;

public class DashboardSummaryResponse {

    private long totalProducts;
    private long totalSuppliers;
    private long lowStockProducts;
    private long pendingPurchaseOrders;
    private long placedCustomerOrders;
    private BigDecimal totalPurchaseValue;
    private BigDecimal totalSalesValue;

    public long getTotalProducts() {
        return totalProducts;
    }

    public void setTotalProducts(long totalProducts) {
        this.totalProducts = totalProducts;
    }

    public long getTotalSuppliers() {
        return totalSuppliers;
    }

    public void setTotalSuppliers(long totalSuppliers) {
        this.totalSuppliers = totalSuppliers;
    }

    public long getLowStockProducts() {
        return lowStockProducts;
    }

    public void setLowStockProducts(long lowStockProducts) {
        this.lowStockProducts = lowStockProducts;
    }

    public long getPendingPurchaseOrders() {
        return pendingPurchaseOrders;
    }

    public void setPendingPurchaseOrders(long pendingPurchaseOrders) {
        this.pendingPurchaseOrders = pendingPurchaseOrders;
    }

    public long getPlacedCustomerOrders() {
        return placedCustomerOrders;
    }

    public void setPlacedCustomerOrders(long placedCustomerOrders) {
        this.placedCustomerOrders = placedCustomerOrders;
    }

    public BigDecimal getTotalPurchaseValue() {
        return totalPurchaseValue;
    }

    public void setTotalPurchaseValue(BigDecimal totalPurchaseValue) {
        this.totalPurchaseValue = totalPurchaseValue;
    }

    public BigDecimal getTotalSalesValue() {
        return totalSalesValue;
    }

    public void setTotalSalesValue(BigDecimal totalSalesValue) {
        this.totalSalesValue = totalSalesValue;
    }
}

package com.ise.inventory.service;

import com.ise.inventory.dto.DashboardSummaryResponse;
import com.ise.inventory.entity.CustomerOrderStatus;
import com.ise.inventory.entity.Product;
import com.ise.inventory.entity.PurchaseOrderStatus;
import com.ise.inventory.repository.CustomerOrderRepository;
import com.ise.inventory.repository.ProductRepository;
import com.ise.inventory.repository.PurchaseOrderRepository;
import com.ise.inventory.repository.SupplierRepository;
import java.math.BigDecimal;
import org.springframework.stereotype.Service;

@Service
public class ReportService {

    private final ProductRepository productRepository;
    private final SupplierRepository supplierRepository;
    private final PurchaseOrderRepository purchaseOrderRepository;
    private final CustomerOrderRepository customerOrderRepository;

    public ReportService(
            ProductRepository productRepository,
            SupplierRepository supplierRepository,
            PurchaseOrderRepository purchaseOrderRepository,
            CustomerOrderRepository customerOrderRepository
    ) {
        this.productRepository = productRepository;
        this.supplierRepository = supplierRepository;
        this.purchaseOrderRepository = purchaseOrderRepository;
        this.customerOrderRepository = customerOrderRepository;
    }

    public DashboardSummaryResponse getDashboardSummary() {
        DashboardSummaryResponse response = new DashboardSummaryResponse();
        response.setTotalProducts(productRepository.count());
        response.setTotalSuppliers(supplierRepository.count());
        response.setLowStockProducts(countLowStockProducts());
        response.setPendingPurchaseOrders(purchaseOrderRepository.findByStatus(PurchaseOrderStatus.PENDING).size());
        response.setPlacedCustomerOrders(customerOrderRepository.findByStatus(CustomerOrderStatus.PLACED).size());
        response.setTotalPurchaseValue(calculateTotalPurchaseValue());
        response.setTotalSalesValue(calculateTotalSalesValue());
        return response;
    }

    private long countLowStockProducts() {
        return productRepository.findAll()
                .stream()
                .filter(product -> product.getQuantity() <= product.getReorderLevel())
                .count();
    }

    private BigDecimal calculateTotalPurchaseValue() {
        return purchaseOrderRepository.findAll()
                .stream()
                .filter(order -> order.getStatus() == PurchaseOrderStatus.RECEIVED)
                .map(order -> order.getUnitCost().multiply(BigDecimal.valueOf(order.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal calculateTotalSalesValue() {
        return customerOrderRepository.findByStatus(CustomerOrderStatus.PLACED)
                .stream()
                .map(order -> order.getUnitPrice().multiply(BigDecimal.valueOf(order.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}

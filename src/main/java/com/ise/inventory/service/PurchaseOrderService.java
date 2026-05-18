package com.ise.inventory.service;

import com.ise.inventory.dto.PurchaseOrderRequest;
import com.ise.inventory.dto.PurchaseOrderResponse;
import com.ise.inventory.entity.Product;
import com.ise.inventory.entity.PurchaseOrder;
import com.ise.inventory.entity.PurchaseOrderStatus;
import com.ise.inventory.entity.StockMovement;
import com.ise.inventory.entity.StockMovementType;
import com.ise.inventory.entity.Supplier;
import com.ise.inventory.exception.ResourceNotFoundException;
import com.ise.inventory.repository.ProductRepository;
import com.ise.inventory.repository.PurchaseOrderRepository;
import com.ise.inventory.repository.StockMovementRepository;
import com.ise.inventory.repository.SupplierRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PurchaseOrderService {

    private final PurchaseOrderRepository purchaseOrderRepository;
    private final SupplierRepository supplierRepository;
    private final ProductRepository productRepository;
    private final StockMovementRepository stockMovementRepository;

    public PurchaseOrderService(
            PurchaseOrderRepository purchaseOrderRepository,
            SupplierRepository supplierRepository,
            ProductRepository productRepository,
            StockMovementRepository stockMovementRepository
    ) {
        this.purchaseOrderRepository = purchaseOrderRepository;
        this.supplierRepository = supplierRepository;
        this.productRepository = productRepository;
        this.stockMovementRepository = stockMovementRepository;
    }

    public PurchaseOrderResponse createPurchaseOrder(PurchaseOrderRequest request) {
        Supplier supplier = supplierRepository.findById(request.getSupplierId())
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found with id: " + request.getSupplierId()));
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + request.getProductId()));

        PurchaseOrder purchaseOrder = new PurchaseOrder();
        purchaseOrder.setSupplier(supplier);
        purchaseOrder.setProduct(product);
        purchaseOrder.setQuantity(request.getQuantity());
        purchaseOrder.setUnitCost(request.getUnitCost());

        return mapToResponse(purchaseOrderRepository.save(purchaseOrder));
    }

    public List<PurchaseOrderResponse> getAllPurchaseOrders() {
        return purchaseOrderRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public List<PurchaseOrderResponse> getPendingPurchaseOrders() {
        return purchaseOrderRepository.findByStatus(PurchaseOrderStatus.PENDING)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public PurchaseOrderResponse getPurchaseOrderById(Long id) {
        return mapToResponse(findPurchaseOrder(id));
    }

    @Transactional
    public PurchaseOrderResponse receivePurchaseOrder(Long id) {
        PurchaseOrder purchaseOrder = findPurchaseOrder(id);
        if (purchaseOrder.getStatus() != PurchaseOrderStatus.PENDING) {
            throw new IllegalArgumentException("Only pending purchase orders can be received");
        }

        Product product = purchaseOrder.getProduct();
        int previousQuantity = product.getQuantity();
        int newQuantity = previousQuantity + purchaseOrder.getQuantity();

        product.setQuantity(newQuantity);
        productRepository.save(product);

        purchaseOrder.setStatus(PurchaseOrderStatus.RECEIVED);
        purchaseOrder.setReceivedAt(LocalDateTime.now());

        StockMovement movement = new StockMovement();
        movement.setProduct(product);
        movement.setType(StockMovementType.STOCK_IN);
        movement.setQuantity(purchaseOrder.getQuantity());
        movement.setPreviousQuantity(previousQuantity);
        movement.setNewQuantity(newQuantity);
        movement.setReason("Purchase order received: PO-" + purchaseOrder.getId());
        stockMovementRepository.save(movement);

        return mapToResponse(purchaseOrderRepository.save(purchaseOrder));
    }

    public void cancelPurchaseOrder(Long id) {
        PurchaseOrder purchaseOrder = findPurchaseOrder(id);
        if (purchaseOrder.getStatus() != PurchaseOrderStatus.PENDING) {
            throw new IllegalArgumentException("Only pending purchase orders can be cancelled");
        }

        purchaseOrder.setStatus(PurchaseOrderStatus.CANCELLED);
        purchaseOrderRepository.save(purchaseOrder);
    }

    private PurchaseOrder findPurchaseOrder(Long id) {
        return purchaseOrderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase order not found with id: " + id));
    }

    private PurchaseOrderResponse mapToResponse(PurchaseOrder purchaseOrder) {
        PurchaseOrderResponse response = new PurchaseOrderResponse();
        response.setId(purchaseOrder.getId());
        response.setSupplierId(purchaseOrder.getSupplier().getId());
        response.setSupplierName(purchaseOrder.getSupplier().getName());
        response.setProductId(purchaseOrder.getProduct().getId());
        response.setProductName(purchaseOrder.getProduct().getName());
        response.setQuantity(purchaseOrder.getQuantity());
        response.setUnitCost(purchaseOrder.getUnitCost());
        response.setTotalCost(purchaseOrder.getUnitCost().multiply(java.math.BigDecimal.valueOf(purchaseOrder.getQuantity())));
        response.setStatus(purchaseOrder.getStatus());
        response.setOrderedAt(purchaseOrder.getOrderedAt());
        response.setReceivedAt(purchaseOrder.getReceivedAt());
        return response;
    }
}

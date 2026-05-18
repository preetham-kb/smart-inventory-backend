package com.ise.inventory.service;

import com.ise.inventory.dto.StockMovementRequest;
import com.ise.inventory.dto.StockMovementResponse;
import com.ise.inventory.entity.Product;
import com.ise.inventory.entity.StockMovement;
import com.ise.inventory.entity.StockMovementType;
import com.ise.inventory.exception.ResourceNotFoundException;
import com.ise.inventory.repository.ProductRepository;
import com.ise.inventory.repository.StockMovementRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StockMovementService {

    private final ProductRepository productRepository;
    private final StockMovementRepository stockMovementRepository;

    public StockMovementService(
            ProductRepository productRepository,
            StockMovementRepository stockMovementRepository
    ) {
        this.productRepository = productRepository;
        this.stockMovementRepository = stockMovementRepository;
    }

    @Transactional
    public StockMovementResponse addStock(StockMovementRequest request) {
        return moveStock(request, StockMovementType.STOCK_IN);
    }

    @Transactional
    public StockMovementResponse removeStock(StockMovementRequest request) {
        return moveStock(request, StockMovementType.STOCK_OUT);
    }

    public List<StockMovementResponse> getProductStockHistory(Long productId) {
        if (!productRepository.existsById(productId)) {
            throw new ResourceNotFoundException("Product not found with id: " + productId);
        }

        return stockMovementRepository.findByProductIdOrderByCreatedAtDesc(productId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private StockMovementResponse moveStock(StockMovementRequest request, StockMovementType type) {
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + request.getProductId()));

        int previousQuantity = product.getQuantity();
        int newQuantity = calculateNewQuantity(previousQuantity, request.getQuantity(), type);

        product.setQuantity(newQuantity);
        productRepository.save(product);

        StockMovement movement = new StockMovement();
        movement.setProduct(product);
        movement.setType(type);
        movement.setQuantity(request.getQuantity());
        movement.setPreviousQuantity(previousQuantity);
        movement.setNewQuantity(newQuantity);
        movement.setReason(request.getReason());

        return mapToResponse(stockMovementRepository.save(movement));
    }

    private int calculateNewQuantity(int previousQuantity, int quantity, StockMovementType type) {
        if (type == StockMovementType.STOCK_IN) {
            return previousQuantity + quantity;
        }

        if (quantity > previousQuantity) {
            throw new IllegalArgumentException("Stock out quantity cannot be greater than available stock");
        }

        return previousQuantity - quantity;
    }

    private StockMovementResponse mapToResponse(StockMovement movement) {
        StockMovementResponse response = new StockMovementResponse();
        response.setId(movement.getId());
        response.setProductId(movement.getProduct().getId());
        response.setProductName(movement.getProduct().getName());
        response.setType(movement.getType());
        response.setQuantity(movement.getQuantity());
        response.setPreviousQuantity(movement.getPreviousQuantity());
        response.setNewQuantity(movement.getNewQuantity());
        response.setReason(movement.getReason());
        response.setCreatedAt(movement.getCreatedAt());
        return response;
    }
}

package com.ise.inventory.service;

import com.ise.inventory.dto.CustomerOrderRequest;
import com.ise.inventory.dto.CustomerOrderResponse;
import com.ise.inventory.entity.CustomerOrder;
import com.ise.inventory.entity.CustomerOrderStatus;
import com.ise.inventory.entity.Product;
import com.ise.inventory.entity.StockMovement;
import com.ise.inventory.entity.StockMovementType;
import com.ise.inventory.exception.ResourceNotFoundException;
import com.ise.inventory.repository.CustomerOrderRepository;
import com.ise.inventory.repository.ProductRepository;
import com.ise.inventory.repository.StockMovementRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerOrderService {

    private final CustomerOrderRepository customerOrderRepository;
    private final ProductRepository productRepository;
    private final StockMovementRepository stockMovementRepository;

    public CustomerOrderService(
            CustomerOrderRepository customerOrderRepository,
            ProductRepository productRepository,
            StockMovementRepository stockMovementRepository
    ) {
        this.customerOrderRepository = customerOrderRepository;
        this.productRepository = productRepository;
        this.stockMovementRepository = stockMovementRepository;
    }

    @Transactional
    public CustomerOrderResponse createCustomerOrder(CustomerOrderRequest request) {
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + request.getProductId()));

        if (request.getQuantity() > product.getQuantity()) {
            throw new IllegalArgumentException("Order quantity cannot be greater than available stock");
        }

        int previousQuantity = product.getQuantity();
        int newQuantity = previousQuantity - request.getQuantity();
        product.setQuantity(newQuantity);
        productRepository.save(product);

        CustomerOrder order = new CustomerOrder();
        order.setCustomerName(request.getCustomerName());
        order.setCustomerEmail(request.getCustomerEmail());
        order.setProduct(product);
        order.setQuantity(request.getQuantity());
        order.setUnitPrice(product.getPrice());

        CustomerOrder savedOrder = customerOrderRepository.save(order);

        StockMovement movement = new StockMovement();
        movement.setProduct(product);
        movement.setType(StockMovementType.STOCK_OUT);
        movement.setQuantity(request.getQuantity());
        movement.setPreviousQuantity(previousQuantity);
        movement.setNewQuantity(newQuantity);
        movement.setReason("Customer order placed: CO-" + savedOrder.getId());
        stockMovementRepository.save(movement);

        return mapToResponse(savedOrder);
    }

    public List<CustomerOrderResponse> getAllCustomerOrders() {
        return customerOrderRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public List<CustomerOrderResponse> getPlacedCustomerOrders() {
        return customerOrderRepository.findByStatus(CustomerOrderStatus.PLACED)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public CustomerOrderResponse getCustomerOrderById(Long id) {
        return mapToResponse(findCustomerOrder(id));
    }

    @Transactional
    public CustomerOrderResponse cancelCustomerOrder(Long id) {
        CustomerOrder order = findCustomerOrder(id);
        if (order.getStatus() != CustomerOrderStatus.PLACED) {
            throw new IllegalArgumentException("Only placed customer orders can be cancelled");
        }

        Product product = order.getProduct();
        int previousQuantity = product.getQuantity();
        int newQuantity = previousQuantity + order.getQuantity();
        product.setQuantity(newQuantity);
        productRepository.save(product);

        order.setStatus(CustomerOrderStatus.CANCELLED);

        StockMovement movement = new StockMovement();
        movement.setProduct(product);
        movement.setType(StockMovementType.STOCK_IN);
        movement.setQuantity(order.getQuantity());
        movement.setPreviousQuantity(previousQuantity);
        movement.setNewQuantity(newQuantity);
        movement.setReason("Customer order cancelled: CO-" + order.getId());
        stockMovementRepository.save(movement);

        return mapToResponse(customerOrderRepository.save(order));
    }

    private CustomerOrder findCustomerOrder(Long id) {
        return customerOrderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer order not found with id: " + id));
    }

    private CustomerOrderResponse mapToResponse(CustomerOrder order) {
        CustomerOrderResponse response = new CustomerOrderResponse();
        response.setId(order.getId());
        response.setCustomerName(order.getCustomerName());
        response.setCustomerEmail(order.getCustomerEmail());
        response.setProductId(order.getProduct().getId());
        response.setProductName(order.getProduct().getName());
        response.setQuantity(order.getQuantity());
        response.setUnitPrice(order.getUnitPrice());
        response.setTotalAmount(order.getUnitPrice().multiply(BigDecimal.valueOf(order.getQuantity())));
        response.setStatus(order.getStatus());
        response.setOrderedAt(order.getOrderedAt());
        return response;
    }
}

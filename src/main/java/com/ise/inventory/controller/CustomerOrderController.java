package com.ise.inventory.controller;

import com.ise.inventory.dto.CustomerOrderRequest;
import com.ise.inventory.dto.CustomerOrderResponse;
import com.ise.inventory.service.CustomerOrderService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customer-orders")
public class CustomerOrderController {

    private final CustomerOrderService customerOrderService;

    public CustomerOrderController(CustomerOrderService customerOrderService) {
        this.customerOrderService = customerOrderService;
    }

    @PostMapping
    public ResponseEntity<CustomerOrderResponse> createCustomerOrder(@Valid @RequestBody CustomerOrderRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(customerOrderService.createCustomerOrder(request));
    }

    @GetMapping
    public ResponseEntity<List<CustomerOrderResponse>> getAllCustomerOrders() {
        return ResponseEntity.ok(customerOrderService.getAllCustomerOrders());
    }

    @GetMapping("/placed")
    public ResponseEntity<List<CustomerOrderResponse>> getPlacedCustomerOrders() {
        return ResponseEntity.ok(customerOrderService.getPlacedCustomerOrders());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerOrderResponse> getCustomerOrderById(@PathVariable Long id) {
        return ResponseEntity.ok(customerOrderService.getCustomerOrderById(id));
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<CustomerOrderResponse> cancelCustomerOrder(@PathVariable Long id) {
        return ResponseEntity.ok(customerOrderService.cancelCustomerOrder(id));
    }
}

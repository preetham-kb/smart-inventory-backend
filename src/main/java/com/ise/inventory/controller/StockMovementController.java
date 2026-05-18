package com.ise.inventory.controller;

import com.ise.inventory.dto.StockMovementRequest;
import com.ise.inventory.dto.StockMovementResponse;
import com.ise.inventory.service.StockMovementService;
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
@RequestMapping("/api/stock-movements")
public class StockMovementController {

    private final StockMovementService stockMovementService;

    public StockMovementController(StockMovementService stockMovementService) {
        this.stockMovementService = stockMovementService;
    }

    @PostMapping("/in")
    public ResponseEntity<StockMovementResponse> addStock(@Valid @RequestBody StockMovementRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(stockMovementService.addStock(request));
    }

    @PostMapping("/out")
    public ResponseEntity<StockMovementResponse> removeStock(@Valid @RequestBody StockMovementRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(stockMovementService.removeStock(request));
    }

    @GetMapping("/products/{productId}")
    public ResponseEntity<List<StockMovementResponse>> getProductStockHistory(@PathVariable Long productId) {
        return ResponseEntity.ok(stockMovementService.getProductStockHistory(productId));
    }
}

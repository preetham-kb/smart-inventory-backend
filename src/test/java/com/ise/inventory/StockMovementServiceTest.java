package com.ise.inventory;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ise.inventory.dto.StockMovementRequest;
import com.ise.inventory.dto.StockMovementResponse;
import com.ise.inventory.entity.Product;
import com.ise.inventory.entity.StockMovement;
import com.ise.inventory.entity.StockMovementType;
import com.ise.inventory.repository.ProductRepository;
import com.ise.inventory.repository.StockMovementRepository;
import com.ise.inventory.service.StockMovementService;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

class StockMovementServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private StockMovementRepository stockMovementRepository;

    private StockMovementService stockMovementService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        stockMovementService = new StockMovementService(productRepository, stockMovementRepository);
    }

    @Test
    void addStockIncreasesProductQuantityAndCreatesMovement() {
        Product product = product();
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(stockMovementRepository.save(any(StockMovement.class))).thenAnswer(invocation -> {
            StockMovement movement = invocation.getArgument(0);
            movement.setId(10L);
            return movement;
        });

        StockMovementRequest request = new StockMovementRequest();
        request.setProductId(1L);
        request.setQuantity(5);
        request.setReason("Purchase");

        StockMovementResponse response = stockMovementService.addStock(request);

        assertThat(product.getQuantity()).isEqualTo(15);
        assertThat(response.getType()).isEqualTo(StockMovementType.STOCK_IN);
        assertThat(response.getPreviousQuantity()).isEqualTo(10);
        assertThat(response.getNewQuantity()).isEqualTo(15);
        verify(productRepository).save(product);
    }

    @Test
    void removeStockFailsWhenQuantityIsGreaterThanAvailableStock() {
        Product product = product();
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        StockMovementRequest request = new StockMovementRequest();
        request.setProductId(1L);
        request.setQuantity(20);

        assertThatThrownBy(() -> stockMovementService.removeStock(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Stock out quantity cannot be greater than available stock");
    }

    @Test
    void removeStockDecreasesProductQuantityAndCreatesMovement() {
        Product product = product();
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(stockMovementRepository.save(any(StockMovement.class))).thenAnswer(invocation -> invocation.getArgument(0));

        StockMovementRequest request = new StockMovementRequest();
        request.setProductId(1L);
        request.setQuantity(3);
        request.setReason("Sale");

        stockMovementService.removeStock(request);

        ArgumentCaptor<StockMovement> movementCaptor = ArgumentCaptor.forClass(StockMovement.class);
        verify(stockMovementRepository).save(movementCaptor.capture());
        StockMovement movement = movementCaptor.getValue();

        assertThat(product.getQuantity()).isEqualTo(7);
        assertThat(movement.getType()).isEqualTo(StockMovementType.STOCK_OUT);
        assertThat(movement.getPreviousQuantity()).isEqualTo(10);
        assertThat(movement.getNewQuantity()).isEqualTo(7);
    }

    private Product product() {
        Product product = new Product();
        product.setId(1L);
        product.setName("Wireless Mouse");
        product.setSku("WM-1001");
        product.setCategory("Electronics");
        product.setPrice(BigDecimal.valueOf(799));
        product.setQuantity(10);
        product.setReorderLevel(5);
        return product;
    }
}

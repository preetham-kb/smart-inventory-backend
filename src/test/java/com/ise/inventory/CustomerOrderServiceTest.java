package com.ise.inventory;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ise.inventory.dto.CustomerOrderRequest;
import com.ise.inventory.dto.CustomerOrderResponse;
import com.ise.inventory.entity.CustomerOrder;
import com.ise.inventory.entity.Product;
import com.ise.inventory.entity.StockMovement;
import com.ise.inventory.entity.StockMovementType;
import com.ise.inventory.repository.CustomerOrderRepository;
import com.ise.inventory.repository.ProductRepository;
import com.ise.inventory.repository.StockMovementRepository;
import com.ise.inventory.service.CustomerOrderService;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

class CustomerOrderServiceTest {

    @Mock
    private CustomerOrderRepository customerOrderRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private StockMovementRepository stockMovementRepository;

    private CustomerOrderService customerOrderService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        customerOrderService = new CustomerOrderService(
                customerOrderRepository,
                productRepository,
                stockMovementRepository
        );
    }

    @Test
    void createCustomerOrderReducesStockAndCreatesStockMovement() {
        Product product = product();
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(customerOrderRepository.save(any(CustomerOrder.class))).thenAnswer(invocation -> {
            CustomerOrder order = invocation.getArgument(0);
            order.setId(11L);
            return order;
        });

        CustomerOrderRequest request = new CustomerOrderRequest();
        request.setCustomerName("Rahul Sharma");
        request.setCustomerEmail("rahul@example.com");
        request.setProductId(1L);
        request.setQuantity(2);

        CustomerOrderResponse response = customerOrderService.createCustomerOrder(request);

        assertThat(product.getQuantity()).isEqualTo(8);
        assertThat(response.getTotalAmount()).isEqualByComparingTo("1598");
        verify(productRepository).save(product);

        ArgumentCaptor<StockMovement> movementCaptor = ArgumentCaptor.forClass(StockMovement.class);
        verify(stockMovementRepository).save(movementCaptor.capture());
        StockMovement movement = movementCaptor.getValue();

        assertThat(movement.getType()).isEqualTo(StockMovementType.STOCK_OUT);
        assertThat(movement.getPreviousQuantity()).isEqualTo(10);
        assertThat(movement.getNewQuantity()).isEqualTo(8);
    }

    @Test
    void createCustomerOrderFailsWhenStockIsInsufficient() {
        Product product = product();
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        CustomerOrderRequest request = new CustomerOrderRequest();
        request.setCustomerName("Rahul Sharma");
        request.setCustomerEmail("rahul@example.com");
        request.setProductId(1L);
        request.setQuantity(20);

        assertThatThrownBy(() -> customerOrderService.createCustomerOrder(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Order quantity cannot be greater than available stock");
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

package com.ise.inventory.repository;

import com.ise.inventory.entity.CustomerOrder;
import com.ise.inventory.entity.CustomerOrderStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerOrderRepository extends JpaRepository<CustomerOrder, Long> {

    List<CustomerOrder> findByStatus(CustomerOrderStatus status);
}

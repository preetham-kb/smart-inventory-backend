package com.ise.inventory.repository;

import com.ise.inventory.entity.PurchaseOrder;
import com.ise.inventory.entity.PurchaseOrderStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, Long> {

    List<PurchaseOrder> findByStatus(PurchaseOrderStatus status);
}

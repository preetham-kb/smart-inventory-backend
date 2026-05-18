package com.ise.inventory.repository;

import com.ise.inventory.entity.Supplier;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SupplierRepository extends JpaRepository<Supplier, Long> {

    boolean existsByEmail(String email);

    Optional<Supplier> findByEmail(String email);
}

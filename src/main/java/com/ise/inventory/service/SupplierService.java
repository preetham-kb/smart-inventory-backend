package com.ise.inventory.service;

import com.ise.inventory.dto.SupplierRequest;
import com.ise.inventory.dto.SupplierResponse;
import com.ise.inventory.entity.Supplier;
import com.ise.inventory.exception.DuplicateResourceException;
import com.ise.inventory.exception.ResourceNotFoundException;
import com.ise.inventory.repository.SupplierRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class SupplierService {

    private final SupplierRepository supplierRepository;

    public SupplierService(SupplierRepository supplierRepository) {
        this.supplierRepository = supplierRepository;
    }

    public SupplierResponse createSupplier(SupplierRequest request) {
        if (supplierRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Supplier email already exists: " + request.getEmail());
        }

        Supplier supplier = new Supplier();
        copyRequestToSupplier(request, supplier);
        return mapToResponse(supplierRepository.save(supplier));
    }

    public List<SupplierResponse> getAllSuppliers() {
        return supplierRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public SupplierResponse getSupplierById(Long id) {
        return mapToResponse(findSupplier(id));
    }

    public SupplierResponse updateSupplier(Long id, SupplierRequest request) {
        Supplier supplier = findSupplier(id);

        supplierRepository.findByEmail(request.getEmail())
                .filter(existingSupplier -> !existingSupplier.getId().equals(id))
                .ifPresent(existingSupplier -> {
                    throw new DuplicateResourceException("Supplier email already exists: " + request.getEmail());
                });

        copyRequestToSupplier(request, supplier);
        return mapToResponse(supplierRepository.save(supplier));
    }

    public void deleteSupplier(Long id) {
        Supplier supplier = findSupplier(id);
        supplierRepository.delete(supplier);
    }

    private Supplier findSupplier(Long id) {
        return supplierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found with id: " + id));
    }

    private void copyRequestToSupplier(SupplierRequest request, Supplier supplier) {
        supplier.setName(request.getName());
        supplier.setEmail(request.getEmail());
        supplier.setPhone(request.getPhone());
        supplier.setAddress(request.getAddress());
    }

    private SupplierResponse mapToResponse(Supplier supplier) {
        SupplierResponse response = new SupplierResponse();
        response.setId(supplier.getId());
        response.setName(supplier.getName());
        response.setEmail(supplier.getEmail());
        response.setPhone(supplier.getPhone());
        response.setAddress(supplier.getAddress());
        response.setCreatedAt(supplier.getCreatedAt());
        return response;
    }
}

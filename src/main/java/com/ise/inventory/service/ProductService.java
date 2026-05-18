package com.ise.inventory.service;

import com.ise.inventory.dto.ProductRequest;
import com.ise.inventory.dto.ProductResponse;
import com.ise.inventory.entity.Product;
import com.ise.inventory.entity.Supplier;
import com.ise.inventory.exception.DuplicateResourceException;
import com.ise.inventory.exception.ResourceNotFoundException;
import com.ise.inventory.repository.ProductRepository;
import com.ise.inventory.repository.SupplierRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final SupplierRepository supplierRepository;

    public ProductService(ProductRepository productRepository, SupplierRepository supplierRepository) {
        this.productRepository = productRepository;
        this.supplierRepository = supplierRepository;
    }

    public ProductResponse createProduct(ProductRequest request) {
        if (productRepository.existsBySku(request.getSku())) {
            throw new DuplicateResourceException("Product SKU already exists: " + request.getSku());
        }

        Product product = new Product();
        copyRequestToProduct(request, product);
        return mapToResponse(productRepository.save(product));
    }

    public List<ProductResponse> getAllProducts() {
        return productRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public ProductResponse getProductById(Long id) {
        return mapToResponse(findProduct(id));
    }

    public ProductResponse updateProduct(Long id, ProductRequest request) {
        Product product = findProduct(id);

        productRepository.findBySku(request.getSku())
                .filter(existingProduct -> !existingProduct.getId().equals(id))
                .ifPresent(existingProduct -> {
                    throw new DuplicateResourceException("Product SKU already exists: " + request.getSku());
                });

        copyRequestToProduct(request, product);
        return mapToResponse(productRepository.save(product));
    }

    public void deleteProduct(Long id) {
        Product product = findProduct(id);
        productRepository.delete(product);
    }

    public List<ProductResponse> getLowStockProducts() {
        return productRepository.findAll()
                .stream()
                .filter(product -> product.getQuantity() <= product.getReorderLevel())
                .map(this::mapToResponse)
                .toList();
    }

    private Product findProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
    }

    private void copyRequestToProduct(ProductRequest request, Product product) {
        product.setName(request.getName());
        product.setSku(request.getSku());
        product.setCategory(request.getCategory());
        product.setPrice(request.getPrice());
        product.setQuantity(request.getQuantity());
        product.setReorderLevel(request.getReorderLevel());
        product.setSupplier(findSupplierIfPresent(request.getSupplierId()));
    }

    private ProductResponse mapToResponse(Product product) {
        ProductResponse response = new ProductResponse();
        response.setId(product.getId());
        response.setName(product.getName());
        response.setSku(product.getSku());
        response.setCategory(product.getCategory());
        response.setPrice(product.getPrice());
        response.setQuantity(product.getQuantity());
        response.setReorderLevel(product.getReorderLevel());
        response.setLowStock(product.getQuantity() <= product.getReorderLevel());
        if (product.getSupplier() != null) {
            response.setSupplierId(product.getSupplier().getId());
            response.setSupplierName(product.getSupplier().getName());
        }
        response.setCreatedAt(product.getCreatedAt());
        return response;
    }

    private Supplier findSupplierIfPresent(Long supplierId) {
        if (supplierId == null) {
            return null;
        }
        return supplierRepository.findById(supplierId)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found with id: " + supplierId));
    }
}

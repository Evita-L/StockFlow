package com.stockflow.Mystockflow.service;

import com.stockflow.Mystockflow.dto.ProductPageResponseDto;
import com.stockflow.Mystockflow.dto.ProductResponseDto;
import com.stockflow.Mystockflow.entity.ProductEntity;
import com.stockflow.Mystockflow.exception.ProductNotFoundException;
import com.stockflow.Mystockflow.repository.ProductRepository;
import com.stockflow.Mystockflow.specification.ProductSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Service
public class ProductService {

    private static final int MAX_PAGE_SIZE = 100;
    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "id", "name", "description", "price", "stockQuantity", "createdAt"
    );

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public ProductEntity createProduct(ProductEntity product) {
        validateProduct(product);
        product.setId(null);
        product.setCreatedAt(LocalDateTime.now());
        return productRepository.save(product);
    }

    public List<ProductEntity> getAllProducts() {
        return productRepository.findAll();
    }

    public ProductEntity getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    public ProductEntity updateProduct(Long id, ProductEntity product) {
        validateProduct(product);

        ProductEntity existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));

        existingProduct.setName(product.getName().trim());
        existingProduct.setDescription(product.getDescription());
        existingProduct.setPrice(product.getPrice());
        existingProduct.setStockQuantity(product.getStockQuantity());

        return productRepository.save(existingProduct);
    }

    public void deleteProduct(Long id) {
        ProductEntity existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
        productRepository.delete(existingProduct);
    }

    public ProductPageResponseDto searchProducts(String name, BigDecimal minPrice,
                                                  BigDecimal maxPrice, Boolean inStock,
                                                  int page, int size, String sortBy,
                                                  String direction) {
        validateSearchParameters(minPrice, maxPrice, page, size, sortBy, direction);

        Specification<ProductEntity> specification = Specification.unrestricted();
        if (name != null && !name.trim().isEmpty()) {
            specification = specification.and(ProductSpecification.withName(name));
        }
        if (minPrice != null) {
            specification = specification.and(ProductSpecification.withMinPrice(minPrice));
        }
        if (maxPrice != null) {
            specification = specification.and(ProductSpecification.withMaxPrice(maxPrice));
        }
        if (inStock != null) {
            specification = specification.and(ProductSpecification.withInStock(inStock));
        }

        Sort sort = Sort.by("desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC,
                sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<ProductEntity> productPage = productRepository.findAll(specification, pageable);

        List<ProductResponseDto> content = productPage.getContent().stream()
                .map(ProductResponseDto::fromEntity)
                .toList();

        return new ProductPageResponseDto(content, productPage.getNumber(), productPage.getSize(),
                productPage.getTotalElements(), productPage.getTotalPages(), productPage.isLast());
    }

    private void validateSearchParameters(BigDecimal minPrice, BigDecimal maxPrice,
                                          int page, int size, String sortBy, String direction) {
        if (page < 0) {
            throw new IllegalArgumentException("Page number must not be negative");
        }
        if (size <= 0) {
            throw new IllegalArgumentException("Page size must be greater than zero");
        }
        if (size > MAX_PAGE_SIZE) {
            throw new IllegalArgumentException("Page size must not exceed " + MAX_PAGE_SIZE);
        }
        if (sortBy == null || !ALLOWED_SORT_FIELDS.contains(sortBy)) {
            throw new IllegalArgumentException("Invalid sort field: " + sortBy);
        }
        if (direction == null || (!direction.equalsIgnoreCase("asc")
                && !direction.equalsIgnoreCase("desc"))) {
            throw new IllegalArgumentException("Sort direction must be asc or desc");
        }
        if (minPrice != null && minPrice.signum() < 0) {
            throw new IllegalArgumentException("Minimum price must not be negative");
        }
        if (maxPrice != null && maxPrice.signum() < 0) {
            throw new IllegalArgumentException("Maximum price must not be negative");
        }
        if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
            throw new IllegalArgumentException("Minimum price must not exceed maximum price");
        }
    }

    private void validateProduct(ProductEntity product) {
        if (product == null) {
            throw new IllegalArgumentException("Product data is required");
        }
        if (product.getName() == null || product.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Product name must not be null or blank");
        }
        if (product.getPrice() == null || product.getPrice().signum() < 0) {
            throw new IllegalArgumentException("Product price must not be null or negative");
        }
        if (product.getStockQuantity() == null || product.getStockQuantity() < 0) {
            throw new IllegalArgumentException("Stock quantity must not be null or negative");
        }

        product.setName(product.getName().trim());
    }
}

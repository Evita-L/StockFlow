package com.stockflow.Mystockflow.repository;

import com.stockflow.Mystockflow.entity.ProductEntity;
import com.stockflow.Mystockflow.specification.ProductSpecification;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop")
class ProductSpecificationIntegrationTest {

    @Autowired
    private ProductRepository productRepository;

    @BeforeEach
    void setUp() {
        productRepository.deleteAll();
        saveProduct("Laptop", "Business laptop", "1200.00", 10);
        saveProduct("Laptop Pro", "High-end laptop", "2200.00", 0);
        saveProduct("Phone", "Smartphone", "800.00", 5);
        saveProduct("Monitor", "4K monitor", "500.00", 0);
    }

    @Test
    void nameFilter_performsCaseInsensitivePartialSearch() {
        Page<ProductEntity> result = productRepository.findAll(
                ProductSpecification.withName("LAP"), PageRequest.of(0, 10));

        assertEquals(2, result.getTotalElements());
        assertTrue(result.getContent().stream()
                .allMatch(product -> product.getName().toLowerCase().contains("lap")));
    }

    @Test
    void minimumPriceFilter_returnsMatchingProducts() {
        Specification<ProductEntity> specification =
                ProductSpecification.withMinPrice(new BigDecimal("1000.00"));

        Page<ProductEntity> result = productRepository.findAll(specification, PageRequest.of(0, 10));

        assertEquals(2, result.getTotalElements());
    }

    @Test
    void maximumPriceFilter_returnsMatchingProducts() {
        Specification<ProductEntity> specification =
                ProductSpecification.withMaxPrice(new BigDecimal("800.00"));

        Page<ProductEntity> result = productRepository.findAll(specification, PageRequest.of(0, 10));

        assertEquals(2, result.getTotalElements());
    }

    @Test
    void combinedPriceRangeFilter_returnsProductsWithinRange() {
        Specification<ProductEntity> specification = Specification
                .where(ProductSpecification.withMinPrice(new BigDecimal("800.00")))
                .and(ProductSpecification.withMaxPrice(new BigDecimal("2200.00")));

        Page<ProductEntity> result = productRepository.findAll(specification, PageRequest.of(0, 10));

        assertEquals(3, result.getTotalElements());
    }

    @Test
    void inStockFilter_returnsAvailableProducts() {
        Specification<ProductEntity> specification = ProductSpecification.withInStock(true);

        Page<ProductEntity> result = productRepository.findAll(specification, PageRequest.of(0, 10));

        assertEquals(2, result.getTotalElements());
        assertTrue(result.getContent().stream().allMatch(product -> product.getStockQuantity() > 0));
    }

    @Test
    void zeroStockFilter_returnsOutOfStockProducts() {
        Specification<ProductEntity> specification = ProductSpecification.withInStock(false);

        Page<ProductEntity> result = productRepository.findAll(specification, PageRequest.of(0, 10));

        assertEquals(2, result.getTotalElements());
        assertTrue(result.getContent().stream().allMatch(product -> product.getStockQuantity() == 0));
    }

    @Test
    void combinedFilters_returnOnlyMatchingProducts() {
        Specification<ProductEntity> specification = Specification
                .where(ProductSpecification.withName("lap"))
                .and(ProductSpecification.withMinPrice(new BigDecimal("1000.00")))
                .and(ProductSpecification.withInStock(true));

        Page<ProductEntity> result = productRepository.findAll(specification, PageRequest.of(0, 10));

        assertEquals(1, result.getTotalElements());
        assertEquals("Laptop", result.getContent().get(0).getName());
    }

    @Test
    void pagination_returnsRequestedDatabasePage() {
        Page<ProductEntity> firstPage = productRepository.findAll(
                Specification.unrestricted(), PageRequest.of(0, 2, Sort.by("name").ascending()));

        assertEquals(2, firstPage.getContent().size());
        assertEquals(4, firstPage.getTotalElements());
        assertEquals(2, firstPage.getTotalPages());
    }

    @Test
    void ascendingSorting_ordersByName() {
        Page<ProductEntity> result = productRepository.findAll(Specification.unrestricted(),
                PageRequest.of(0, 10, Sort.by("name").ascending()));

        assertEquals("Laptop", result.getContent().get(0).getName());
    }

    @Test
    void descendingSorting_ordersByPriceDescending() {
        Page<ProductEntity> result = productRepository.findAll(Specification.unrestricted(),
                PageRequest.of(0, 10, Sort.by("price").descending()));

        assertEquals(new BigDecimal("2200.00"), result.getContent().get(0).getPrice());
    }

    @Test
    void emptySearch_returnsNoResults() {
        Page<ProductEntity> result = productRepository.findAll(
                ProductSpecification.withName("not present"), PageRequest.of(0, 10));

        assertEquals(0, result.getTotalElements());
        assertTrue(result.getContent().isEmpty());
    }

    private void saveProduct(String name, String description, String price, int stockQuantity) {
        ProductEntity product = new ProductEntity();
        product.setName(name);
        product.setDescription(description);
        product.setPrice(new BigDecimal(price));
        product.setStockQuantity(stockQuantity);
        product.setCreatedAt(LocalDateTime.now());
        productRepository.save(product);
    }
}
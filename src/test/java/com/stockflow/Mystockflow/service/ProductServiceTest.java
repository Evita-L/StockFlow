package com.stockflow.Mystockflow.service;

import com.stockflow.Mystockflow.entity.ProductEntity;
import com.stockflow.Mystockflow.exception.ProductNotFoundException;
import com.stockflow.Mystockflow.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    private ProductService productService;

    @BeforeEach
    void setUp() {
        productService = new ProductService(productRepository);
    }

    @Test
    void createProduct_createsValidProductSuccessfully() {
        // Arrange
        ProductEntity product = validProduct();
        when(productRepository.save(any(ProductEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        ProductEntity created = productService.createProduct(product);

        // Assert
        assertEquals("Laptop", created.getName());
        assertEquals(0, created.getPrice().compareTo(BigDecimal.valueOf(1500)));
        verify(productRepository).save(product);
    }

    @Test
    void createProduct_rejectsNullAndBlankNames() {
        // Arrange
        ProductEntity nullName = validProduct();
        nullName.setName(null);
        ProductEntity blankName = validProduct();
        blankName.setName("   ");

        // Act and Assert
        assertThrows(IllegalArgumentException.class, () -> productService.createProduct(nullName));
        assertThrows(IllegalArgumentException.class, () -> productService.createProduct(blankName));
        verify(productRepository, never()).save(any());
    }

    @Test
    void createProduct_rejectsNullAndNegativePrices() {
        // Arrange
        ProductEntity nullPrice = validProduct();
        nullPrice.setPrice(null);
        ProductEntity negativePrice = validProduct();
        negativePrice.setPrice(new BigDecimal("-1.00"));

        // Act and Assert
        assertThrows(IllegalArgumentException.class, () -> productService.createProduct(nullPrice));
        assertThrows(IllegalArgumentException.class, () -> productService.createProduct(negativePrice));
        verify(productRepository, never()).save(any());
    }

    @Test
    void createProduct_rejectsNullAndNegativeStockQuantities() {
        // Arrange
        ProductEntity nullStock = validProduct();
        nullStock.setStockQuantity(null);
        ProductEntity negativeStock = validProduct();
        negativeStock.setStockQuantity(-1);

        // Act and Assert
        assertThrows(IllegalArgumentException.class, () -> productService.createProduct(nullStock));
        assertThrows(IllegalArgumentException.class, () -> productService.createProduct(negativeStock));
        verify(productRepository, never()).save(any());
    }

    @Test
    void getAllProducts_returnsAllProducts() {
        // Arrange
        List<ProductEntity> products = List.of(validProduct());
        when(productRepository.findAll()).thenReturn(products);

        // Act
        List<ProductEntity> result = productService.getAllProducts();

        // Assert
        assertEquals(products, result);
        verify(productRepository).findAll();
    }

    @Test
    void getProductById_returnsExistingProduct() {
        // Arrange
        ProductEntity product = validProduct();
        product.setId(10L);
        when(productRepository.findById(10L)).thenReturn(Optional.of(product));

        // Act
        ProductEntity result = productService.getProductById(10L);

        // Assert
        assertEquals(product, result);
    }

    @Test
    void getProductById_throwsExceptionWhenProductDoesNotExist() {
        // Arrange
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        // Act and Assert
        assertThrows(ProductNotFoundException.class, () -> productService.getProductById(99L));
    }

    @Test
    void updateProduct_updatesExistingProductSuccessfully() {
        // Arrange
        ProductEntity existing = validProduct();
        existing.setId(7L);
        existing.setDescription("Old description");

        ProductEntity update = validProduct();
        update.setName("Updated Laptop");
        update.setDescription("New description");
        update.setPrice(new BigDecimal("1400.00"));
        update.setStockQuantity(12);

        when(productRepository.findById(7L)).thenReturn(Optional.of(existing));
        when(productRepository.save(existing)).thenReturn(existing);

        // Act
        ProductEntity result = productService.updateProduct(7L, update);

        // Assert
        assertEquals("Updated Laptop", result.getName());
        assertEquals("New description", result.getDescription());
        assertEquals(new BigDecimal("1400.00"), result.getPrice());
        assertEquals(12, result.getStockQuantity());
    }

    @Test
    void updateProduct_preservesExistingProductId() {
        // Arrange
        ProductEntity existing = validProduct();
        existing.setId(25L);
        ProductEntity update = validProduct();

        when(productRepository.findById(25L)).thenReturn(Optional.of(existing));
        when(productRepository.save(existing)).thenReturn(existing);

        // Act
        ProductEntity result = productService.updateProduct(25L, update);

        // Assert
        assertEquals(25L, result.getId());
    }

    @Test
    void deleteProduct_deletesExistingProduct() {
        // Arrange
        ProductEntity existing = validProduct();
        existing.setId(5L);
        when(productRepository.findById(5L)).thenReturn(Optional.of(existing));

        // Act
        productService.deleteProduct(5L);

        // Assert
        verify(productRepository).delete((ProductEntity) existing);
    }

    @Test
    void deleteProduct_throwsExceptionWhenProductDoesNotExist() {
        // Arrange
        when(productRepository.findById(55L)).thenReturn(Optional.empty());

        // Act and Assert
        assertThrows(ProductNotFoundException.class, () -> productService.deleteProduct(55L));
        verify(productRepository, never()).delete(any(ProductEntity.class));
    }

    @Test
    void searchProducts_appliesCaseInsensitiveNameFilterAndDefaults() {
        // Arrange
        ProductEntity product = validProduct();
        product.setId(1L);
        Page<ProductEntity> page = new PageImpl<>(List.of(product),
                org.springframework.data.domain.PageRequest.of(0, 10), 1);
        when(productRepository.findAll(any(org.springframework.data.jpa.domain.Specification.class),
                any(org.springframework.data.domain.Pageable.class))).thenReturn(page);

        // Act
        var result = productService.searchProducts("lap", null, null, null, 0, 10, "id", "asc");

        // Assert
        assertEquals(1, result.getContent().size());
        assertEquals(1L, result.getContent().get(0).getId());
        assertEquals(0, result.getPageNumber());
        assertEquals(10, result.getPageSize());
    }

    @Test
    void searchProducts_appliesCombinedFiltersAndDescendingSort() {
        // Arrange
        Page<ProductEntity> page = new PageImpl<>(List.of(validProduct()));
        when(productRepository.findAll(any(org.springframework.data.jpa.domain.Specification.class),
                any(org.springframework.data.domain.Pageable.class))).thenReturn(page);

        // Act
        var result = productService.searchProducts("lap", new BigDecimal("100.00"),
                new BigDecimal("2000.00"), true, 1, 5, "price", "desc");

        // Assert
        assertEquals(1, result.getContent().size());
        verify(productRepository).findAll(
                (org.springframework.data.jpa.domain.Specification<ProductEntity>) any(org.springframework.data.jpa.domain.Specification.class),
                (org.springframework.data.domain.Pageable) any(org.springframework.data.domain.Pageable.class));
    }

    @Test
    void searchProducts_rejectsInvalidPaginationAndSortingParameters() {
        // Arrange - no repository interaction

        // Act and Assert
        assertThrows(IllegalArgumentException.class,
                () -> productService.searchProducts(null, null, null, null, -1, 10, "id", "asc"));
        assertThrows(IllegalArgumentException.class,
                () -> productService.searchProducts(null, null, null, null, 0, 0, "id", "asc"));
        assertThrows(IllegalArgumentException.class,
                () -> productService.searchProducts(null, null, null, null, 0, 101, "id", "asc"));
        assertThrows(IllegalArgumentException.class,
                () -> productService.searchProducts(null, null, null, null, 0, 10, "unknown", "asc"));
        assertThrows(IllegalArgumentException.class,
                () -> productService.searchProducts(null, null, null, null, 0, 10, "id", "sideways"));
        verify(productRepository, never()).findAll(
                (org.springframework.data.jpa.domain.Specification<ProductEntity>) any(org.springframework.data.jpa.domain.Specification.class),
                (org.springframework.data.domain.Pageable) any(org.springframework.data.domain.Pageable.class));
    }

    @Test
    void searchProducts_returnsEmptyPageForNoMatches() {
        // Arrange
        Page<ProductEntity> emptyPage = new PageImpl<>(List.of(),
                org.springframework.data.domain.PageRequest.of(0, 10), 0);
        when(productRepository.findAll(any(org.springframework.data.jpa.domain.Specification.class),
                any(org.springframework.data.domain.Pageable.class))).thenReturn(emptyPage);

        // Act
        var result = productService.searchProducts("missing", null, null, null, 0, 10, "id", "asc");

        // Assert
        assertEquals(0, result.getContent().size());
        assertEquals(0, result.getTotalElements());
        assertEquals(true, result.isLast());
    }

    private ProductEntity validProduct() {
        ProductEntity product = new ProductEntity();
        product.setName("Laptop");
        product.setDescription("Test laptop");
        product.setPrice(new BigDecimal("1500.00"));
        product.setStockQuantity(10);
        return product;
    }
}

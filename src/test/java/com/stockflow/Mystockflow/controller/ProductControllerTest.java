package com.stockflow.Mystockflow.controller;

import com.stockflow.Mystockflow.dto.ProductPageResponseDto;
import com.stockflow.Mystockflow.dto.ProductResponseDto;
import com.stockflow.Mystockflow.entity.ProductEntity;
import com.stockflow.Mystockflow.exception.GlobalExceptionHandler;
import com.stockflow.Mystockflow.exception.ProductNotFoundException;
import com.stockflow.Mystockflow.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class ProductControllerTest {

    @Mock
    private ProductService productService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        ProductController controller = new ProductController(productService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void postProduct_createsProductAndReturns201() throws Exception {
        // Arrange
        ProductEntity product = validProduct();
        product.setId(1L);
        when(productService.createProduct(any(ProductEntity.class))).thenReturn(product);

        // Act and Assert
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Laptop\",\"description\":\"Test laptop\",\"price\":1500.00,\"stockQuantity\":10}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Laptop"));
    }

    @Test
    void getProductById_returnsRequestedProductAnd200() throws Exception {
        // Arrange
        ProductEntity product = validProduct();
        product.setId(3L);
        when(productService.getProductById(3L)).thenReturn(product);

        // Act and Assert
        mockMvc.perform(get("/api/products/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(3))
                .andExpect(jsonPath("$.name").value("Laptop"));
    }

    @Test
    void getProductById_returns404WhenProductDoesNotExist() throws Exception {
        // Arrange
        when(productService.getProductById(404L))
                .thenThrow(new ProductNotFoundException(404L));

        // Act and Assert
        mockMvc.perform(get("/api/products/404"))
                .andExpect(status().isNotFound());
    }

    @Test
    void putProduct_updatesProductAndReturns200() throws Exception {
        // Arrange
        ProductEntity updated = validProduct();
        updated.setId(2L);
        updated.setName("Updated Laptop");
        when(productService.updateProduct(eq(2L), any(ProductEntity.class))).thenReturn(updated);

        // Act and Assert
        mockMvc.perform(put("/api/products/2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Updated Laptop\",\"description\":\"Test laptop\",\"price\":1500.00,\"stockQuantity\":10}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.name").value("Updated Laptop"));
    }

    @Test
    void deleteProduct_removesProductAndReturns204() throws Exception {
        // Act and Assert
        mockMvc.perform(delete("/api/products/5"))
                .andExpect(status().isNoContent());
    }

    @Test
    void postProduct_returns400ForInvalidProductData() throws Exception {
        // Arrange
        when(productService.createProduct(any(ProductEntity.class)))
                .thenThrow(new IllegalArgumentException("Product name must not be null or blank"));

        // Act and Assert
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"   \",\"price\":1500.00,\"stockQuantity\":10}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void deleteProduct_returns404WhenProductDoesNotExist() throws Exception {
        // Arrange
        doThrow(new ProductNotFoundException(404L))
                .when(productService).deleteProduct(404L);

        // Act and Assert
        mockMvc.perform(delete("/api/products/404"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getAllProducts_returnsPaginatedProductsAnd200() throws Exception {
        // Arrange
        ProductResponseDto product = ProductResponseDto.fromEntity(validProduct());
        ProductPageResponseDto response = new ProductPageResponseDto(List.of(product), 0, 10, 1, 1, true);
        when(productService.searchProducts(null, null, null, null, 0, 10, "id", "asc"))
                .thenReturn(response);

        // Act and Assert
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Laptop"))
                .andExpect(jsonPath("$.pageNumber").value(0))
                .andExpect(jsonPath("$.pageSize").value(10))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.last").value(true));
    }

    @Test
    void getAllProducts_passesSearchFiltersPaginationAndSortingToService() throws Exception {
        // Arrange
        ProductPageResponseDto response = new ProductPageResponseDto(List.of(), 1, 5, 0, 0, true);
        when(productService.searchProducts("lap", new BigDecimal("100.00"),
                new BigDecimal("2000.00"), true, 1, 5, "price", "desc"))
                .thenReturn(response);

        // Act and Assert
        mockMvc.perform(get("/api/products")
                        .param("name", "lap")
                        .param("minPrice", "100.00")
                        .param("maxPrice", "2000.00")
                        .param("inStock", "true")
                        .param("page", "1")
                        .param("size", "5")
                        .param("sortBy", "price")
                        .param("direction", "desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.pageNumber").value(1));
    }

    @Test
    void getAllProducts_returns400ForInvalidSearchParameters() throws Exception {
        // Arrange
        when(productService.searchProducts(null, null, null, null, -1, 10, "id", "asc"))
                .thenThrow(new IllegalArgumentException("Page number must not be negative"));

        // Act and Assert
        mockMvc.perform(get("/api/products").param("page", "-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void getAllProducts_returnsEmptyPageAnd200() throws Exception {
        // Arrange
        ProductPageResponseDto response = new ProductPageResponseDto(List.of(), 0, 10, 0, 0, true);
        when(productService.searchProducts("missing", null, null, null, 0, 10, "id", "asc"))
                .thenReturn(response);

        // Act and Assert
        mockMvc.perform(get("/api/products").param("name", "missing"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isEmpty())
                .andExpect(jsonPath("$.totalElements").value(0));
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

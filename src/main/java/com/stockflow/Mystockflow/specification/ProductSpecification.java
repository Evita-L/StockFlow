package com.stockflow.Mystockflow.specification;

import com.stockflow.Mystockflow.entity.ProductEntity;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.Locale;

public final class ProductSpecification {

    private ProductSpecification() {
    }

    public static Specification<ProductEntity> withName(String name) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.like(criteriaBuilder.lower(root.get("name")),
                        "%" + name.toLowerCase(Locale.ROOT).trim() + "%");
    }

    public static Specification<ProductEntity> withMinPrice(BigDecimal minPrice) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.greaterThanOrEqualTo(root.get("price"), minPrice);
    }

    public static Specification<ProductEntity> withMaxPrice(BigDecimal maxPrice) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.lessThanOrEqualTo(root.get("price"), maxPrice);
    }

    public static Specification<ProductEntity> withInStock(Boolean inStock) {
        if (Boolean.TRUE.equals(inStock)) {
            return (root, query, criteriaBuilder) ->
                    criteriaBuilder.greaterThan(root.get("stockQuantity"), 0);
        }
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("stockQuantity"), 0);
    }
}

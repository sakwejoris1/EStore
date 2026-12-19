package com.estore.repository;

import com.estore.model.Product;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {
    Optional<Product> findBySlug(String slug);
    List<Product> findByFeaturedTrueOrderByCreatedAtDesc();
    List<Product> findByRecentTrueOrderByCreatedAtDesc();
    List<Product> findTop4ByCategoryIdAndIdNotOrderBySalesCountDesc(Long categoryId, Long excludeId);
    long countByBrandId(Long brandId);
    long countByCategoryId(Long categoryId);
}

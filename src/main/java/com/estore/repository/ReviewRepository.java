package com.estore.repository;

import com.estore.model.Review;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByFeaturedTrueOrderByCreatedAtDesc();
    List<Review> findByProductIdOrderByCreatedAtDesc(Long productId);
}

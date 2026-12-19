package com.estore.repository;

import com.estore.model.WishlistItem;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WishlistItemRepository extends JpaRepository<WishlistItem, Long> {
    List<WishlistItem> findByOwnerKeyOrderByCreatedAtDesc(String ownerKey);
    Optional<WishlistItem> findByOwnerKeyAndProductId(String ownerKey, Long productId);
    long countByOwnerKey(String ownerKey);
    void deleteByOwnerKeyAndProductId(String ownerKey, Long productId);
}

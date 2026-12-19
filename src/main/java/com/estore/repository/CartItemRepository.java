package com.estore.repository;

import com.estore.model.CartItem;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    List<CartItem> findByOwnerKeyOrderByIdAsc(String ownerKey);
    Optional<CartItem> findByOwnerKeyAndProductId(String ownerKey, Long productId);
    void deleteByOwnerKey(String ownerKey);
}

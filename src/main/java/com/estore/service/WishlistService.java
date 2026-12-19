package com.estore.service;

import com.estore.model.Product;
import com.estore.model.WishlistItem;
import com.estore.repository.ProductRepository;
import com.estore.repository.WishlistItemRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WishlistService {

    private final WishlistItemRepository wishlistItemRepository;
    private final ProductRepository productRepository;

    public WishlistService(WishlistItemRepository wishlistItemRepository, ProductRepository productRepository) {
        this.wishlistItemRepository = wishlistItemRepository;
        this.productRepository = productRepository;
    }

    public List<WishlistItem> getItems(String ownerKey) {
        return wishlistItemRepository.findByOwnerKeyOrderByCreatedAtDesc(ownerKey);
    }

    public long getCount(String ownerKey) {
        return wishlistItemRepository.countByOwnerKey(ownerKey);
    }

    @Transactional
    public boolean toggle(String ownerKey, Long productId) {
        var existing = wishlistItemRepository.findByOwnerKeyAndProductId(ownerKey, productId);
        if (existing.isPresent()) {
            wishlistItemRepository.delete(existing.get());
            return false;
        }
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));
        wishlistItemRepository.save(new WishlistItem(ownerKey, product));
        return true;
    }

    @Transactional
    public void add(String ownerKey, Long productId) {
        if (wishlistItemRepository.findByOwnerKeyAndProductId(ownerKey, productId).isEmpty()) {
            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new IllegalArgumentException("Product not found"));
            wishlistItemRepository.save(new WishlistItem(ownerKey, product));
        }
    }

    @Transactional
    public void remove(String ownerKey, Long productId) {
        wishlistItemRepository.deleteByOwnerKeyAndProductId(ownerKey, productId);
    }

    @Transactional
    public void mergeGuestWishlist(String guestKey, String userKey) {
        if (guestKey == null || guestKey.equals(userKey)) {
            return;
        }
        List<WishlistItem> items = wishlistItemRepository.findByOwnerKeyOrderByCreatedAtDesc(guestKey);
        for (WishlistItem item : items) {
            add(userKey, item.getProduct().getId());
            wishlistItemRepository.delete(item);
        }
    }
}

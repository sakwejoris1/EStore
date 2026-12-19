package com.estore.service;

import com.estore.dto.CartSummary;
import com.estore.model.CartItem;
import com.estore.model.Product;
import com.estore.repository.CartItemRepository;
import com.estore.repository.ProductRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CartService {

    private static final Map<String, BigDecimal> PERCENT_COUPONS = Map.of(
            "SAVE10", new BigDecimal("0.10"),
            "WELCOME20", new BigDecimal("0.20"));

    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final BigDecimal flatShippingRate;
    private final BigDecimal freeShippingThreshold;

    public CartService(
            CartItemRepository cartItemRepository,
            ProductRepository productRepository,
            @Value("${estore.shipping.flat-rate:10.00}") BigDecimal flatShippingRate,
            @Value("${estore.shipping.free-threshold:250.00}") BigDecimal freeShippingThreshold) {
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
        this.flatShippingRate = flatShippingRate;
        this.freeShippingThreshold = freeShippingThreshold;
    }

    public CartSummary getSummary(String ownerKey, String couponCode) {
        List<CartItem> items = cartItemRepository.findByOwnerKeyOrderByIdAsc(ownerKey);
        int totalQty = items.stream().mapToInt(CartItem::getQuantity).sum();
        BigDecimal subtotal = items.stream()
                .map(CartItem::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        String normalizedCoupon = couponCode == null ? null : couponCode.trim().toUpperCase();
        BigDecimal discount = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        BigDecimal shipping = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        if (!items.isEmpty()) {
            if (normalizedCoupon != null && PERCENT_COUPONS.containsKey(normalizedCoupon)) {
                discount = subtotal.multiply(PERCENT_COUPONS.get(normalizedCoupon))
                        .setScale(2, RoundingMode.HALF_UP);
            }

            boolean freeShipCoupon = "FREESHIP".equals(normalizedCoupon);
            if (!freeShipCoupon && subtotal.subtract(discount).compareTo(freeShippingThreshold) < 0) {
                shipping = flatShippingRate.setScale(2, RoundingMode.HALF_UP);
            }
        }

        BigDecimal grandTotal = subtotal.subtract(discount).add(shipping).max(BigDecimal.ZERO)
                .setScale(2, RoundingMode.HALF_UP);

        return new CartSummary(items, totalQty, subtotal, normalizedCoupon, discount, shipping, grandTotal);
    }

    public int getTotalQuantity(String ownerKey) {
        return cartItemRepository.findByOwnerKeyOrderByIdAsc(ownerKey)
                .stream()
                .mapToInt(CartItem::getQuantity)
                .sum();
    }

    public boolean isValidCoupon(String code) {
        if (code == null || code.isBlank()) {
            return false;
        }
        String normalized = code.trim().toUpperCase();
        return PERCENT_COUPONS.containsKey(normalized) || "FREESHIP".equals(normalized);
    }

    @Transactional
    public void addItem(String ownerKey, Long productId, int quantity) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));
        int qtyToAdd = Math.max(1, quantity);
        int maxStock = Math.max(1, product.getStock());

        Optional<CartItem> existing = cartItemRepository.findByOwnerKeyAndProductId(ownerKey, productId);
        if (existing.isPresent()) {
            CartItem item = existing.get();
            item.setQuantity(Math.min(maxStock, item.getQuantity() + qtyToAdd));
            cartItemRepository.save(item);
        } else {
            cartItemRepository.save(new CartItem(ownerKey, product, Math.min(maxStock, qtyToAdd)));
        }
    }

    @Transactional
    public void updateItemQuantity(String ownerKey, Long itemId, int quantity) {
        Optional<CartItem> existing = cartItemRepository.findById(itemId);
        if (existing.isEmpty() || !existing.get().getOwnerKey().equals(ownerKey)) {
            return;
        }
        CartItem item = existing.get();
        if (quantity <= 0) {
            cartItemRepository.delete(item);
        } else {
            int maxStock = Math.max(1, item.getProduct().getStock());
            item.setQuantity(Math.min(maxStock, quantity));
            cartItemRepository.save(item);
        }
    }

    @Transactional
    public void removeItem(String ownerKey, Long itemId) {
        cartItemRepository.findById(itemId)
                .filter(item -> item.getOwnerKey().equals(ownerKey))
                .ifPresent(cartItemRepository::delete);
    }

    @Transactional
    public void clearCart(String ownerKey) {
        cartItemRepository.deleteByOwnerKey(ownerKey);
    }

    @Transactional
    public void mergeGuestCart(String guestKey, String userKey) {
        if (guestKey == null || guestKey.equals(userKey)) {
            return;
        }
        List<CartItem> guestItems = cartItemRepository.findByOwnerKeyOrderByIdAsc(guestKey);
        for (CartItem guestItem : guestItems) {
            addItem(userKey, guestItem.getProduct().getId(), guestItem.getQuantity());
            cartItemRepository.delete(guestItem);
        }
    }
}

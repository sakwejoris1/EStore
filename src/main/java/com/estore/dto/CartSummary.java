package com.estore.dto;

import com.estore.model.CartItem;
import java.math.BigDecimal;
import java.util.List;

public class CartSummary {

    private final List<CartItem> items;
    private final int totalQuantity;
    private final BigDecimal subtotal;
    private final String couponCode;
    private final BigDecimal discountAmount;
    private final BigDecimal shippingCost;
    private final BigDecimal grandTotal;

    public CartSummary(
            List<CartItem> items,
            int totalQuantity,
            BigDecimal subtotal,
            String couponCode,
            BigDecimal discountAmount,
            BigDecimal shippingCost,
            BigDecimal grandTotal) {
        this.items = items;
        this.totalQuantity = totalQuantity;
        this.subtotal = subtotal;
        this.couponCode = couponCode;
        this.discountAmount = discountAmount;
        this.shippingCost = shippingCost;
        this.grandTotal = grandTotal;
    }

    public List<CartItem> getItems() {
        return items;
    }

    public int getTotalQuantity() {
        return totalQuantity;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public String getCouponCode() {
        return couponCode;
    }

    public BigDecimal getDiscountAmount() {
        return discountAmount;
    }

    public BigDecimal getShippingCost() {
        return shippingCost;
    }

    public BigDecimal getGrandTotal() {
        return grandTotal;
    }

    public boolean isEmpty() {
        return items == null || items.isEmpty();
    }
}

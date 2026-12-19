package com.estore.service;

import com.estore.dto.CartSummary;
import com.estore.dto.CheckoutForm;
import com.estore.model.CartItem;
import com.estore.model.Order;
import com.estore.model.OrderItem;
import com.estore.model.OrderStatus;
import com.estore.model.PaymentMethod;
import com.estore.model.Product;
import com.estore.model.UserAccount;
import com.estore.repository.OrderRepository;
import com.estore.repository.ProductRepository;
import java.time.Year;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final CartService cartService;
    private final AtomicInteger sequence = new AtomicInteger(1000);

    public OrderService(OrderRepository orderRepository, ProductRepository productRepository, CartService cartService) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.cartService = cartService;
    }

    public Optional<Order> findByOrderNumber(String orderNumber) {
        return orderRepository.findByOrderNumber(orderNumber);
    }

    public List<Order> getOrdersForUser(Long userId) {
        return orderRepository.findByUserAccountIdOrderByCreatedAtDesc(userId);
    }

    @Transactional
    public Order placeOrder(String ownerKey, String couponCode, CheckoutForm form, UserAccount user) {
        CartSummary summary = cartService.getSummary(ownerKey, couponCode);
        if (summary.isEmpty()) {
            throw new IllegalStateException("Your cart is empty.");
        }

        Order order = new Order();
        order.setOrderNumber("EST-" + Year.now().getValue() + "-" + sequence.incrementAndGet());
        order.setUserAccount(user);

        order.setBillingFirstName(form.getBillingFirstName().trim());
        order.setBillingLastName(form.getBillingLastName().trim());
        order.setBillingEmail(form.getBillingEmail().trim());
        order.setBillingPhone(form.getBillingPhone().trim());
        order.setBillingAddress(form.getBillingAddress().trim());
        order.setBillingCountry(form.getBillingCountry().trim());
        order.setBillingCity(form.getBillingCity().trim());
        order.setBillingState(form.getBillingState().trim());
        order.setBillingZipCode(form.getBillingZipCode().trim());

        order.setShipToDifferentAddress(form.isShipToDifferentAddress());
        if (form.isShipToDifferentAddress()) {
            order.setShippingFirstName(fallback(form.getShippingFirstName(), order.getBillingFirstName()));
            order.setShippingLastName(fallback(form.getShippingLastName(), order.getBillingLastName()));
            order.setShippingEmail(fallback(form.getShippingEmail(), order.getBillingEmail()));
            order.setShippingPhone(fallback(form.getShippingPhone(), order.getBillingPhone()));
            order.setShippingAddress(fallback(form.getShippingAddress(), order.getBillingAddress()));
            order.setShippingCountry(fallback(form.getShippingCountry(), order.getBillingCountry()));
            order.setShippingCity(fallback(form.getShippingCity(), order.getBillingCity()));
            order.setShippingState(fallback(form.getShippingState(), order.getBillingState()));
            order.setShippingZipCode(fallback(form.getShippingZipCode(), order.getBillingZipCode()));
        }

        order.setPaymentMethod(form.getPaymentMethod() != null ? form.getPaymentMethod() : PaymentMethod.CASH_ON_DELIVERY);
        order.setStatus(OrderStatus.CONFIRMED);
        order.setCouponCode(summary.getDiscountAmount().signum() > 0 || "FREESHIP".equals(summary.getCouponCode())
                ? summary.getCouponCode() : null);
        order.setSubtotal(summary.getSubtotal());
        order.setDiscountAmount(summary.getDiscountAmount());
        order.setShippingCost(summary.getShippingCost());
        order.setGrandTotal(summary.getGrandTotal());

        for (CartItem cartItem : summary.getItems()) {
            Product product = cartItem.getProduct();
            OrderItem orderItem = new OrderItem(
                    product,
                    product.getName(),
                    product.getPrice(),
                    cartItem.getQuantity());
            order.addItem(orderItem);

            product.setStock(Math.max(0, product.getStock() - cartItem.getQuantity()));
            product.setSalesCount(product.getSalesCount() + cartItem.getQuantity());
            productRepository.save(product);
        }

        Order saved = orderRepository.save(order);
        cartService.clearCart(ownerKey);
        return saved;
    }

    private String fallback(String candidate, String defaultValue) {
        return (candidate == null || candidate.isBlank()) ? defaultValue : candidate.trim();
    }
}

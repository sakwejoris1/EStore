package com.estore.controller;

import com.estore.dto.CartSummary;
import com.estore.dto.CheckoutForm;
import com.estore.model.Order;
import com.estore.model.PaymentMethod;
import com.estore.model.UserAccount;
import com.estore.service.AccountService;
import com.estore.service.CartService;
import com.estore.service.OrderService;
import com.estore.service.SessionContextService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class CheckoutController {

    private final CartService cartService;
    private final OrderService orderService;
    private final AccountService accountService;
    private final SessionContextService sessionContextService;

    public CheckoutController(
            CartService cartService,
            OrderService orderService,
            AccountService accountService,
            SessionContextService sessionContextService) {
        this.cartService = cartService;
        this.orderService = orderService;
        this.accountService = accountService;
        this.sessionContextService = sessionContextService;
    }

    @GetMapping("/checkout")
    public String showCheckout(HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        String ownerKey = sessionContextService.getOwnerKey(session);
        String coupon = sessionContextService.getAppliedCoupon(session);
        CartSummary summary = cartService.getSummary(ownerKey, coupon);

        if (summary.isEmpty()) {
            redirectAttributes.addFlashAttribute("infoMessage", "Your cart is empty. Add products before checking out.");
            return "redirect:/products";
        }

        CheckoutForm form = new CheckoutForm();
        UserAccount user = accountService.findById(sessionContextService.getLoggedInUserId(session)).orElse(null);
        if (user != null) {
            form.setBillingFirstName(user.getFirstName());
            form.setBillingLastName(user.getLastName());
            form.setBillingEmail(user.getEmail());
            form.setBillingPhone(user.getPhone());
            form.setBillingAddress(user.getAddress());
            form.setBillingCountry(user.getCountry() != null ? user.getCountry() : "United States");
            form.setBillingCity(user.getCity());
            form.setBillingState(user.getState());
            form.setBillingZipCode(user.getZipCode());
        }

        model.addAttribute("activePage", "checkout");
        model.addAttribute("cartSummary", summary);
        model.addAttribute("checkoutForm", form);
        model.addAttribute("paymentMethods", PaymentMethod.values());
        return "checkout";
    }

    @PostMapping("/checkout")
    public String placeOrder(
            @ModelAttribute CheckoutForm form,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {
        String ownerKey = sessionContextService.getOwnerKey(session);
        String coupon = sessionContextService.getAppliedCoupon(session);
        CartSummary summary = cartService.getSummary(ownerKey, coupon);

        if (summary.isEmpty()) {
            redirectAttributes.addFlashAttribute("infoMessage", "Your cart is empty.");
            return "redirect:/products";
        }

        if (isBlank(form.getBillingFirstName())
                || isBlank(form.getBillingLastName())
                || isBlank(form.getBillingEmail())
                || isBlank(form.getBillingPhone())
                || isBlank(form.getBillingAddress())
                || isBlank(form.getBillingCity())
                || isBlank(form.getBillingState())
                || isBlank(form.getBillingZipCode())) {
            model.addAttribute("activePage", "checkout");
            model.addAttribute("cartSummary", summary);
            model.addAttribute("checkoutForm", form);
            model.addAttribute("paymentMethods", PaymentMethod.values());
            model.addAttribute("errorMessage", "Please complete all required billing address fields.");
            return "checkout";
        }

        UserAccount user = accountService.findById(sessionContextService.getLoggedInUserId(session)).orElse(null);

        if (user == null && form.isCreateAccount()) {
            try {
                user = accountService.register(
                        form.getBillingFirstName(),
                        form.getBillingLastName(),
                        form.getBillingEmail(),
                        form.getNewAccountPassword(),
                        form.getBillingPhone());
                session.setAttribute(SessionContextService.USER_ID_ATTR, user.getId());
            } catch (IllegalArgumentException ex) {
                model.addAttribute("activePage", "checkout");
                model.addAttribute("cartSummary", summary);
                model.addAttribute("checkoutForm", form);
                model.addAttribute("paymentMethods", PaymentMethod.values());
                model.addAttribute("errorMessage", ex.getMessage());
                return "checkout";
            }
        }

        Order order = orderService.placeOrder(ownerKey, coupon, form, user);
        sessionContextService.setAppliedCoupon(session, null);
        redirectAttributes.addFlashAttribute("successMessage", "Order " + order.getOrderNumber() + " placed successfully!");
        return "redirect:/orders/" + order.getOrderNumber();
    }

    @GetMapping("/orders/{orderNumber}")
    public String orderConfirmation(@PathVariable String orderNumber, Model model) {
        Order order = orderService.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
        model.addAttribute("activePage", "checkout");
        model.addAttribute("order", order);
        return "order-confirmation";
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}

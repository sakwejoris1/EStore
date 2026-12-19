package com.estore.controller;

import com.estore.dto.CartSummary;
import com.estore.service.CartService;
import com.estore.service.SessionContextService;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/cart")
public class CartController {

    private final CartService cartService;
    private final SessionContextService sessionContextService;

    public CartController(CartService cartService, SessionContextService sessionContextService) {
        this.cartService = cartService;
        this.sessionContextService = sessionContextService;
    }

    @GetMapping
    public String viewCart(HttpSession session, Model model) {
        String ownerKey = sessionContextService.getOwnerKey(session);
        String coupon = sessionContextService.getAppliedCoupon(session);
        CartSummary summary = cartService.getSummary(ownerKey, coupon);

        model.addAttribute("activePage", "cart");
        model.addAttribute("cartSummary", summary);
        return "cart";
    }

    @PostMapping("/add")
    public String addToCart(
            @RequestParam("productId") Long productId,
            @RequestParam(value = "quantity", defaultValue = "1") int quantity,
            @RequestParam(value = "buyNow", defaultValue = "false") boolean buyNow,
            @RequestParam(value = "redirect", required = false) String redirect,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        String ownerKey = sessionContextService.getOwnerKey(session);
        cartService.addItem(ownerKey, productId, quantity);
        if (buyNow) {
            return "redirect:/checkout";
        }
        redirectAttributes.addFlashAttribute("successMessage", "Item added to your cart.");
        return "redirect:" + HomeController.safeRedirect(redirect, "/cart");
    }

    @PostMapping("/update")
    public String updateCart(
            @RequestParam(value = "itemIds", required = false) List<Long> itemIds,
            @RequestParam(value = "quantities", required = false) List<Integer> quantities,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        String ownerKey = sessionContextService.getOwnerKey(session);
        if (itemIds != null && quantities != null && itemIds.size() == quantities.size()) {
            for (int i = 0; i < itemIds.size(); i++) {
                cartService.updateItemQuantity(ownerKey, itemIds.get(i), quantities.get(i));
            }
            redirectAttributes.addFlashAttribute("successMessage", "Cart updated.");
        }
        return "redirect:/cart";
    }

    @PostMapping("/remove/{itemId}")
    public String removeItem(
            @PathVariable Long itemId,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        String ownerKey = sessionContextService.getOwnerKey(session);
        cartService.removeItem(ownerKey, itemId);
        redirectAttributes.addFlashAttribute("infoMessage", "Item removed from your cart.");
        return "redirect:/cart";
    }

    @PostMapping("/clear")
    public String clearCart(HttpSession session, RedirectAttributes redirectAttributes) {
        String ownerKey = sessionContextService.getOwnerKey(session);
        cartService.clearCart(ownerKey);
        sessionContextService.setAppliedCoupon(session, null);
        redirectAttributes.addFlashAttribute("infoMessage", "Cart cleared.");
        return "redirect:/cart";
    }

    @PostMapping("/coupon")
    public String applyCoupon(
            @RequestParam("code") String code,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        if (cartService.isValidCoupon(code)) {
            sessionContextService.setAppliedCoupon(session, code);
            redirectAttributes.addFlashAttribute("successMessage", "Coupon '" + code.trim().toUpperCase() + "' applied!");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Invalid coupon code. Try SAVE10, WELCOME20, or FREESHIP.");
        }
        return "redirect:/cart";
    }

    @PostMapping("/coupon/remove")
    public String removeCoupon(HttpSession session, RedirectAttributes redirectAttributes) {
        sessionContextService.setAppliedCoupon(session, null);
        redirectAttributes.addFlashAttribute("infoMessage", "Coupon removed.");
        return "redirect:/cart";
    }
}

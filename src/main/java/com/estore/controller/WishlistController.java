package com.estore.controller;

import com.estore.service.CartService;
import com.estore.service.SessionContextService;
import com.estore.service.WishlistService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/wishlist")
public class WishlistController {

    private final WishlistService wishlistService;
    private final CartService cartService;
    private final SessionContextService sessionContextService;

    public WishlistController(
            WishlistService wishlistService,
            CartService cartService,
            SessionContextService sessionContextService) {
        this.wishlistService = wishlistService;
        this.cartService = cartService;
        this.sessionContextService = sessionContextService;
    }

    @GetMapping
    public String viewWishlist(HttpSession session, Model model) {
        String ownerKey = sessionContextService.getOwnerKey(session);
        model.addAttribute("activePage", "wishlist");
        model.addAttribute("wishlistItems", wishlistService.getItems(ownerKey));
        return "wishlist";
    }

    @PostMapping("/toggle")
    public String toggle(
            @RequestParam("productId") Long productId,
            @RequestParam(value = "redirect", required = false) String redirect,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        String ownerKey = sessionContextService.getOwnerKey(session);
        boolean added = wishlistService.toggle(ownerKey, productId);
        redirectAttributes.addFlashAttribute(
                added ? "successMessage" : "infoMessage",
                added ? "Added to your wishlist." : "Removed from your wishlist.");
        return "redirect:" + HomeController.safeRedirect(redirect, "/wishlist");
    }

    @PostMapping("/remove/{productId}")
    public String remove(
            @PathVariable Long productId,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        String ownerKey = sessionContextService.getOwnerKey(session);
        wishlistService.remove(ownerKey, productId);
        redirectAttributes.addFlashAttribute("infoMessage", "Removed from your wishlist.");
        return "redirect:/wishlist";
    }

    @PostMapping("/move-to-cart/{productId}")
    public String moveToCart(
            @PathVariable Long productId,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        String ownerKey = sessionContextService.getOwnerKey(session);
        cartService.addItem(ownerKey, productId, 1);
        wishlistService.remove(ownerKey, productId);
        redirectAttributes.addFlashAttribute("successMessage", "Moved item to your cart.");
        return "redirect:/cart";
    }
}

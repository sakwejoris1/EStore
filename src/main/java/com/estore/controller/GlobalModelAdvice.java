package com.estore.controller;

import com.estore.model.Category;
import com.estore.model.UserAccount;
import com.estore.service.AccountService;
import com.estore.service.CartService;
import com.estore.service.CatalogService;
import com.estore.service.SessionContextService;
import com.estore.service.WishlistService;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalModelAdvice {

    private final SessionContextService sessionContextService;
    private final CartService cartService;
    private final WishlistService wishlistService;
    private final AccountService accountService;
    private final CatalogService catalogService;

    public GlobalModelAdvice(
            SessionContextService sessionContextService,
            CartService cartService,
            WishlistService wishlistService,
            AccountService accountService,
            CatalogService catalogService) {
        this.sessionContextService = sessionContextService;
        this.cartService = cartService;
        this.wishlistService = wishlistService;
        this.accountService = accountService;
        this.catalogService = catalogService;
    }

    @ModelAttribute("cartCount")
    public int cartCount(HttpSession session) {
        String ownerKey = sessionContextService.getOwnerKey(session);
        return cartService.getTotalQuantity(ownerKey);
    }

    @ModelAttribute("wishlistCount")
    public long wishlistCount(HttpSession session) {
        String ownerKey = sessionContextService.getOwnerKey(session);
        return wishlistService.getCount(ownerKey);
    }

    @ModelAttribute("currentUser")
    public UserAccount currentUser(HttpSession session) {
        Long userId = sessionContextService.getLoggedInUserId(session);
        return accountService.findById(userId).orElse(null);
    }

    @ModelAttribute("navCategories")
    public List<Category> navCategories() {
        return catalogService.getAllCategories();
    }
}

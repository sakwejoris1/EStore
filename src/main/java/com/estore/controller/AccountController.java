package com.estore.controller;

import com.estore.model.UserAccount;
import com.estore.service.AccountService;
import com.estore.service.CartService;
import com.estore.service.OrderService;
import com.estore.service.SessionContextService;
import com.estore.service.WishlistService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AccountController {

    private final AccountService accountService;
    private final CartService cartService;
    private final WishlistService wishlistService;
    private final OrderService orderService;
    private final SessionContextService sessionContextService;

    public AccountController(
            AccountService accountService,
            CartService cartService,
            WishlistService wishlistService,
            OrderService orderService,
            SessionContextService sessionContextService) {
        this.accountService = accountService;
        this.cartService = cartService;
        this.wishlistService = wishlistService;
        this.orderService = orderService;
        this.sessionContextService = sessionContextService;
    }

    @GetMapping("/login")
    public String loginForm(HttpSession session, Model model) {
        if (sessionContextService.getLoggedInUserId(session) != null) {
            return "redirect:/account";
        }
        model.addAttribute("activePage", "account");
        return "login";
    }

    @PostMapping("/login")
    public String login(
            @RequestParam("email") String email,
            @RequestParam("password") String password,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        var userOpt = accountService.authenticate(email, password);
        if (userOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Invalid email or password.");
            return "redirect:/login";
        }
        UserAccount user = userOpt.get();
        String guestKey = sessionContextService.getExistingGuestKey(session);
        String userKey = "user:" + user.getId();
        cartService.mergeGuestCart(guestKey, userKey);
        wishlistService.mergeGuestWishlist(guestKey, userKey);

        session.setAttribute(SessionContextService.USER_ID_ATTR, user.getId());
        redirectAttributes.addFlashAttribute("successMessage", "Welcome back, " + user.getFirstName() + "!");
        return "redirect:/account";
    }

    @GetMapping("/register")
    public String registerForm(HttpSession session, Model model) {
        if (sessionContextService.getLoggedInUserId(session) != null) {
            return "redirect:/account";
        }
        model.addAttribute("activePage", "account");
        return "register";
    }

    @PostMapping("/register")
    public String register(
            @RequestParam("firstName") String firstName,
            @RequestParam("lastName") String lastName,
            @RequestParam("email") String email,
            @RequestParam(value = "phone", required = false) String phone,
            @RequestParam("password") String password,
            @RequestParam("confirmPassword") String confirmPassword,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        if (!password.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Passwords do not match.");
            return "redirect:/register";
        }
        try {
            UserAccount user = accountService.register(firstName, lastName, email, password, phone);
            String guestKey = sessionContextService.getExistingGuestKey(session);
            String userKey = "user:" + user.getId();
            cartService.mergeGuestCart(guestKey, userKey);
            wishlistService.mergeGuestWishlist(guestKey, userKey);

            session.setAttribute(SessionContextService.USER_ID_ATTR, user.getId());
            redirectAttributes.addFlashAttribute("successMessage", "Account created! Welcome to EStore, " + user.getFirstName() + ".");
            return "redirect:/account";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/register";
        }
    }

    @PostMapping("/logout")
    public String logout(HttpSession session, RedirectAttributes redirectAttributes) {
        session.removeAttribute(SessionContextService.USER_ID_ATTR);
        session.removeAttribute(SessionContextService.COUPON_ATTR);
        redirectAttributes.addFlashAttribute("infoMessage", "You have been signed out.");
        return "redirect:/";
    }

    @GetMapping("/account")
    public String accountDashboard(HttpSession session, Model model) {
        Long userId = sessionContextService.getLoggedInUserId(session);
        UserAccount user = accountService.findById(userId).orElse(null);
        if (user == null) {
            return "redirect:/login";
        }
        model.addAttribute("activePage", "account");
        model.addAttribute("user", user);
        model.addAttribute("orders", orderService.getOrdersForUser(user.getId()));
        return "account";
    }

    @PostMapping("/account/profile")
    public String updateProfile(
            @RequestParam("firstName") String firstName,
            @RequestParam("lastName") String lastName,
            @RequestParam(value = "phone", required = false) String phone,
            @RequestParam(value = "address", required = false) String address,
            @RequestParam(value = "country", required = false) String country,
            @RequestParam(value = "city", required = false) String city,
            @RequestParam(value = "state", required = false) String state,
            @RequestParam(value = "zipCode", required = false) String zipCode,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        Long userId = sessionContextService.getLoggedInUserId(session);
        UserAccount user = accountService.findById(userId).orElse(null);
        if (user == null) {
            return "redirect:/login";
        }
        accountService.updateProfile(user, firstName, lastName, phone, address, country, city, state, zipCode);
        redirectAttributes.addFlashAttribute("successMessage", "Profile updated successfully.");
        return "redirect:/account";
    }
}

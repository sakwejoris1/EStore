package com.estore.controller;

import com.estore.model.NewsletterSubscriber;
import com.estore.repository.NewsletterSubscriberRepository;
import com.estore.service.CatalogService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class HomeController {

    private final CatalogService catalogService;
    private final NewsletterSubscriberRepository newsletterRepository;

    public HomeController(CatalogService catalogService, NewsletterSubscriberRepository newsletterRepository) {
        this.catalogService = catalogService;
        this.newsletterRepository = newsletterRepository;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("activePage", "home");
        model.addAttribute("featuredProducts", catalogService.getFeaturedProducts());
        model.addAttribute("recentProducts", catalogService.getRecentProducts());
        model.addAttribute("brands", catalogService.getAllBrands());
        model.addAttribute("reviews", catalogService.getFeaturedReviews());
        return "index";
    }

    @PostMapping("/newsletter")
    public String subscribeNewsletter(
            @RequestParam("email") String email,
            @RequestParam(value = "redirect", required = false) String redirect,
            RedirectAttributes redirectAttributes) {
        String trimmed = email == null ? "" : email.trim().toLowerCase();
        if (trimmed.isEmpty() || !trimmed.contains("@")) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please enter a valid email address.");
        } else if (newsletterRepository.existsByEmailIgnoreCase(trimmed)) {
            redirectAttributes.addFlashAttribute("infoMessage", "You are already subscribed to our newsletter.");
        } else {
            newsletterRepository.save(new NewsletterSubscriber(trimmed));
            redirectAttributes.addFlashAttribute("successMessage", "Thank you for subscribing to the EStore newsletter!");
        }
        return "redirect:" + safeRedirect(redirect, "/");
    }

    @GetMapping("/index.html")
    public String legacyIndex() {
        return "redirect:/";
    }

    @GetMapping("/product-list.html")
    public String legacyProductList() {
        return "redirect:/products";
    }

    @GetMapping("/cart.html")
    public String legacyCart() {
        return "redirect:/cart";
    }

    @GetMapping("/checkout.html")
    public String legacyCheckout() {
        return "redirect:/checkout";
    }

    @GetMapping("/contact.html")
    public String legacyContact() {
        return "redirect:/contact";
    }

    @GetMapping("/wishlist.html")
    public String legacyWishlist() {
        return "redirect:/wishlist";
    }

    static String safeRedirect(String candidate, String fallback) {
        if (candidate != null && candidate.startsWith("/") && !candidate.startsWith("//")) {
            return candidate;
        }
        return fallback;
    }
}

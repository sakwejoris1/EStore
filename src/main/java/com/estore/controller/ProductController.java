package com.estore.controller;

import com.estore.model.Product;
import com.estore.service.CatalogService;
import java.math.BigDecimal;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/products")
public class ProductController {

    private final CatalogService catalogService;

    public ProductController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping
    public String listProducts(
            @RequestParam(value = "q", required = false) String query,
            @RequestParam(value = "category", required = false) String category,
            @RequestParam(value = "brand", required = false) String brand,
            @RequestParam(value = "tag", required = false) String tag,
            @RequestParam(value = "minPrice", required = false) BigDecimal minPrice,
            @RequestParam(value = "maxPrice", required = false) BigDecimal maxPrice,
            @RequestParam(value = "sort", defaultValue = "newest") String sort,
            @RequestParam(value = "page", defaultValue = "0") int page,
            Model model) {

        Page<Product> productPage = catalogService.searchProducts(
                query, category, brand, tag, minPrice, maxPrice, sort, page, 9);

        model.addAttribute("activePage", "products");
        model.addAttribute("productPage", productPage);
        model.addAttribute("products", productPage.getContent());
        model.addAttribute("categoriesWithCounts", catalogService.getCategoriesWithCounts());
        model.addAttribute("brandsWithCounts", catalogService.getBrandsWithCounts());
        model.addAttribute("sidebarProducts", catalogService.getSidebarProducts());
        model.addAttribute("tags", catalogService.getAllTags());
        model.addAttribute("brands", catalogService.getAllBrands());

        model.addAttribute("query", query);
        model.addAttribute("category", category);
        model.addAttribute("brand", brand);
        model.addAttribute("tag", tag);
        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);
        model.addAttribute("sort", sort);
        return "product-list";
    }

    @GetMapping("/{slug}")
    public String productDetail(@PathVariable String slug, Model model) {
        Product product = catalogService.findBySlug(slug)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));

        model.addAttribute("activePage", "products");
        model.addAttribute("product", product);
        model.addAttribute("productReviews", catalogService.getProductReviews(product.getId()));
        model.addAttribute("relatedProducts", catalogService.getRelatedProducts(product));
        model.addAttribute("categoriesWithCounts", catalogService.getCategoriesWithCounts());
        model.addAttribute("brandsWithCounts", catalogService.getBrandsWithCounts());
        model.addAttribute("sidebarProducts", catalogService.getSidebarProducts());
        model.addAttribute("tags", catalogService.getAllTags());
        model.addAttribute("brands", catalogService.getAllBrands());
        return "product-detail";
    }

    @PostMapping("/{slug}/reviews")
    public String submitReview(
            @PathVariable String slug,
            @RequestParam("customerName") String customerName,
            @RequestParam(value = "profession", required = false) String profession,
            @RequestParam("rating") int rating,
            @RequestParam("comment") String comment,
            RedirectAttributes redirectAttributes) {
        Product product = catalogService.findBySlug(slug)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));

        if (customerName.isBlank() || comment.isBlank()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please provide your name and review comment.");
            return "redirect:/products/" + slug;
        }

        catalogService.addProductReview(product, customerName, profession, rating, comment);
        redirectAttributes.addFlashAttribute("successMessage", "Thank you! Your review has been posted.");
        return "redirect:/products/" + slug;
    }
}

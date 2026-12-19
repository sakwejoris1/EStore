package com.estore.config;

import com.estore.model.Brand;
import com.estore.model.Category;
import com.estore.model.Product;
import com.estore.model.Review;
import com.estore.repository.BrandRepository;
import com.estore.repository.CategoryRepository;
import com.estore.repository.ProductRepository;
import com.estore.repository.ReviewRepository;
import com.estore.service.AccountService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final BrandRepository brandRepository;
    private final ProductRepository productRepository;
    private final ReviewRepository reviewRepository;
    private final AccountService accountService;

    public DataInitializer(
            CategoryRepository categoryRepository,
            BrandRepository brandRepository,
            ProductRepository productRepository,
            ReviewRepository reviewRepository,
            AccountService accountService) {
        this.categoryRepository = categoryRepository;
        this.brandRepository = brandRepository;
        this.productRepository = productRepository;
        this.reviewRepository = reviewRepository;
        this.accountService = accountService;
    }

    @Override
    public void run(String... args) {
        if (categoryRepository.count() > 0) {
            return;
        }

        Category fashion = categoryRepository.save(new Category("Fashion & Beauty", "fashion-beauty", "fa-female", "/img/category-1.jpg"));
        Category kids = categoryRepository.save(new Category("Kids & Babies Clothes", "kids-babies", "fa-child", "/img/category-2.jpg"));
        Category apparel = categoryRepository.save(new Category("Men & Women Clothes", "men-women", "fa-tshirt", "/img/category-3.jpg"));
        Category gadgets = categoryRepository.save(new Category("Gadgets & Accessories", "gadgets-accessories", "fa-mobile-alt", "/img/category-4.jpg"));
        Category electronics = categoryRepository.save(new Category("Electronics & Accessories", "electronics", "fa-microchip", "/img/category-5.jpg"));

        Brand vellura = brandRepository.save(new Brand("Vellura", "vellura", "/img/brand-1.png"));
        Brand nordic = brandRepository.save(new Brand("Nordic Loom", "nordic-loom", "/img/brand-2.png"));
        Brand aura = brandRepository.save(new Brand("Aura Wear", "aura-wear", "/img/brand-3.png"));
        Brand pulse = brandRepository.save(new Brand("Pulse Tech", "pulse-tech", "/img/brand-4.png"));
        Brand crest = brandRepository.save(new Brand("Crestline", "crestline", "/img/brand-5.png"));
        Brand solis = brandRepository.save(new Brand("Solis Goods", "solis-goods", "/img/brand-6.png"));

        Product p1 = createProduct("Classic Tailored Jacket", "classic-tailored-jacket",
                "Lightweight breathable blazer with modern slim fit, ideal for smart-casual and evening wear.",
                "129.00", "169.00", "/img/product-1.jpg", 5, 24, true, false, 142, "fashion,jacket,bestseller", apparel, vellura, 1);
        Product p2 = createProduct("Pleated Summer Dress", "pleated-summer-dress",
                "Flowy midi dress crafted from soft cotton blend with flattering waist tie and airy silhouette.",
                "89.00", "115.00", "/img/product-2.jpg", 5, 18, true, false, 128, "fashion,dress,summer", fashion, aura, 2);
        Product p3 = createProduct("Essential Linen Shirt", "essential-linen-shirt",
                "Relaxed-fit button-down woven from washed European linen for effortless everyday comfort.",
                "64.00", "79.00", "/img/product-3.jpg", 4, 32, true, false, 95, "shirt,linen,casual", apparel, nordic, 3);
        Product p4 = createProduct("Velvet Evening Heels", "velvet-evening-heels",
                "Cushioned footbed meets timeless silhouette in these soft matte evening pumps.",
                "99.00", "129.00", "/img/product-4.jpg", 5, 15, true, false, 84, "shoes,fashion,luxury", fashion, crest, 4);
        Product p5 = createProduct("Cashmere Blend Knit", "cashmere-blend-knit",
                "Ultra-soft ribbed sweater spun with ethically sourced cashmere and merino wool.",
                "149.00", "189.00", "/img/product-5.jpg", 5, 12, true, true, 76, "knitwear,winter,premium", apparel, vellura, 5);
        Product p6 = createProduct("Urban Leather Tote", "urban-leather-tote",
                "Structured full-grain leather tote sized for daily essentials and a 15-inch laptop.",
                "175.00", "210.00", "/img/product-6.jpg", 5, 20, false, true, 112, "bag,leather,accessories", fashion, solis, 6);
        Product p7 = createProduct("Kids Organic Hoodie", "kids-organic-hoodie",
                "Cozy brushed-fleece hoodie made from 100% organic cotton for active little explorers.",
                "42.00", "55.00", "/img/product-7.jpg", 5, 40, false, true, 63, "kids,hoodie,organic", kids, nordic, 7);
        Product p8 = createProduct("Wireless Studio Buds", "wireless-studio-buds",
                "Active noise-cancelling earbuds delivering crisp acoustics and 30-hour battery life.",
                "159.00", "199.00", "/img/product-8.jpg", 5, 28, false, true, 189, "audio,wireless,gadgets", electronics, pulse, 8);
        Product p9 = createProduct("Chrono Smart Watch", "chrono-smart-watch",
                "Minimalist stainless-steel smartwatch with health tracking, GPS, and 7-day battery.",
                "229.00", "279.00", "/img/product-9.jpg", 4, 16, false, true, 154, "watch,smart,gadgets", gadgets, pulse, 9);
        Product p10 = createProduct("Minimalist Aviator Shades", "minimalist-aviator-shades",
                "Polarized UV400 lenses set in a featherlight titanium frame for all-day clarity.",
                "74.00", "95.00", "/img/product-10.jpg", 5, 35, false, true, 98, "sunglasses,accessories,summer", gadgets, crest, 10);
        Product p11 = createProduct("Canvas Travel Weekender", "canvas-travel-weekender",
                "Water-resistant waxed canvas duffle with brass hardware and padded shoulder strap.",
                "118.00", "145.00", "/img/product-6.jpg", 4, 19, true, true, 67, "travel,bag,weekend", gadgets, solis, 11);
        Product p12 = createProduct("Kids Denim Overalls", "kids-denim-overalls",
                "Durable stretch denim overalls with adjustable straps designed for everyday play.",
                "48.00", "62.00", "/img/product-7.jpg", 5, 27, false, true, 54, "kids,denim,casual", kids, aura, 12);

        productRepository.saveAll(List.of(p1, p2, p3, p4, p5, p6, p7, p8, p9, p10, p11, p12));

        reviewRepository.saveAll(List.of(
                new Review("Sarah Jenkins", "Fashion Stylist", "/img/review-1.jpg", 5,
                        "Fast shipping and the fabric quality genuinely exceeded my expectations. The tailored jacket fits like it was custom made.", true, p1),
                new Review("Daniel Carter", "Product Designer", "/img/review-2.jpg", 5,
                        "Clean storefront, smooth checkout, and the Wireless Studio Buds sound incredible right out of the box.", true, p8),
                new Review("Maya Patel", "Creative Director", "/img/review-3.jpg", 5,
                        "I've ordered gifts for my whole family here. Easy returns and super helpful customer support every single time.", true, p6)
        ));

        accountService.register("Alex", "Morgan", "demo@estore.com", "demo123", "+1 555-0199");
    }

    private Product createProduct(
            String name,
            String slug,
            String description,
            String price,
            String oldPrice,
            String imageUrl,
            int rating,
            int stock,
            boolean featured,
            boolean recent,
            int salesCount,
            String tags,
            Category category,
            Brand brand,
            int daysAgo) {
        Product p = new Product();
        p.setName(name);
        p.setSlug(slug);
        p.setDescription(description);
        p.setPrice(new BigDecimal(price));
        p.setOldPrice(oldPrice != null ? new BigDecimal(oldPrice) : null);
        p.setImageUrl(imageUrl);
        p.setRating(rating);
        p.setStock(stock);
        p.setFeatured(featured);
        p.setRecent(recent);
        p.setSalesCount(salesCount);
        p.setTags(tags);
        p.setCategory(category);
        p.setBrand(brand);
        p.setCreatedAt(LocalDateTime.now().minusDays(daysAgo));
        return p;
    }
}

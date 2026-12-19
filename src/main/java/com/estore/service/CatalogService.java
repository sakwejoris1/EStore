package com.estore.service;

import com.estore.dto.BrandCount;
import com.estore.dto.CategoryCount;
import com.estore.model.Brand;
import com.estore.model.Category;
import com.estore.model.Product;
import com.estore.model.Review;
import com.estore.repository.BrandRepository;
import com.estore.repository.CategoryRepository;
import com.estore.repository.ProductRepository;
import com.estore.repository.ReviewRepository;
import jakarta.persistence.criteria.Predicate;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

@Service
public class CatalogService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final BrandRepository brandRepository;
    private final ReviewRepository reviewRepository;

    public CatalogService(
            ProductRepository productRepository,
            CategoryRepository categoryRepository,
            BrandRepository brandRepository,
            ReviewRepository reviewRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.brandRepository = brandRepository;
        this.reviewRepository = reviewRepository;
    }

    public List<Product> getFeaturedProducts() {
        return productRepository.findByFeaturedTrueOrderByCreatedAtDesc();
    }

    public List<Product> getRecentProducts() {
        return productRepository.findByRecentTrueOrderByCreatedAtDesc();
    }

    public List<Product> getSidebarProducts() {
        return productRepository.findAll(PageRequest.of(0, 4, Sort.by(Sort.Direction.DESC, "salesCount"))).getContent();
    }

    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    public List<CategoryCount> getCategoriesWithCounts() {
        return categoryRepository.findAll().stream()
                .map(c -> new CategoryCount(c, productRepository.countByCategoryId(c.getId())))
                .toList();
    }

    public List<Brand> getAllBrands() {
        return brandRepository.findAll();
    }

    public List<BrandCount> getBrandsWithCounts() {
        return brandRepository.findAll().stream()
                .map(b -> new BrandCount(b, productRepository.countByBrandId(b.getId())))
                .toList();
    }

    public List<String> getAllTags() {
        Set<String> tags = new LinkedHashSet<>();
        for (Product product : productRepository.findAll()) {
            tags.addAll(product.getTagList());
        }
        return new ArrayList<>(tags);
    }

    public List<Review> getFeaturedReviews() {
        return reviewRepository.findByFeaturedTrueOrderByCreatedAtDesc();
    }

    public Optional<Product> findBySlug(String slug) {
        return productRepository.findBySlug(slug);
    }

    public Optional<Product> findById(Long id) {
        return productRepository.findById(id);
    }

    public List<Product> getRelatedProducts(Product product) {
        if (product.getCategory() == null) {
            return List.of();
        }
        return productRepository.findTop4ByCategoryIdAndIdNotOrderBySalesCountDesc(
                product.getCategory().getId(), product.getId());
    }

    public List<Review> getProductReviews(Long productId) {
        return reviewRepository.findByProductIdOrderByCreatedAtDesc(productId);
    }

    public Review addProductReview(Product product, String customerName, String profession, int rating, String comment) {
        int clampedRating = Math.max(1, Math.min(5, rating));
        Review review = new Review(
                customerName.trim(),
                (profession == null || profession.isBlank()) ? "Verified Buyer" : profession.trim(),
                "/img/review-1.jpg",
                clampedRating,
                comment.trim(),
                false,
                product);
        Review saved = reviewRepository.save(review);

        List<Review> allReviews = reviewRepository.findByProductIdOrderByCreatedAtDesc(product.getId());
        if (!allReviews.isEmpty()) {
            double avg = allReviews.stream().mapToInt(Review::getRating).average().orElse(5.0);
            product.setRating((int) Math.round(avg));
            productRepository.save(product);
        }
        return saved;
    }

    public Page<Product> searchProducts(
            String query,
            String categorySlug,
            String brandSlug,
            String tag,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            String sortKey,
            int page,
            int size) {

        Specification<Product> spec = (root, cq, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (query != null && !query.isBlank()) {
                String pattern = "%" + query.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("name")), pattern),
                        cb.like(cb.lower(root.get("description")), pattern),
                        cb.like(cb.lower(root.get("tags")), pattern)));
            }

            if (categorySlug != null && !categorySlug.isBlank()) {
                if ("best-selling".equalsIgnoreCase(categorySlug)) {
                    predicates.add(cb.greaterThan(root.get("salesCount"), 50));
                } else if ("new-arrivals".equalsIgnoreCase(categorySlug)) {
                    predicates.add(cb.isTrue(root.get("recent")));
                } else {
                    predicates.add(cb.equal(root.get("category").get("slug"), categorySlug.trim().toLowerCase()));
                }
            }

            if (brandSlug != null && !brandSlug.isBlank()) {
                predicates.add(cb.equal(root.get("brand").get("slug"), brandSlug.trim().toLowerCase()));
            }

            if (tag != null && !tag.isBlank()) {
                String tagPattern = "%" + tag.trim().toLowerCase() + "%";
                predicates.add(cb.like(cb.lower(root.get("tags")), tagPattern));
            }

            if (minPrice != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("price"), minPrice));
            }

            if (maxPrice != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("price"), maxPrice));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Sort sort = switch (sortKey == null ? "newest" : sortKey.toLowerCase()) {
            case "popular" -> Sort.by(Sort.Direction.DESC, "rating", "salesCount");
            case "sales" -> Sort.by(Sort.Direction.DESC, "salesCount");
            case "price_asc" -> Sort.by(Sort.Direction.ASC, "price");
            case "price_desc" -> Sort.by(Sort.Direction.DESC, "price");
            default -> Sort.by(Sort.Direction.DESC, "createdAt");
        };

        int safePage = Math.max(0, page);
        int safeSize = Math.max(1, Math.min(48, size));
        Pageable pageable = PageRequest.of(safePage, safeSize, sort);
        return productRepository.findAll(spec, pageable);
    }
}

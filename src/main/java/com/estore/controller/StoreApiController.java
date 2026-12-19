package com.estore.controller;

import com.estore.model.Brand;
import com.estore.model.Category;
import com.estore.model.Product;
import com.estore.service.CatalogService;
import com.estore.service.OrderService;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class StoreApiController {

    private final CatalogService catalogService;
    private final OrderService orderService;

    public StoreApiController(CatalogService catalogService, OrderService orderService) {
        this.catalogService = catalogService;
        this.orderService = orderService;
    }

    @GetMapping("/products")
    public Page<Product> products(
            @RequestParam(value = "q", required = false) String query,
            @RequestParam(value = "category", required = false) String category,
            @RequestParam(value = "brand", required = false) String brand,
            @RequestParam(value = "tag", required = false) String tag,
            @RequestParam(value = "minPrice", required = false) BigDecimal minPrice,
            @RequestParam(value = "maxPrice", required = false) BigDecimal maxPrice,
            @RequestParam(value = "sort", defaultValue = "newest") String sort,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "12") int size) {
        return catalogService.searchProducts(query, category, brand, tag, minPrice, maxPrice, sort, page, size);
    }

    @GetMapping("/products/{id}")
    public ResponseEntity<Product> productById(@PathVariable Long id) {
        return catalogService.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/categories")
    public List<Category> categories() {
        return catalogService.getAllCategories();
    }

    @GetMapping("/brands")
    public List<Brand> brands() {
        return catalogService.getAllBrands();
    }

    @GetMapping("/orders/{orderNumber}")
    public ResponseEntity<Map<String, Object>> orderSummary(@PathVariable String orderNumber) {
        return orderService.findByOrderNumber(orderNumber)
                .map(order -> {
                    Map<String, Object> body = new LinkedHashMap<>();
                    body.put("orderNumber", order.getOrderNumber());
                    body.put("status", order.getStatus());
                    body.put("paymentMethod", order.getPaymentMethod().getDisplayName());
                    body.put("subtotal", order.getSubtotal());
                    body.put("discountAmount", order.getDiscountAmount());
                    body.put("shippingCost", order.getShippingCost());
                    body.put("grandTotal", order.getGrandTotal());
                    body.put("createdAt", order.getCreatedAt());
                    body.put("itemCount", order.getItems().size());
                    return ResponseEntity.ok(body);
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}

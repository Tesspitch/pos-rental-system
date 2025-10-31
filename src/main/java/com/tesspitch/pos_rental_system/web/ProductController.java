package com.tesspitch.pos_rental_system.web;

import com.tesspitch.pos_rental_system.model.Product;
import com.tesspitch.pos_rental_system.service.ProductService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.util.List;

@Controller
public class ProductController {
    private final ProductService productService;
    private final com.tesspitch.pos_rental_system.service.CartService cartService;

    public ProductController(ProductService productService, com.tesspitch.pos_rental_system.service.CartService cartService) {
        this.productService = productService;
        this.cartService = cartService;
    }

    @GetMapping("/products")
    public String list(
            @RequestParam(name = "category", required = false) String category,
            @RequestParam(name = "q", required = false) String q,
            @RequestParam(name = "min", required = false) BigDecimal min,
            @RequestParam(name = "max", required = false) BigDecimal max,
            @RequestParam(name = "sort", required = false) String sort,
        Model model, HttpSession session) {

        List<Product> products;
        if (q != null && !q.isBlank()) {
            products = productService.searchByName(q);
        } else if (category != null && !category.isBlank()) {
            products = productService.findByCategory(category);
        } else if (min != null || max != null) {
            products = productService.findByRentPriceRange(min, max);
        } else {
            products = productService.findAll();
        }

        if ("priceAsc".equals(sort)) {
            products.sort((a,b) -> a.getPriceForRent().compareTo(b.getPriceForRent()));
        } else if ("priceDesc".equals(sort)) {
            products.sort((a,b) -> b.getPriceForRent().compareTo(a.getPriceForRent()));
        }
        model.addAttribute("products", products);
        // add current user email if authenticated
        var auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && auth.getName() != null) {
            model.addAttribute("currentUsername", auth.getName());
        }
        // cart count
        int cartCount = 0;
        try {
            cartCount = cartService.getCartSize(session);
        } catch (Exception ignored) {}
        model.addAttribute("cartCount", cartCount);
        model.addAttribute("categories", productService.findAllCategories());
        model.addAttribute("selectedCategory", category);
        model.addAttribute("q", q);
        model.addAttribute("min", min);
        model.addAttribute("max", max);
        model.addAttribute("sort", sort);
        return "products";
    }
}

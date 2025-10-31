package com.tesspitch.pos_rental_system.web;

import com.tesspitch.pos_rental_system.service.CartService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class CartRestController {

    private final CartService cartService;
    private final com.tesspitch.pos_rental_system.service.PricingService pricingService;

    public CartRestController(CartService cartService, com.tesspitch.pos_rental_system.service.PricingService pricingService) {
        this.cartService = cartService;
        this.pricingService = pricingService;
    }

    @PostMapping("/api/cart/add")
    public ResponseEntity<?> addToCart(HttpSession session,
                                       @RequestParam String sku,
                                       @RequestParam(defaultValue = "1") int qty) {
        // default to purchase (rental handled at checkout)
        cartService.addToCart(session, sku, qty, false);
        int cartSize = cartService.getCartSize(session);
        return ResponseEntity.ok(Map.of("ok", true, "sku", sku, "qty", qty, "cartCount", cartSize));
    }

    @GetMapping("/api/promo")
    public ResponseEntity<?> getPromo(@RequestParam String code) {
        var promo = pricingService.findPromotionByCode(code);
        if (promo == null) return ResponseEntity.ok(Map.of("discountPercent", 0));
        return ResponseEntity.ok(Map.of("discountPercent", promo.getDiscountPercent()));
    }
}

package com.tesspitch.pos_rental_system.web;

import com.tesspitch.pos_rental_system.cart.Cart;
import com.tesspitch.pos_rental_system.service.CartService;
import com.tesspitch.pos_rental_system.service.PricingService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpSession;

@Controller
public class CartController {
    private final CartService cartService;
    private final PricingService pricingService;

    public CartController(CartService cartService, PricingService pricingService) {
        this.cartService = cartService;
        this.pricingService = pricingService;
    }

    @GetMapping("/cart")
    public String viewCart(HttpSession session, Model model) {
        Cart cart = cartService.getCart(session);
        model.addAttribute("cart", cart);
        return "cart";
    }

    @PostMapping("/cart/add")
    public String addToCart(HttpSession session,
                            @RequestParam String sku,
                            @RequestParam(defaultValue = "1") int qty,
                            @RequestParam(defaultValue = "false") boolean rental) {
        cartService.addToCart(session, sku, qty, rental);
        return "redirect:/cart";
    }

    @PostMapping("/cart/remove")
    public String removeFromCart(HttpSession session, @RequestParam String sku, @RequestParam(defaultValue = "false") boolean rental) {
        cartService.removeFromCart(session, sku, rental);
        return "redirect:/cart";
    }

    @PostMapping("/cart/update")
    public String updateQuantity(HttpSession session,
                                 @RequestParam String sku,
                                 @RequestParam(defaultValue = "1") int qty,
                                 @RequestParam(defaultValue = "false") boolean rental) {
        cartService.updateQuantity(session, sku, qty, rental);
        return "redirect:/cart";
    }
}

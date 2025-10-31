package com.tesspitch.pos_rental_system.service;

import com.tesspitch.pos_rental_system.cart.Cart;
import com.tesspitch.pos_rental_system.cart.CartItem;
import com.tesspitch.pos_rental_system.model.Product;
import com.tesspitch.pos_rental_system.repository.ProductRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;

@Service
public class CartService {
    public static final String SESSION_CART = "CART";

    private final ProductRepository productRepository;

    public CartService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public Cart getCart(HttpSession session) {
        Cart cart = (Cart) session.getAttribute(SESSION_CART);
        if (cart == null) { cart = new Cart(); session.setAttribute(SESSION_CART, cart); }
        return cart;
    }

    public void addToCart(HttpSession session, String sku, int quantity, boolean rental) {
        Product p = productRepository.findBySku(sku);
        if (p == null) return;
        Cart cart = getCart(session);
        CartItem it = new CartItem(p.getSku(), p.getName(), p.getPriceForRent() != null ? p.getPriceForRent().doubleValue() : 0.0, quantity, rental);
        // populate both rent/purchase price and deposit so checkout can switch dynamically
        if (p.getPriceForPurchase() != null) it.setPriceForPurchase(p.getPriceForPurchase().doubleValue());
        if (p.getPriceForRent() != null) it.setPriceForRent(p.getPriceForRent().doubleValue());
        if (p.getDeposit() != null) it.setDeposit(p.getDeposit().doubleValue());
        // unitPrice should reflect current selection; default to purchase price when not rental
        if (!rental && p.getPriceForPurchase() != null) it.setUnitPrice(p.getPriceForPurchase().doubleValue());
        cart.addItem(it);
    }

    public void removeFromCart(HttpSession session, String sku, boolean rental) {
        Cart cart = getCart(session);
        cart.removeItem(sku, rental);
    }

    public void updateQuantity(HttpSession session, String sku, int quantity, boolean rental) {
        Cart cart = getCart(session);
        if (quantity <= 0) {
            cart.removeItem(sku, rental);
            return;
        }
        for (CartItem it : cart.getItems()) {
            if (it.getSku().equals(sku) && it.isRental() == rental) {
                it.setQuantity(quantity);
                return;
            }
        }
        // if not found, add as new item
        addToCart(session, sku, quantity, rental);
    }

    public void clearCart(HttpSession session) {
        Cart cart = getCart(session);
        cart.clear();
    }

    public int getCartSize(HttpSession session) {
        Cart cart = getCart(session);
        return cart.getItems().stream().mapToInt(i -> i.getQuantity()).sum();
    }
}

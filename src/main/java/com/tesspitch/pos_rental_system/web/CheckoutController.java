package com.tesspitch.pos_rental_system.web;

import com.tesspitch.pos_rental_system.cart.Cart;
import com.tesspitch.pos_rental_system.model.Order;
import com.tesspitch.pos_rental_system.model.OrderItem;
import com.tesspitch.pos_rental_system.model.User;
import com.tesspitch.pos_rental_system.service.CartService;
import com.tesspitch.pos_rental_system.service.OrderService;
import com.tesspitch.pos_rental_system.service.PricingService;
import com.tesspitch.pos_rental_system.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;
import java.time.LocalDate;
import java.util.Map;

@Controller
public class CheckoutController {
    private final CartService cartService;
    private final PricingService pricingService;
    private final OrderService orderService;
    private final UserService userService;

    public CheckoutController(CartService cartService, PricingService pricingService, OrderService orderService, UserService userService) {
        this.cartService = cartService;
        this.pricingService = pricingService;
        this.orderService = orderService;
        this.userService = userService;
    }

    @GetMapping("/checkout")
    public String checkoutForm(HttpSession session, Model model, Principal principal) {
        Cart cart = cartService.getCart(session);
        model.addAttribute("cart", cart);
        model.addAttribute("rentalOptions", new int[]{1,3,6,12});
        model.addAttribute("defaultRentalMonths", 1);
        if (principal != null) {
            userService.findByEmail(principal.getName()).ifPresent(u -> model.addAttribute("currentUser", u));
        }
        return "checkout";
    }

    @PostMapping("/api/price")
    public Map<String,Object> calcPrice(HttpSession session, @RequestParam(defaultValue = "1") int rentalMonths, @RequestParam(required = false) String promoCode) {
        Cart cart = cartService.getCart(session);
        return pricingService.calculateTotals(cart, rentalMonths, promoCode);
    }

    @PostMapping("/checkout/pay")
    public String pay(HttpSession session, Principal principal,
                      @RequestParam String paymentMethod,
                      @RequestParam(defaultValue = "1") int rentalMonths,
                      @RequestParam(required = false) String promoCode) {
        Cart cart = cartService.getCart(session);

        User user = null;
        if (principal != null) user = userService.findByEmail(principal.getName()).orElse(null);

        Order order = orderService.createOrderFromCart(cart, user, rentalMonths, promoCode);

        // For now assume payment succeeded synchronously (cash/transfer)
        orderService.markPaid(order.getId());

        // clear cart
        cartService.clearCart(session);

        return "redirect:/order/" + order.getId() + "/confirmation";
    }

    @PostMapping("/checkout/confirm")
    public String confirm(HttpSession session, Principal principal,
                          @RequestParam String paymentMethod,
                          @RequestParam(required = false) String promoCode,
                          jakarta.servlet.http.HttpServletRequest request) {
        Cart cart = cartService.getCart(session);

        User user = null;
        if (principal != null) user = userService.findByEmail(principal.getName()).orElse(null);

        // Build Order and OrderItems based on cart and per-item params submitted in form
        com.tesspitch.pos_rental_system.model.Order order = new com.tesspitch.pos_rental_system.model.Order();
        order.setCustomer(user);

        java.math.BigDecimal subTotal = java.math.BigDecimal.ZERO;
        java.math.BigDecimal rentalDiscount = java.math.BigDecimal.ZERO;
        java.math.BigDecimal promoDiscount = java.math.BigDecimal.ZERO;
        java.math.BigDecimal deposit = java.math.BigDecimal.ZERO;

        for (var it : cart.getItems()) {
            String sku = it.getSku();
            // support both the newer select name 'rentbuy_{sku}' (values BUY/RENT)
            // and the older checkbox-style 'rental_{sku}' (true/on)
            String rentBuyStr = request.getParameter("rentbuy_" + sku);
            String rentalStr = request.getParameter("rental_" + sku);
            boolean isRental = false;
            if (rentBuyStr != null) {
                isRental = "RENT".equalsIgnoreCase(rentBuyStr);
            } else if (rentalStr != null) {
                isRental = "true".equalsIgnoreCase(rentalStr) || "on".equalsIgnoreCase(rentalStr);
            }
            String monthsStr = request.getParameter("months_" + sku);
            int months = 0;
            if (monthsStr != null && !monthsStr.isBlank()) {
                try { months = Integer.parseInt(monthsStr); } catch (Exception ignored) {}
            }
            // ensure a sensible default for rentals
            if (isRental && months <= 0) {
                months = 1;
            }
            String startStr = request.getParameter("start_" + sku);
            LocalDate start = null;
            if (startStr != null && !startStr.isBlank()) {
                start = LocalDate.parse(startStr);
            } else {
                start = LocalDate.now();
            }

            com.tesspitch.pos_rental_system.model.OrderItem oi = new com.tesspitch.pos_rental_system.model.OrderItem();
            com.tesspitch.pos_rental_system.model.Product prod = orderService.findProductBySku(sku);
            oi.setProduct(prod);
            // allow overriding quantity from checkout inputs (quantity_{sku}) for purchases
            String qtyStr = request.getParameter("quantity_" + sku);
            int qty = it.getQuantity();
            if (qtyStr != null && !qtyStr.isBlank()) {
                try { qty = Integer.parseInt(qtyStr); } catch (Exception ignored) {}
            }
            oi.setQuantity(qty);
            java.math.BigDecimal unitPrice = isRental ? prod.getPriceForRent() : prod.getPriceForPurchase();
            oi.setPrice(unitPrice);
            oi.setRental(isRental);
            oi.setRentalMonths(months);
            if (isRental && months > 0) {
                oi.setRentalStart(start);
                oi.setRentalEnd(start.plusMonths(months));
                // calculate rental discount for this line
                java.math.BigDecimal line = unitPrice.multiply(java.math.BigDecimal.valueOf(qty));
                java.math.BigDecimal pct = java.math.BigDecimal.ZERO;
                if (months == 3) pct = java.math.BigDecimal.valueOf(0.03);
                else if (months == 6) pct = java.math.BigDecimal.valueOf(0.05);
                else if (months == 12) pct = java.math.BigDecimal.valueOf(0.10);
                rentalDiscount = rentalDiscount.add(line.multiply(pct));
                // deposit 10% per item
                deposit = deposit.add(unitPrice.multiply(java.math.BigDecimal.valueOf(0.10)).multiply(java.math.BigDecimal.valueOf(qty)));
            }

            order.getItems().add(oi);
            subTotal = subTotal.add(unitPrice.multiply(java.math.BigDecimal.valueOf(qty)));
        }

        // promo
        com.tesspitch.pos_rental_system.model.Promotion promo = pricingService.findPromotionByCode(promoCode);
        if (promo != null && promo.isActive() && promo.getDiscountPercent() != null) {
            promoDiscount = subTotal.multiply(promo.getDiscountPercent());
        }

        java.math.BigDecimal taxable = subTotal.subtract(rentalDiscount).subtract(promoDiscount);
        java.math.BigDecimal tax = taxable.multiply(java.math.BigDecimal.valueOf(0.07));
        java.math.BigDecimal total = taxable.add(tax).add(deposit);

        order.setSubTotal(subTotal);
        order.setDiscount(rentalDiscount.add(promoDiscount));
        order.setTax(tax);
        order.setDeposit(deposit);
        order.setTotal(total);
        order.setStatus(com.tesspitch.pos_rental_system.model.OrderStatus.PAID);

        // set order-level rental flags so they are persisted in orders table
        int rentedCount = 0;
        int maxMonths = 0;
        for (com.tesspitch.pos_rental_system.model.OrderItem oi : order.getItems()) {
            if (oi.isRental()) {
                rentedCount++;
                if (oi.getRentalMonths() != null && oi.getRentalMonths() > maxMonths) maxMonths = oi.getRentalMonths();
            }
        }
        order.setRental(rentedCount > 0);
        order.setRentalMonths(maxMonths);

    // capture shipping/contact fields from the form (if provided)
    String shippingName = request.getParameter("shippingName");
    String shippingPhone = request.getParameter("shippingPhone");
    String shippingStreet = request.getParameter("shippingStreet");
    String shippingSubdistrict = request.getParameter("shippingSubdistrict");
    String shippingDistrict = request.getParameter("shippingDistrict");
    String shippingProvince = request.getParameter("shippingProvince");
    String shippingPostalCode = request.getParameter("shippingPostalCode");

    if (shippingName != null) order.setShippingName(shippingName);
    if (shippingPhone != null) order.setShippingPhone(shippingPhone);
    if (shippingStreet != null) order.setShippingStreet(shippingStreet);
    if (shippingSubdistrict != null) order.setShippingSubdistrict(shippingSubdistrict);
    if (shippingDistrict != null) order.setShippingDistrict(shippingDistrict);
    if (shippingProvince != null) order.setShippingProvince(shippingProvince);
    if (shippingPostalCode != null) order.setShippingPostalCode(shippingPostalCode);

        com.tesspitch.pos_rental_system.model.Order saved = orderService.save(order);

        // clear cart
        cartService.clearCart(session);

    // After confirm, return to home page. User can view their orders via My Orders button.
    return "redirect:/";
    }
}

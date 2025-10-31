package com.tesspitch.pos_rental_system.service;

import com.tesspitch.pos_rental_system.cart.Cart;
import com.tesspitch.pos_rental_system.cart.CartItem;
import com.tesspitch.pos_rental_system.model.Promotion;
import com.tesspitch.pos_rental_system.repository.PromotionRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;
import java.util.HashMap;

@Service
public class PricingService {
    private final PromotionRepository promotionRepository;

    public PricingService(PromotionRepository promotionRepository) {
        this.promotionRepository = promotionRepository;
    }

    // rentalMonths: 1,3,6,12
    public Map<String, Object> calculateTotals(Cart cart, int rentalMonths, String promoCode) {
        BigDecimal subTotal = BigDecimal.ZERO;
        BigDecimal deposit = BigDecimal.ZERO;
        for (CartItem it : cart.getItems()) {
            BigDecimal price = BigDecimal.valueOf(it.getUnitPrice());
            BigDecimal line = price.multiply(BigDecimal.valueOf(it.getQuantity()));
            subTotal = subTotal.add(line);
            if (it.isRental()) {
                // assume deposit is 10% of unitPrice (or could use product.deposit if available)
                BigDecimal dep = price.multiply(BigDecimal.valueOf(0.10)).multiply(BigDecimal.valueOf(it.getQuantity()));
                deposit = deposit.add(dep);
            }
        }

        // rental duration discount
        BigDecimal rentalDiscountPercent = BigDecimal.ZERO;
        if (rentalMonths == 3) rentalDiscountPercent = BigDecimal.valueOf(0.03);
        else if (rentalMonths == 6) rentalDiscountPercent = BigDecimal.valueOf(0.05);
        else if (rentalMonths == 12) rentalDiscountPercent = BigDecimal.valueOf(0.10);

        BigDecimal rentalDiscount = subTotal.multiply(rentalDiscountPercent);

        // promo code
        BigDecimal promoDiscount = BigDecimal.ZERO;
        if (promoCode != null && !promoCode.isBlank()) {
            Promotion promo = promotionRepository.findByCode(promoCode);
            if (promo != null && promo.isActive() && promo.getDiscountPercent() != null) {
                promoDiscount = subTotal.multiply(promo.getDiscountPercent());
            }
        }

        // tax: assume 7%
        BigDecimal taxable = subTotal.subtract(rentalDiscount).subtract(promoDiscount);
        BigDecimal tax = taxable.multiply(BigDecimal.valueOf(0.07));

        BigDecimal total = taxable.add(tax).add(deposit);

        Map<String,Object> result = new HashMap<>();
        result.put("subTotal", subTotal.setScale(2, RoundingMode.HALF_UP));
        result.put("rentalDiscount", rentalDiscount.setScale(2, RoundingMode.HALF_UP));
        result.put("promoDiscount", promoDiscount.setScale(2, RoundingMode.HALF_UP));
        result.put("tax", tax.setScale(2, RoundingMode.HALF_UP));
        result.put("deposit", deposit.setScale(2, RoundingMode.HALF_UP));
        result.put("total", total.setScale(2, RoundingMode.HALF_UP));
        return result;
    }

    public com.tesspitch.pos_rental_system.model.Promotion findPromotionByCode(String code) {
        if (code == null || code.isBlank()) return null;
        return promotionRepository.findByCode(code);
    }
}

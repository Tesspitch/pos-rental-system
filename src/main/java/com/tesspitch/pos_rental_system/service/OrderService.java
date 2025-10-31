package com.tesspitch.pos_rental_system.service;

import com.tesspitch.pos_rental_system.cart.Cart;
import com.tesspitch.pos_rental_system.model.Order;
import com.tesspitch.pos_rental_system.model.OrderItem;
import com.tesspitch.pos_rental_system.model.Product;
import com.tesspitch.pos_rental_system.model.User;
import com.tesspitch.pos_rental_system.repository.OrderRepository;
import com.tesspitch.pos_rental_system.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.stream.Collectors;

@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    public OrderService(OrderRepository orderRepository, ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
    }

    public Order createOrderFromCart(Cart cart, User user, int rentalMonths, String promoCode) {
        Order order = new Order();
        order.setCustomer(user);
        order.setRental(rentalMonths > 0);
        order.setRentalMonths(rentalMonths);

        for (var it : cart.getItems()) {
            Product p = productRepository.findBySku(it.getSku());
            OrderItem oi = new OrderItem();
            oi.setProduct(p);
            oi.setQuantity(it.getQuantity());
            oi.setPrice(BigDecimal.valueOf(it.getUnitPrice()));
            // preserve rental flag and months per item
            oi.setRental(it.isRental());
            if (it.isRental()) {
                // if rentalMonths was not provided or invalid (<=0), default to 1 month
                oi.setRentalMonths(rentalMonths > 0 ? rentalMonths : 1);
            }
            order.getItems().add(oi);
        }

        // basic subtotal
        BigDecimal sub = order.getItems().stream().map(i -> i.getPrice().multiply(BigDecimal.valueOf(i.getQuantity()))).reduce(BigDecimal.ZERO, BigDecimal::add);
        order.setSubTotal(sub);

        // discounts/tax/deposit will be computed by PricingService in controller flow; store zeros here for now
        order.setDiscount(BigDecimal.ZERO);
        order.setTax(BigDecimal.ZERO);
        order.setDeposit(BigDecimal.ZERO);
        order.setTotal(sub);

        order.setStatus(com.tesspitch.pos_rental_system.model.OrderStatus.PENDING);
        return orderRepository.save(order);
    }

    public Order save(Order order) {
        // persist order
        Order saved = orderRepository.save(order);

        // decrement stock for purchased items (not rentals)
        try {
            for (OrderItem it : saved.getItems()) {
                if (it.isRental()) continue;
                Product p = it.getProduct();
                if (p == null) continue;
                Integer stock = p.getStock();
                if (stock == null) stock = 0;
                int newStock = Math.max(0, stock - (it.getQuantity() != null ? it.getQuantity() : 0));
                if (newStock != stock) {
                    p.setStock(newStock);
                    productRepository.save(p);
                }
            }
        } catch (Exception ex) {
            // best-effort: log and continue
            org.slf4j.LoggerFactory.getLogger(OrderService.class).warn("Failed to decrement stock after saving order {}: {}", saved.getId(), ex.getMessage());
        }

        return saved;
    }

    public com.tesspitch.pos_rental_system.model.Product findProductBySku(String sku) {
        return productRepository.findBySku(sku);
    }

    public void markPaid(Long orderId) {
        var o = orderRepository.findById(orderId).orElseThrow();
        o.setStatus(com.tesspitch.pos_rental_system.model.OrderStatus.PAID);
        orderRepository.save(o);
    }
}

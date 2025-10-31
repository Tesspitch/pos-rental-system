package com.tesspitch.pos_rental_system.web;

import com.tesspitch.pos_rental_system.model.Product;
import com.tesspitch.pos_rental_system.repository.ProductRepository;
import com.tesspitch.pos_rental_system.repository.RentalBookingRepository;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@RestController
public class AvailabilityController {

    private final ProductRepository productRepository;
    private final RentalBookingRepository rentalBookingRepository;

    public AvailabilityController(ProductRepository productRepository, RentalBookingRepository rentalBookingRepository) {
        this.productRepository = productRepository;
        this.rentalBookingRepository = rentalBookingRepository;
    }

    @GetMapping("/api/availability")
    public ResponseEntity<?> checkAvailability(@RequestParam("sku") String sku,
                                               @RequestParam("start") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
                                               @RequestParam("end") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end,
                                               @RequestParam(name = "quantity", required = false, defaultValue = "1") Integer quantity) {

        Product product = productRepository.findBySku(sku);
        if (product == null) {
            return ResponseEntity.badRequest().body(Map.of("error","Unknown product sku"));
        }

        Integer booked = rentalBookingRepository.sumBookedQuantityForPeriod(product.getId(), start, end);
        if (booked == null) booked = 0;

        int available = product.getStock() - booked;
        boolean ok = available >= quantity;

        Map<String,Object> resp = new HashMap<>();
        resp.put("sku", sku);
        resp.put("available", ok);
        resp.put("availableQuantity", Math.max(0, available));
        resp.put("requested", quantity);
        return ResponseEntity.ok(resp);
    }
}

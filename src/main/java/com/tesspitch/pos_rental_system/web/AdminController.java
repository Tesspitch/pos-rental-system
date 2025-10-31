package com.tesspitch.pos_rental_system.web;

import com.tesspitch.pos_rental_system.repository.OrderRepository;
import com.tesspitch.pos_rental_system.repository.ProductRepository;
import com.tesspitch.pos_rental_system.repository.PromotionRepository;
import com.tesspitch.pos_rental_system.repository.CustomerReportRepository;
import com.tesspitch.pos_rental_system.repository.DispatchRecordRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.math.BigDecimal;

@Controller
public class AdminController {
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final PromotionRepository promotionRepository;
    private final CustomerReportRepository reportRepository;
    private final DispatchRecordRepository dispatchRepository;

    public AdminController(ProductRepository productRepository, OrderRepository orderRepository, PromotionRepository promotionRepository, CustomerReportRepository reportRepository, DispatchRecordRepository dispatchRepository) {
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.promotionRepository = promotionRepository;
        this.reportRepository = reportRepository;
        this.dispatchRepository = dispatchRepository;
    }

    @GetMapping("/admin/dashboard")
    public String dashboard(Model model) {
        long products = productRepository.count();
        long orders = orderRepository.count();
        long promotions = promotionRepository.count();
        long reports = reportRepository.count();
        long dispatches = dispatchRepository.count();

        BigDecimal revenue = orderRepository.findAll().stream().map(o -> o.getTotal() == null ? BigDecimal.ZERO : o.getTotal()).reduce(BigDecimal.ZERO, BigDecimal::add);

        model.addAttribute("productCount", products);
        model.addAttribute("orderCount", orders);
        model.addAttribute("promotionCount", promotions);
        model.addAttribute("reportCount", reports);
        model.addAttribute("dispatchCount", dispatches);
        model.addAttribute("revenue", revenue);

        return "admin/dashboard";
    }
}

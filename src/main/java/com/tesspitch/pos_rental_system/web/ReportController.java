package com.tesspitch.pos_rental_system.web;

import com.tesspitch.pos_rental_system.model.Order;
import com.tesspitch.pos_rental_system.model.OrderReport;
import com.tesspitch.pos_rental_system.repository.OrderRepository;
import com.tesspitch.pos_rental_system.repository.OrderReportRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.servlet.http.HttpServletRequest;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/order")
public class ReportController {

    private final OrderRepository orderRepository;
    private final OrderReportRepository reportRepository;

    public ReportController(OrderRepository orderRepository, OrderReportRepository reportRepository) {
        this.orderRepository = orderRepository;
        this.reportRepository = reportRepository;
    }

    @GetMapping("/report")
    public String showReportForm(@RequestParam(required = false) Long orderId, Model model, HttpServletRequest req) {
        List<Order> orders = orderRepository.findAll();
        model.addAttribute("orders", orders);
        model.addAttribute("selectedOrderId", orderId);
        return "report_order";
    }

    @PostMapping("/report")
    public String submitReport(@RequestParam Long orderId,
                               @RequestParam(required = false) String details,
                               @RequestParam(required = false) MultipartFile image,
                               HttpServletRequest req,
                               Model model) throws IOException {
        Optional<Order> o = orderRepository.findById(orderId);
        if (o.isEmpty()) {
            model.addAttribute("error","Order not found");
            return "report_order";
        }
        // validate required fields
        if (details == null || details.isBlank()) {
            model.addAttribute("error","Please enter details about the problem (required)");
            // repopulate orders for the form
            List<Order> orders = orderRepository.findAll();
            model.addAttribute("orders", orders);
            model.addAttribute("selectedOrderId", orderId);
            return "report_order";
        }

        OrderReport r = new OrderReport();
        r.setOrder(o.get());
        r.setDetails(details.trim());
        String reporter = null;
        try { reporter = req.getUserPrincipal() != null ? req.getUserPrincipal().getName() : null; } catch(Exception e){ reporter = null; }
        r.setReporterEmail(reporter);

        if (image != null && !image.isEmpty()) {
            Path uploadDir = Path.of(System.getProperty("user.dir"), "uploads");
            Files.createDirectories(uploadDir);
            String fname = System.currentTimeMillis() + "_" + image.getOriginalFilename().replaceAll("[^a-zA-Z0-9._-]","_");
            Path target = uploadDir.resolve(fname);
            try (var in = image.getInputStream()) {
                Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
            }
            r.setImagePath("/uploads/" + fname);
        }

        reportRepository.save(r);

        // redirect back to My Orders (or order details)
        return "redirect:/my_orders";
    }
}

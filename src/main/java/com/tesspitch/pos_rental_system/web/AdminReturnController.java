package com.tesspitch.pos_rental_system.web;

import com.tesspitch.pos_rental_system.model.OrderReturn;
import com.tesspitch.pos_rental_system.repository.OrderReturnRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.List;

@Controller
public class AdminReturnController {
    private final OrderReturnRepository orderReturnRepository;

    public AdminReturnController(OrderReturnRepository orderReturnRepository) {
        this.orderReturnRepository = orderReturnRepository;
    }

    @GetMapping("/admin/returns")
    public String list(Model model) {
        List<OrderReturn> items = orderReturnRepository.findAll();
        model.addAttribute("returns", items);
        return "admin/returns";
    }

    @PostMapping("/admin/returns/{id}/receive")
    public String markReceived(@PathVariable Long id) {
        OrderReturn r = orderReturnRepository.findById(id).orElse(null);
        if (r != null) {
            r.setStatus(OrderReturn.Status.RECEIVED);
            orderReturnRepository.save(r);
        }
        return "redirect:/admin/returns";
    }
}

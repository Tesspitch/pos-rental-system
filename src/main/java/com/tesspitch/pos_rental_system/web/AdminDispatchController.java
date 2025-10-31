package com.tesspitch.pos_rental_system.web;

import com.tesspitch.pos_rental_system.model.DispatchReturn;
import com.tesspitch.pos_rental_system.repository.DispatchReturnRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.List;

@Controller
public class AdminDispatchController {
    private final DispatchReturnRepository dispatchReturnRepository;

    public AdminDispatchController(DispatchReturnRepository dispatchReturnRepository) {
        this.dispatchReturnRepository = dispatchReturnRepository;
    }

    @GetMapping("/admin/dispatch")
    public String list(Model model) {
        List<DispatchReturn> items = dispatchReturnRepository.findAll();
        model.addAttribute("dispatches", items);
        return "admin/dispatch";
    }

    @PostMapping("/admin/dispatch/{id}/dispatch")
    public String markDispatched(@PathVariable Long id) {
        DispatchReturn d = dispatchReturnRepository.findById(id).orElse(null);
        if (d != null) {
            d.setStatus(DispatchReturn.Status.DISPATCHED);
            dispatchReturnRepository.save(d);
        }
        return "redirect:/admin/dispatch";
    }
}


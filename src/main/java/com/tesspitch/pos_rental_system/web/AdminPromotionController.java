package com.tesspitch.pos_rental_system.web;

import com.tesspitch.pos_rental_system.model.Promotion;
import com.tesspitch.pos_rental_system.repository.PromotionRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class AdminPromotionController {
    private final PromotionRepository promotionRepository;

    public AdminPromotionController(PromotionRepository promotionRepository) {
        this.promotionRepository = promotionRepository;
    }

    @GetMapping("/admin/promotions")
    public String list(Model model) {
        List<Promotion> promos = promotionRepository.findAll();
        model.addAttribute("promotions", promos);
        return "admin/promotions";
    }

    @GetMapping("/admin/promotions/new")
    public String createForm(Model model) {
        model.addAttribute("promotion", new Promotion());
        return "admin/promotion_form";
    }

    @PostMapping("/admin/promotions/save")
    public String save(@ModelAttribute Promotion promotion) {
        promotionRepository.save(promotion);
        return "redirect:/admin/promotions";
    }

    @GetMapping("/admin/promotions/edit/{id}")
    public String edit(@PathVariable Long id, Model model) {
        promotionRepository.findById(id).ifPresent(p -> model.addAttribute("promotion", p));
        return "admin/promotion_form";
    }

    @PostMapping("/admin/promotions/{id}/delete")
    public String delete(@PathVariable Long id) {
        promotionRepository.deleteById(id);
        return "redirect:/admin/promotions";
    }
}

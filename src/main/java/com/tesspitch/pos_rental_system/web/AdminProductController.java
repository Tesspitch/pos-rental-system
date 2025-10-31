package com.tesspitch.pos_rental_system.web;

import com.tesspitch.pos_rental_system.model.Product;
import com.tesspitch.pos_rental_system.repository.ProductRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@Controller
public class AdminProductController {
    private final ProductRepository productRepository;

    public AdminProductController(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @GetMapping("/admin/products")
    public String list(Model model) {
        List<Product> products = productRepository.findAll();
        model.addAttribute("products", products);
        return "admin/products";
    }

    @GetMapping("/admin/products/{id}")
    public String details(@PathVariable Long id, Model model) {
        Product p = productRepository.findById(id).orElse(null);
        model.addAttribute("product", p);
        return "admin/product_details";
    }

    @GetMapping("/admin/products/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Product p = productRepository.findById(id).orElse(null);
        model.addAttribute("product", p);
        return "admin/product_edit";
    }

    @org.springframework.web.bind.annotation.PostMapping("/admin/products/{id}/edit")
    public String saveEdit(@PathVariable Long id, @org.springframework.web.bind.annotation.ModelAttribute Product productForm) {
        Product p = productRepository.findById(id).orElse(null);
        if (p == null) return "redirect:/admin/products";
        // update allowed fields
        p.setName(productForm.getName());
        p.setPriceForRent(productForm.getPriceForRent());
        p.setPriceForPurchase(productForm.getPriceForPurchase());
        p.setDeposit(productForm.getDeposit());
        p.setCategory(productForm.getCategory());
        p.setDescription(productForm.getDescription());
        p.setStock(productForm.getStock());
        productRepository.save(p);
        return "redirect:/admin/products/" + id;
    }
}

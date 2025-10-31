package com.tesspitch.pos_rental_system.web;

import com.tesspitch.pos_rental_system.service.ProductService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {
    private final ProductService productService;
    private final com.tesspitch.pos_rental_system.service.UserService userService;

    public HomeController(ProductService productService, com.tesspitch.pos_rental_system.service.UserService userService) {
        this.productService = productService;
        this.userService = userService;
    }

    @GetMapping({"/","/index"})
    public String index(Model model, java.security.Principal principal){
        model.addAttribute("products", productService.findAll());
        if (principal != null) {
            userService.findByEmail(principal.getName()).ifPresent(u -> model.addAttribute("currentUser", u));
        }
        return "index";
    }
}

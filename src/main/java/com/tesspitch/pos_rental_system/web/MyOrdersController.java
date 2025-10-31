package com.tesspitch.pos_rental_system.web;

import com.tesspitch.pos_rental_system.model.Order;
import com.tesspitch.pos_rental_system.repository.OrderRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;
import java.util.List;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;
import com.tesspitch.pos_rental_system.repository.DispatchReturnRepository;

@Controller
public class MyOrdersController {
    private final OrderRepository orderRepository;
    private final DispatchReturnRepository dispatchReturnRepository;

    public MyOrdersController(OrderRepository orderRepository, DispatchReturnRepository dispatchReturnRepository) {
        this.orderRepository = orderRepository;
        this.dispatchReturnRepository = dispatchReturnRepository;
    }

    @GetMapping({"/me/orders", "/my_orders"})
    public String myOrders(Model model, Principal principal) {
        if (principal == null) return "redirect:/login";
        String email = principal.getName();
        List<Order> orders = orderRepository.findByCustomerEmailOrderByCreatedAtDesc(email);
        // compute dispatch return info per order so the UI can disable duplicate returns or show status
        java.util.Map<Long, String> returnStatuses = new java.util.HashMap<>();
        java.util.Set<Long> returnedOrderIds = new java.util.HashSet<>();
        for (Order o : orders) {
            if (o != null && o.getId() != null) {
                java.util.List<com.tesspitch.pos_rental_system.model.DispatchReturn> drList = dispatchReturnRepository.findByOrderId(o.getId());
                if (drList != null && !drList.isEmpty()) {
                    returnedOrderIds.add(o.getId());
                    // choose the most recent dispatch return by createdAt
                    com.tesspitch.pos_rental_system.model.DispatchReturn latest = drList.stream()
                            .max(java.util.Comparator.comparing(dr -> dr.getCreatedAt() == null ? java.time.LocalDateTime.MIN : dr.getCreatedAt()))
                            .orElse(drList.get(0));
                    returnStatuses.put(o.getId(), latest.getStatus() == null ? null : latest.getStatus().name());
                }
            }
        }
        model.addAttribute("orders", orders);
        model.addAttribute("returnedOrders", returnedOrderIds);
        model.addAttribute("returnStatuses", returnStatuses);
        return "my_orders";
    }

    @GetMapping("/me/orders/{id}/return")
    public String confirmReturn(@PathVariable Long id, Model model, Principal principal) {
        if (principal == null) return "redirect:/login";
        Order o = orderRepository.findById(id).orElse(null);
        if (o == null) return "redirect:/me/orders";
        model.addAttribute("order", o);
        return "return_confirm";
    }

    @PostMapping("/me/orders/{id}/return/confirm")
    public String confirmReturnSave(@PathVariable Long id, Principal principal, @RequestParam(required = false) String notes) {
        if (principal == null) return "redirect:/login";
        Order o = orderRepository.findById(id).orElse(null);
        if (o == null) return "redirect:/me/orders";
        // If a dispatch return already exists for this order, don't create a duplicate
        if (dispatchReturnRepository.existsByOrderId(o.getId())) {
            return "redirect:/me/orders";
        }

        // create dispatch return record
        com.tesspitch.pos_rental_system.model.DispatchReturn dr = new com.tesspitch.pos_rental_system.model.DispatchReturn();
        dr.setOrder(o);
        dr.setRequestedBy(principal.getName());
        dr.setNotes(notes);
        dr.setStatus(com.tesspitch.pos_rental_system.model.DispatchReturn.Status.PENDING);
        // save via repository
        // obtain bean via field injected repository
        // we need DispatchReturnRepository; add as field
        dispatchReturnRepository.save(dr);
        return "redirect:/me/orders";
    }
}

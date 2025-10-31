package com.tesspitch.pos_rental_system.web;

import com.tesspitch.pos_rental_system.model.Order;
import com.tesspitch.pos_rental_system.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseBody;

import com.tesspitch.pos_rental_system.service.PdfService;

import jakarta.servlet.http.HttpServletResponse;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.HashMap;
import java.util.Map;

@Controller
public class OrderController {
    private final OrderRepository orderRepository;
    private final PdfService pdfService;
    private static final Logger logger = LoggerFactory.getLogger(OrderController.class);

    public OrderController(OrderRepository orderRepository, PdfService pdfService) {
        this.orderRepository = orderRepository;
        this.pdfService = pdfService;
    }

    @GetMapping(value = "/order/{id}/receipt.debug", produces = "text/html; charset=UTF-8")
    public @ResponseBody String debugReceiptHtml(@PathVariable Long id) {
        Order o = orderRepository.findById(id).orElse(null);
        Map<String,Object> vars = new java.util.HashMap<>();
        vars.put("order", o);
        try {
            return pdfService.processTemplateToString("order_receipt", vars);
        } catch (Exception ex) {
            // return a helpful message including cause to aid debugging (this is a debug endpoint)
            StringWriter sw = new StringWriter();
            ex.printStackTrace(new PrintWriter(sw));
            String trace = sw.toString().replaceAll("\n","<br/>");
            return "<h3>Template processing error</h3><pre>" + org.springframework.web.util.HtmlUtils.htmlEscape(ex.getMessage()) + "</pre><div style='color:#900;'>" + trace + "</div>";
        }
    }

    @GetMapping(value = "/order/{id}/contract.debug", produces = "text/html; charset=UTF-8")
    public @ResponseBody String debugContractHtml(@PathVariable Long id) {
        Order o = orderRepository.findById(id).orElse(null);
        Map<String,Object> vars = new java.util.HashMap<>();
        vars.put("order", o);
        // derive promotion amount (order.discount may include rental discount + promo)
        try {
            java.math.BigDecimal promoAmount = java.math.BigDecimal.ZERO;
            if (o != null && o.getDiscount() != null) {
                // compute rental discount from items (same logic as checkout)
                java.math.BigDecimal rentalDiscount = java.math.BigDecimal.ZERO;
                if (o.getItems() != null) {
                    for (var it : o.getItems()) {
                        if (it.isRental() && it.getPrice() != null && it.getQuantity() != null) {
                            java.math.BigDecimal line = it.getPrice().multiply(java.math.BigDecimal.valueOf(it.getQuantity()));
                            int months = it.getRentalMonths() != null ? it.getRentalMonths() : 0;
                            java.math.BigDecimal pct = java.math.BigDecimal.ZERO;
                            if (months == 3) pct = java.math.BigDecimal.valueOf(0.03);
                            else if (months == 6) pct = java.math.BigDecimal.valueOf(0.05);
                            else if (months == 12) pct = java.math.BigDecimal.valueOf(0.10);
                            rentalDiscount = rentalDiscount.add(line.multiply(pct));
                        }
                    }
                }
                promoAmount = o.getDiscount().subtract(rentalDiscount);
                if (promoAmount.compareTo(java.math.BigDecimal.ZERO) < 0) promoAmount = java.math.BigDecimal.ZERO;
            }
            vars.put("promotionAmount", promoAmount);
        } catch (Exception ex) {
            vars.put("promotionAmount", java.math.BigDecimal.ZERO);
        }

        // store / shop info (can be externalized to properties later)
        Map<String,String> store = new java.util.HashMap<>();
        store.put("name", "POS Rental Co., Ltd.");
        store.put("line1", "123 Market Road, Bangkok");
        store.put("line2", "Tel: 08x-xxx-xxxx  Tax ID: 0-1234-56789-0");
        vars.put("store", store);
        java.time.format.DateTimeFormatter fmt = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        if (o != null && o.getCreatedAt() != null) vars.put("issuedDate", fmt.format(o.getCreatedAt()));
        else vars.put("issuedDate", fmt.format(java.time.LocalDateTime.now()));
        // prepare items list with computed line totals to keep template simple
        try {
            java.util.List<Map<String,Object>> items = new java.util.ArrayList<>();
            if (o != null && o.getItems() != null) {
                for (var oi : o.getItems()) {
                    Map<String,Object> mi = new java.util.HashMap<>();
                    mi.put("sku", oi.getProduct() != null ? oi.getProduct().getSku() : "");
                    mi.put("name", oi.getProduct() != null ? oi.getProduct().getName() : null);
                    mi.put("qty", oi.getQuantity() != null ? oi.getQuantity() : 0);
                    mi.put("unitPrice", oi.getPrice() != null ? oi.getPrice() : java.math.BigDecimal.ZERO);
                    mi.put("rental", oi.isRental());
                    mi.put("rentalMonths", oi.getRentalMonths() != null ? oi.getRentalMonths() : 0);
                    java.math.BigDecimal lineTotal = java.math.BigDecimal.ZERO;
                    try {
                        if (oi.getPrice() != null) {
                            if (oi.isRental()) {
                                int months = oi.getRentalMonths() != null && oi.getRentalMonths() > 0 ? oi.getRentalMonths() : 1;
                                int qty = oi.getQuantity() != null ? oi.getQuantity() : 0;
                                lineTotal = oi.getPrice().multiply(java.math.BigDecimal.valueOf(qty)).multiply(java.math.BigDecimal.valueOf(months));
                            } else {
                                int qty = oi.getQuantity() != null ? oi.getQuantity() : 0;
                                lineTotal = oi.getPrice().multiply(java.math.BigDecimal.valueOf(qty));
                            }
                        }
                    } catch (Exception e) { lineTotal = java.math.BigDecimal.ZERO; }
                    mi.put("lineTotal", lineTotal);
                    items.add(mi);
                }
            }
            vars.put("items", items);

            return pdfService.processTemplateToString("order_contract", vars);
        } catch (Exception ex) {
            StringWriter sw = new StringWriter();
            ex.printStackTrace(new PrintWriter(sw));
            String trace = sw.toString().replaceAll("\n","<br/>");
            return "<h3>Template processing error</h3><pre>" + org.springframework.web.util.HtmlUtils.htmlEscape(ex.getMessage()) + "</pre><div style='color:#900;'>" + trace + "</div>";
        }
    }

    @GetMapping("/order/{id}/confirmation")
    public String confirmation(@PathVariable Long id, Model model) {
        Order o = orderRepository.findById(id).orElse(null);
        model.addAttribute("order", o);
        return "order_confirmation";
    }

    @GetMapping("/order/{id}/contract")
    public String contract(@PathVariable Long id, Model model) {
        Order o = orderRepository.findById(id).orElse(null);
        model.addAttribute("order", o);
        return "order_contract";
    }

    @GetMapping("/order/{id}/receipt")
    public String receipt(@PathVariable Long id, Model model) {
        Order o = orderRepository.findById(id).orElse(null);
        model.addAttribute("order", o);
        return "order_receipt";
    }

    @GetMapping("/order/{id}/detail")
    public String detail(@PathVariable Long id, Model model) {
        Order o = orderRepository.findById(id).orElse(null);
        model.addAttribute("order", o);
        return "order_detail";
    }

    /**
     * Export receipt as PDF
     */
    @GetMapping(value = "/order/{id}/receipt.pdf", produces = "application/pdf")
    public @ResponseBody void receiptPdf(@PathVariable Long id, HttpServletResponse response) {
        try {
            Order o = orderRepository.findById(id).orElse(null);
            if (o == null) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            response.setContentType("application/pdf");
            response.setHeader("Content-Disposition", "attachment; filename=order_" + id + "_receipt.pdf");
            Map<String,Object> vars = new HashMap<>();
            vars.put("order", o);
            pdfService.renderTemplateToPdf("order_receipt", vars, response.getOutputStream());
        } catch (Exception ex) {
            logger.error("Failed to generate receipt PDF for order {}", id, ex);
            try {
                response.reset();
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                response.setContentType("text/plain;charset=UTF-8");
                PrintWriter w = response.getWriter();
                w.write("PDF generation error: " + ex.getMessage());
                w.flush();
            } catch (Exception ignore) { /* nothing we can do */ }
        }
    }

    /**
     * Export tax invoice / contract as PDF
     */
    @GetMapping(value = "/order/{id}/invoice.pdf", produces = "application/pdf")
    public @ResponseBody void invoicePdf(@PathVariable Long id, HttpServletResponse response) {
        try {
            Order o = orderRepository.findById(id).orElse(null);
            if (o == null) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            response.setContentType("application/pdf");
            response.setHeader("Content-Disposition", "attachment; filename=order_" + id + "_invoice.pdf");
            Map<String,Object> vars = new HashMap<>();
            vars.put("order", o);

            // compute promotion amount by subtracting rental discount (if any) from stored discount
            java.math.BigDecimal promoAmount = java.math.BigDecimal.ZERO;
            try {
                java.math.BigDecimal rentalDiscount = java.math.BigDecimal.ZERO;
                if (o.getItems() != null) {
                    for (var it : o.getItems()) {
                        if (it.isRental() && it.getPrice() != null && it.getQuantity() != null) {
                            java.math.BigDecimal line = it.getPrice().multiply(java.math.BigDecimal.valueOf(it.getQuantity()));
                            int months = it.getRentalMonths() != null ? it.getRentalMonths() : 0;
                            java.math.BigDecimal pct = java.math.BigDecimal.ZERO;
                            if (months == 3) pct = java.math.BigDecimal.valueOf(0.03);
                            else if (months == 6) pct = java.math.BigDecimal.valueOf(0.05);
                            else if (months == 12) pct = java.math.BigDecimal.valueOf(0.10);
                            rentalDiscount = rentalDiscount.add(line.multiply(pct));
                        }
                    }
                }
                if (o.getDiscount() != null) {
                    promoAmount = o.getDiscount().subtract(rentalDiscount);
                    if (promoAmount.compareTo(java.math.BigDecimal.ZERO) < 0) promoAmount = java.math.BigDecimal.ZERO;
                }
            } catch (Exception ex) {
                promoAmount = java.math.BigDecimal.ZERO;
            }

            vars.put("promotionAmount", promoAmount);

            // store info (hard-coded here; can be moved to properties)
            Map<String,String> store = new HashMap<>();
            store.put("name", "POS Rental Co., Ltd.");
            store.put("line1", "123 Market Road, Bangkok");
            store.put("line2", "Tel: 08x-xxx-xxxx  Tax ID: 0-1234-56789-0");
            vars.put("store", store);

            java.time.format.DateTimeFormatter fmt = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            if (o.getCreatedAt() != null) vars.put("issuedDate", fmt.format(o.getCreatedAt()));
            else vars.put("issuedDate", fmt.format(java.time.LocalDateTime.now()));

            // prepare items list with computed line totals
            java.util.List<Map<String,Object>> items = new java.util.ArrayList<>();
            if (o.getItems() != null) {
                for (var oi : o.getItems()) {
                    Map<String,Object> mi = new java.util.HashMap<>();
                    mi.put("sku", oi.getProduct() != null ? oi.getProduct().getSku() : "");
                    mi.put("name", oi.getProduct() != null ? oi.getProduct().getName() : null);
                    mi.put("qty", oi.getQuantity() != null ? oi.getQuantity() : 0);
                    mi.put("unitPrice", oi.getPrice() != null ? oi.getPrice() : java.math.BigDecimal.ZERO);
                    mi.put("rental", oi.isRental());
                    mi.put("rentalMonths", oi.getRentalMonths() != null ? oi.getRentalMonths() : 0);
                    java.math.BigDecimal lineTotal = java.math.BigDecimal.ZERO;
                    try {
                        if (oi.getPrice() != null) {
                            if (oi.isRental()) {
                                int months = oi.getRentalMonths() != null && oi.getRentalMonths() > 0 ? oi.getRentalMonths() : 1;
                                int qty = oi.getQuantity() != null ? oi.getQuantity() : 0;
                                lineTotal = oi.getPrice().multiply(java.math.BigDecimal.valueOf(qty)).multiply(java.math.BigDecimal.valueOf(months));
                            } else {
                                int qty = oi.getQuantity() != null ? oi.getQuantity() : 0;
                                lineTotal = oi.getPrice().multiply(java.math.BigDecimal.valueOf(qty));
                            }
                        }
                    } catch (Exception e) { lineTotal = java.math.BigDecimal.ZERO; }
                    mi.put("lineTotal", lineTotal);
                    items.add(mi);
                }
            }
            vars.put("items", items);

            pdfService.renderTemplateToPdf("order_contract", vars, response.getOutputStream());
        } catch (Exception ex) {
            logger.error("Failed to generate invoice PDF for order {}", id, ex);
            try {
                response.reset();
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                response.setContentType("text/plain;charset=UTF-8");
                PrintWriter w = response.getWriter();
                w.write("PDF generation error: " + ex.getMessage());
                w.flush();
            } catch (Exception ignore) { /* nothing we can do */ }
        }
    }
}

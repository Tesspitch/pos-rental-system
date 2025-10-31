package com.tesspitch.pos_rental_system.web;

import com.tesspitch.pos_rental_system.service.PdfService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.io.OutputStream;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.*;

@RestController
@RequiredArgsConstructor
public class ContractPdfController {

    private final PdfService pdfService;

    @GetMapping(value = "/order/{id}/contract.pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public void contractPdf(@PathVariable Long id, HttpServletResponse resp) throws Exception {
        // TODO: ของจริงดึง Order จาก DB แล้ว map ให้ตรงกับ template
        Map<String, Object> order = new HashMap<>();
        order.put("id", id);
        order.put("createdAt", java.time.LocalDateTime.now());
        order.put("isRental", true);
        order.put("rentalMonths", 6);
        order.put("rentStart", java.time.LocalDate.now());
        order.put("rentEnd", java.time.LocalDate.now().plusMonths(6));

        Map<String, Object> customer = Map.of(
            "firstName", "Supahkit",
            "lastName", "Weeraphan",
            "email", "supahkit@example.com"
        );
        order.put("customer", customer);

        List<Map<String, Object>> items = List.of(
            Map.of("name","Cloud-Start","quantity",1,"unitPrice",bd(1290),"rental",true,"rentalMonths",6,"lineTotal",bd(1290*6)),
            Map.of("name","mPOS-Pro","quantity",2,"unitPrice",bd(499),"rental",true,"rentalMonths",6,"lineTotal",bd(2*499*6))
        );
        order.put("items", items);

        BigDecimal subtotal  = bd(1290*6 + 2*499*6);
        BigDecimal promotion = bd(300.00);
        BigDecimal discount  = bd(0.00);
        BigDecimal vat       = subtotal.subtract(promotion).subtract(discount)
                               .multiply(bd(0.07)).setScale(2, java.math.RoundingMode.HALF_UP);
        BigDecimal deposit   = bd(645.00); // ถ้ามีมัดจำ
        BigDecimal total     = subtotal.subtract(promotion).subtract(discount).add(vat).add(deposit);

        order.put("subTotal", subtotal);
        order.put("promotionAmount", promotion);
        order.put("discount", discount);
        order.put("vat", vat);
        order.put("deposit", deposit);
        order.put("total", total);

        Map<String, Object> store = Map.of(
            "name","POS Rental Co., Ltd.",
            "line1","123 Market Road, Maha Sarakham",
            "line2","Tel: 08x-xxx-xxxx  Tax ID: 0-1234-56789-0"
        );

        Map<String, Object> vars = new HashMap<>();
        vars.put("order", order);
        vars.put("store", store);
        vars.put("issuedDate", DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")
                         .format((java.time.LocalDateTime) order.get("createdAt")));

        resp.setContentType(MediaType.APPLICATION_PDF_VALUE);
        resp.setHeader(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=contract-"+id+".pdf");
        try (OutputStream os = resp.getOutputStream()) {
            pdfService.renderTemplateToPdf("order_contract", vars, os); // << ชี้ไปที่ไฟล์ด้านบน
        }
    }

    private static BigDecimal bd(double v){ return BigDecimal.valueOf(v).setScale(2, java.math.RoundingMode.HALF_UP); }
}

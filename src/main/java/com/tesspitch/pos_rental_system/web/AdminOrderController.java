package com.tesspitch.pos_rental_system.web;

import com.tesspitch.pos_rental_system.model.Order;
import com.tesspitch.pos_rental_system.repository.OrderRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@Controller
public class AdminOrderController {
    private final OrderRepository orderRepository;

    public AdminOrderController(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @GetMapping("/admin/orders")
    public String list(Model model) {
        List<Order> orders = orderRepository.findAll();
        model.addAttribute("orders", orders);
        return "admin/orders";
    }

    @GetMapping("/admin/orders/{id}")
    public String details(@PathVariable Long id, Model model) {
        Order o = orderRepository.findById(id).orElse(null);
        model.addAttribute("order", o);
        return "admin/order_details";
    }

    @GetMapping(value = "/admin/orders/export.csv", produces = "text/csv")
    public void exportCsv(jakarta.servlet.http.HttpServletResponse response) throws java.io.IOException {
        response.setContentType("text/csv;charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=orders.csv");
        java.io.PrintWriter w = response.getWriter();
    // CSV columns: orderId,createdAt,customerEmail,customerName,itemSku,itemName,itemQty,itemType(item-level),itemRentalMonths,itemLineTotal,orderTotal,status
    w.println("orderId,createdAt,customerEmail,customerName,itemSku,itemName,itemQty,itemType,itemRentalMonths,itemLineTotal,orderTotal,status");
        List<Order> orders = orderRepository.findAll();
        for (Order o : orders) {
            String email = o.getCustomer() != null ? o.getCustomer().getEmail() : "";
            String name = o.getCustomer() != null ? (o.getCustomer().getFirstName() + " " + o.getCustomer().getLastName()) : "Guest";
            double orderTotal = o.getTotal() != null ? o.getTotal().doubleValue() : 0.0;
            if (o.getItems() != null && !o.getItems().isEmpty()) {
                for (var it : o.getItems()) {
                    String sku = it.getProduct() != null ? it.getProduct().getSku() : "";
                    String prodName = it.getProduct() != null ? it.getProduct().getName() : "";
                    int qty = it.getQuantity() != null ? it.getQuantity() : 0;
                    String itemType = it.isRental() ? "Rent" : "Buy";
                    int months = it.getRentalMonths() != null ? it.getRentalMonths() : 0;
                    // compute line total: if rental then price * qty * months else price * qty
                    double lineTotal = 0.0;
                    try {
                        if (it.getPrice() != null) {
                            if (it.isRental()) {
                                lineTotal = it.getPrice().doubleValue() * qty * (months > 0 ? months : 1);
                            } else {
                                lineTotal = it.getPrice().doubleValue() * qty;
                            }
                        }
                    } catch (Exception ex) { lineTotal = 0.0; }

                    String line = String.join(",",
                            String.valueOf(o.getId()),
                            o.getCreatedAt() != null ? o.getCreatedAt().toString() : "",
                            escapeCsv(email),
                            escapeCsv(name),
                            escapeCsv(sku),
                            escapeCsv(prodName),
                            String.valueOf(qty),
                            itemType,
                            String.valueOf(months),
                            String.format("%.2f", lineTotal),
                            String.format("%.2f", orderTotal),
                            (o.getStatus() != null ? o.getStatus().toString() : "")
                    );
                    w.println(line);
                }
            } else {
                // no items - emit a single blank item row
                String line = String.join(",",
                        String.valueOf(o.getId()),
                        o.getCreatedAt() != null ? o.getCreatedAt().toString() : "",
                        escapeCsv(email),
                        escapeCsv(name),
                        "","", "0", "", "0", String.format("%.2f", orderTotal), (o.getStatus() != null ? o.getStatus().toString() : "")
                );
                w.println(line);
            }
        }
        w.flush();
    }

    @GetMapping(value = "/admin/orders/export.xlsx", produces = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    public void exportXlsx(jakarta.servlet.http.HttpServletResponse response) throws java.io.IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=orders.xlsx");
        try (org.apache.poi.xssf.usermodel.XSSFWorkbook wb = new org.apache.poi.xssf.usermodel.XSSFWorkbook()) {
            org.apache.poi.ss.usermodel.Sheet sh = wb.createSheet("Orders");
            org.apache.poi.ss.usermodel.Row header = sh.createRow(0);
            String[] cols = new String[]{"orderId","createdAt","customerEmail","customerName","itemSku","itemName","itemQty","itemType","itemRentalMonths","itemLineTotal","orderTotal","status"};
            for (int i = 0; i < cols.length; i++) header.createCell(i).setCellValue(cols[i]);
            List<Order> orders = orderRepository.findAll();
            int r = 1;
            for (Order o : orders) {
                double orderTotal = o.getTotal() != null ? o.getTotal().doubleValue() : 0.0;
                if (o.getItems() != null && !o.getItems().isEmpty()) {
                    for (var it : o.getItems()) {
                        org.apache.poi.ss.usermodel.Row row = sh.createRow(r++);
                        row.createCell(0).setCellValue(o.getId());
                        row.createCell(1).setCellValue(o.getCreatedAt() != null ? o.getCreatedAt().toString() : "");
                        row.createCell(2).setCellValue(o.getCustomer() != null ? o.getCustomer().getEmail() : "");
                        row.createCell(3).setCellValue(o.getCustomer() != null ? (o.getCustomer().getFirstName() + " " + o.getCustomer().getLastName()) : "Guest");
                        String sku = it.getProduct() != null ? it.getProduct().getSku() : "";
                        String prodName = it.getProduct() != null ? it.getProduct().getName() : "";
                        int qty = it.getQuantity() != null ? it.getQuantity() : 0;
                        String itemType = it.isRental() ? "Rent" : "Buy";
                        int months = it.getRentalMonths() != null ? it.getRentalMonths() : 0;
                        double lineTotal = 0.0;
                        try {
                            if (it.getPrice() != null) {
                                if (it.isRental()) lineTotal = it.getPrice().doubleValue() * qty * (months > 0 ? months : 1);
                                else lineTotal = it.getPrice().doubleValue() * qty;
                            }
                        } catch (Exception ex) { lineTotal = 0.0; }
                        row.createCell(4).setCellValue(sku);
                        row.createCell(5).setCellValue(prodName);
                        row.createCell(6).setCellValue(qty);
                        row.createCell(7).setCellValue(itemType);
                        row.createCell(8).setCellValue(months);
                        row.createCell(9).setCellValue(lineTotal);
                        row.createCell(10).setCellValue(orderTotal);
                        row.createCell(11).setCellValue(o.getStatus() != null ? o.getStatus().toString() : "");
                    }
                } else {
                    org.apache.poi.ss.usermodel.Row row = sh.createRow(r++);
                    row.createCell(0).setCellValue(o.getId());
                    row.createCell(1).setCellValue(o.getCreatedAt() != null ? o.getCreatedAt().toString() : "");
                    row.createCell(2).setCellValue(o.getCustomer() != null ? o.getCustomer().getEmail() : "");
                    row.createCell(3).setCellValue(o.getCustomer() != null ? (o.getCustomer().getFirstName() + " " + o.getCustomer().getLastName()) : "Guest");
                    row.createCell(10).setCellValue(orderTotal);
                    row.createCell(11).setCellValue(o.getStatus() != null ? o.getStatus().toString() : "");
                }
            }
            wb.write(response.getOutputStream());
            response.getOutputStream().flush();
        }
    }

    // simple CSV escaper
    private String escapeCsv(String v) {
        if (v == null) return "";
        if (v.contains(",") || v.contains("\n") || v.contains("\"")) {
            return "\"" + v.replace("\"", "\"\"") + "\"";
        }
        return v;
    }
}

package com.tesspitch.pos_rental_system.web;

import com.tesspitch.pos_rental_system.model.CustomerReport;
import com.tesspitch.pos_rental_system.model.OrderReport;
import com.tesspitch.pos_rental_system.model.ReportSummary;
import com.tesspitch.pos_rental_system.repository.CustomerReportRepository;
import com.tesspitch.pos_rental_system.repository.OrderReportRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/admin/reports")
public class AdminReportsController {
    private final CustomerReportRepository customerReportRepository;
    private final OrderReportRepository orderReportRepository;

    public AdminReportsController(CustomerReportRepository customerReportRepository, OrderReportRepository orderReportRepository) {
        this.customerReportRepository = customerReportRepository;
        this.orderReportRepository = orderReportRepository;
    }

    @GetMapping
    public String listReports(Model model) {
        List<com.tesspitch.pos_rental_system.model.ReportSummary> summaries = new ArrayList<>();

        // customer reports
        List<CustomerReport> cr = customerReportRepository.findAll();
        for (CustomerReport c : cr) {
            String related = c.getProductSku() != null ? c.getProductSku() : (c.getOrderItem() != null ? "OrderItem#" + c.getOrderItem().getId() : "-");
            summaries.add(new ReportSummary(c.getId(), "CUSTOMER", related, c.getCustomerName(), c.getMessage(), c.getCreatedAt()));
        }

        // order reports
        List<OrderReport> or = orderReportRepository.findAll();
        for (OrderReport r : or) {
            String related = r.getOrder() != null ? ("Order #" + r.getOrder().getId()) : "-";
            summaries.add(new ReportSummary(r.getId(), "ORDER", related, r.getReporterEmail(), r.getDetails(), r.getCreatedAt()));
        }

        model.addAttribute("reports", summaries);
        return "admin/reports";
    }

    @GetMapping("/{type}/{id}")
    public String reportDetails(@PathVariable String type, @PathVariable Long id, Model model) {
        if ("customer".equalsIgnoreCase(type)) {
            CustomerReport cr = customerReportRepository.findById(id).orElse(null);
            model.addAttribute("report", cr);
            model.addAttribute("reportType", "CUSTOMER");
        } else if ("order".equalsIgnoreCase(type)) {
            OrderReport or = orderReportRepository.findById(id).orElse(null);
            model.addAttribute("report", or);
            model.addAttribute("reportType", "ORDER");
        } else {
            model.addAttribute("report", null);
            model.addAttribute("reportType", "UNKNOWN");
        }
        return "admin/report_details";
    }
}

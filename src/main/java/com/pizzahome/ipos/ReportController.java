package com.pizzahome.ipos;

import java.time.LocalDate;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
class ReportController {

    private final ReportService reportService;

    ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/reports")
    String reports(@RequestParam(required = false) LocalDate from,
                   @RequestParam(required = false) LocalDate to,
                   Model model) {
        LocalDate startDate = from == null ? LocalDate.now().withDayOfMonth(1) : from;
        LocalDate endDate = to == null ? LocalDate.now() : to;
        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("Invalid dates");
        }
        model.addAttribute("summary", reportService.summary(startDate, endDate));
        model.addAttribute("best", reportService.bestSellers(startDate, endDate));
        model.addAttribute("from", startDate);
        model.addAttribute("to", endDate);
        return "reports";
    }
}

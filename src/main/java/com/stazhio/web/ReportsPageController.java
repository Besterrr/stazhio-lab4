
package com.stazhio.web;

import com.stazhio.service.CompanyReportService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ReportsPageController {

    private final CompanyReportService reportService;

    public ReportsPageController(CompanyReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/reports")
    public String reports(Model model) {
        model.addAttribute(
                "companiesReport",
                reportService.getCompaniesReportData()
        );

        model.addAttribute(
                "internshipsByCompanyReport",
                reportService.getInternshipsByCompanyReportData()
        );

        model.addAttribute(
                "internshipsByDirectionReport",
                reportService.getInternshipsByDirectionReportData()
        );

        return "reports/list";
    }
}


package com.stazhio.web;

import com.stazhio.service.CompanyReportService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.io.IOException;

@Controller
@RequestMapping("/reports")
public class ReportController {

    private static final MediaType EXCEL_MEDIA_TYPE =
            MediaType.parseMediaType(
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
            );

    private final CompanyReportService reportService;

    public ReportController(CompanyReportService reportService) {
        this.reportService = reportService;
    }

    // Список компаний
    @GetMapping("/companies")
    public ResponseEntity<byte[]> downloadCompaniesReport() throws IOException {
        return createExcelResponse(
                reportService.generateCompaniesReport(),
                "companies.xlsx"
        );
    }

    // Стажировки по компаниям
    @GetMapping("/internships-by-company")
    public ResponseEntity<byte[]> downloadInternshipsByCompanyReport()
            throws IOException {

        return createExcelResponse(
                reportService.generateInternshipsByCompanyReport(),
                "internships-by-company.xlsx"
        );
    }

    // Стажировки по направлениям и статусам
    @GetMapping("/internships-by-direction")
    public ResponseEntity<byte[]> downloadInternshipsByDirectionReport()
            throws IOException {

        return createExcelResponse(
                reportService.generateInternshipsByDirectionReport(),
                "internships-by-direction.xlsx"
        );
    }

    // Общая отправка Excel-файла
    private ResponseEntity<byte[]> createExcelResponse(
            byte[] report,
            String filename
    ) {
        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + filename + "\""
                )
                .contentType(EXCEL_MEDIA_TYPE)
                .body(report);
    }
}

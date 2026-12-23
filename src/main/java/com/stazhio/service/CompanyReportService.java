
package com.stazhio.service;

import com.stazhio.entity.Company;
import com.stazhio.entity.Internship;
import com.stazhio.repository.InternshipRepository;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class CompanyReportService {

    private final CompanyService companyService;
    private final InternshipRepository internshipRepository;

    public CompanyReportService(
            CompanyService companyService,
            InternshipRepository internshipRepository
    ) {
        this.companyService = companyService;
        this.internshipRepository = internshipRepository;
    }

    // 1. Простой отчёт: список компаний
    public byte[] generateCompaniesReport() throws IOException {

        List<Company> companies = companyService.findAll();

        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("Компании");

            Row headerRow = sheet.createRow(0);
            createHeader(headerRow, workbook, "ID", "Название компании", "Сайт");

            int rowNum = 1;

            for (Company company : companies) {
                Row row = sheet.createRow(rowNum++);

                row.createCell(0).setCellValue(company.getId());
                row.createCell(1).setCellValue(company.getName());
                row.createCell(2).setCellValue(
                        company.getWebsite() == null ? "" : company.getWebsite()
                );
            }

            finishSheet(sheet, 3);

            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }

    // 2. Сложный отчёт: количество стажировок по компаниям
    public byte[] generateInternshipsByCompanyReport() throws IOException {

        List<Internship> internships = internshipRepository.findAll();

        Map<CompanyKey, Long> statistics = new LinkedHashMap<>();

        for (Internship internship : internships) {
            Company company = internship.getCompany();

            Long companyId = company == null ? null : company.getId();
            String companyName = company == null
                    ? "Не указана"
                    : company.getName();

            CompanyKey key = new CompanyKey(companyId, companyName);

            statistics.merge(key, 1L, Long::sum);
        }

        List<Map.Entry<CompanyKey, Long>> sortedStatistics =
                statistics.entrySet()
                        .stream()
                        .sorted(Comparator.comparing(
                                entry -> entry.getKey().name(),
                                Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)
                        ))
                        .toList();

        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("Стажировки по компаниям");

            Row headerRow = sheet.createRow(0);
            createHeader(
                    headerRow,
                    workbook,
                    "ID компании",
                    "Название компании",
                    "Количество стажировок"
            );

            int rowNum = 1;

            for (Map.Entry<CompanyKey, Long> entry : sortedStatistics) {
                Row row = sheet.createRow(rowNum++);
                CompanyKey key = entry.getKey();

                if (key.id() != null) {
                    row.createCell(0).setCellValue(key.id());
                }

                row.createCell(1).setCellValue(key.name());
                row.createCell(2).setCellValue(entry.getValue());
            }

            finishSheet(sheet, 3);

            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }

    // 3. Сложный отчёт: количество стажировок по направлениям и статусам
    public byte[] generateInternshipsByDirectionReport() throws IOException {

        List<Internship> internships = internshipRepository.findAll();

        Map<DirectionStatusKey, Long> statistics = new LinkedHashMap<>();

        for (Internship internship : internships) {
            String direction = internship.getDirection() == null
                    ? "Не указано"
                    : internship.getDirection();

            String status = internship.getSelectionStatus() == null
                    ? "Не указан"
                    : String.valueOf(internship.getSelectionStatus());

            DirectionStatusKey key = new DirectionStatusKey(direction, status);

            statistics.merge(key, 1L, Long::sum);
        }

        List<Map.Entry<DirectionStatusKey, Long>> sortedStatistics =
                statistics.entrySet()
                        .stream()
                        .sorted(
                                Comparator
                                        .comparing(
                                                (Map.Entry<DirectionStatusKey, Long> entry) ->
                                                        entry.getKey().direction(),
                                                String.CASE_INSENSITIVE_ORDER
                                        )
                                        .thenComparing(
                                                entry -> entry.getKey().status(),
                                                String.CASE_INSENSITIVE_ORDER
                                        )
                        )
                        .toList();

        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("По направлениям");

            Row headerRow = sheet.createRow(0);
            createHeader(
                    headerRow,
                    workbook,
                    "Направление",
                    "Статус отбора",
                    "Количество стажировок"
            );

            int rowNum = 1;

            for (Map.Entry<DirectionStatusKey, Long> entry : sortedStatistics) {
                Row row = sheet.createRow(rowNum++);
                DirectionStatusKey key = entry.getKey();

                row.createCell(0).setCellValue(key.direction());
                row.createCell(1).setCellValue(key.status());
                row.createCell(2).setCellValue(entry.getValue());
            }

            finishSheet(sheet, 3);

            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }

    // Создание заголовков таблицы
    private void createHeader(
            Row row,
            Workbook workbook,
            String... titles
    ) {
        CellStyle style = workbook.createCellStyle();

        Font font = workbook.createFont();
        font.setBold(true);
        style.setFont(font);

        for (int i = 0; i < titles.length; i++) {
            Cell cell = row.createCell(i);
            cell.setCellValue(titles[i]);
            cell.setCellStyle(style);
        }
    }

    // Завершение оформления листа
    private void finishSheet(Sheet sheet, int columnCount) {
        sheet.createFreezePane(0, 1);

        for (int i = 0; i < columnCount; i++) {
            sheet.autoSizeColumn(i);
        }
    }


    // Данные для отображения отчёта по компаниям на HTML-странице
    public List<Map<String, Object>> getCompaniesReportData() {
        List<Company> companies = companyService.findAll();

        List<Map<String, Object>> result = new java.util.ArrayList<>();

        for (Company company : companies) {
            Map<String, Object> row = new LinkedHashMap<>();

            row.put("id", company.getId());
            row.put("name", company.getName());
            row.put("website", company.getWebsite() == null
                    ? ""
                    : company.getWebsite());

            result.add(row);
        }

        return result;
    }

    // Данные для отображения количества стажировок по компаниям
    public List<Map<String, Object>> getInternshipsByCompanyReportData() {
        List<Internship> internships = internshipRepository.findAll();

        Map<CompanyKey, Long> statistics = new LinkedHashMap<>();

        for (Internship internship : internships) {
            Company company = internship.getCompany();

            Long companyId = company == null ? null : company.getId();

            String companyName = company == null
                    ? "Не указана"
                    : company.getName();

            CompanyKey key = new CompanyKey(companyId, companyName);

            statistics.merge(key, 1L, Long::sum);
        }

        List<Map<String, Object>> result = new java.util.ArrayList<>();

        statistics.entrySet()
                .stream()
                .sorted(Comparator.comparing(
                        entry -> entry.getKey().name(),
                        Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)
                ))
                .forEach(entry -> {
                    Map<String, Object> row = new LinkedHashMap<>();

                    row.put("companyId", entry.getKey().id());
                    row.put("companyName", entry.getKey().name());
                    row.put("count", entry.getValue());

                    result.add(row);
                });

        return result;
    }

    // Данные для отображения количества стажировок по направлениям и статусам
    public List<Map<String, Object>> getInternshipsByDirectionReportData() {
        List<Internship> internships = internshipRepository.findAll();

        Map<DirectionStatusKey, Long> statistics = new LinkedHashMap<>();

        for (Internship internship : internships) {
            String direction = internship.getDirection() == null
                    ? "Не указано"
                    : internship.getDirection();

            String status = internship.getSelectionStatus() == null
                    ? "Не указан"
                    : String.valueOf(internship.getSelectionStatus());

            DirectionStatusKey key =
                    new DirectionStatusKey(direction, status);

            statistics.merge(key, 1L, Long::sum);
        }

        List<Map<String, Object>> result = new java.util.ArrayList<>();

        statistics.entrySet()
                .stream()
                .sorted(
                        Comparator
                                .comparing(
                                        (Map.Entry<DirectionStatusKey, Long> entry) ->
                                                entry.getKey().direction(),
                                        String.CASE_INSENSITIVE_ORDER
                                )
                                .thenComparing(
                                        entry -> entry.getKey().status(),
                                        String.CASE_INSENSITIVE_ORDER
                                )
                )
                .forEach(entry -> {
                    Map<String, Object> row = new LinkedHashMap<>();

                    row.put("direction", entry.getKey().direction());
                    row.put("status", entry.getKey().status());
                    row.put("count", entry.getValue());

                    result.add(row);
                });

        return result;
    }


    private record CompanyKey(Long id, String name) {
    }

    private record DirectionStatusKey(String direction, String status) {
    }
}

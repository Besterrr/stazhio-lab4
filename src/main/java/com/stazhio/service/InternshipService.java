
package com.stazhio.service;

import com.stazhio.entity.Company;
import com.stazhio.entity.Internship;
import com.stazhio.repository.CompanyRepository;
import com.stazhio.repository.InternshipRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class InternshipService {

    private final InternshipRepository internshipRepository;
    private final CompanyRepository companyRepository;

    public InternshipService(
            InternshipRepository internshipRepository,
            CompanyRepository companyRepository
    ) {
        this.internshipRepository = internshipRepository;
        this.companyRepository = companyRepository;
    }

    // Получение всех стажировок
    public List<Internship> findAll() {
        return internshipRepository.findAll();
    }

    // Получение стажировки по ID
    public Optional<Internship> findById(Long id) {
        return internshipRepository.findById(id);
    }

    // Получение стажировки вместе с этапами отбора
    public Optional<Internship> findDetailsById(Long id) {
        return internshipRepository.findWithSelectionStagesById(id);
    }

    // Фильтрация стажировок
    public List<Internship> filter(
            Long companyId,
            String direction,
            String selectionStatus
    ) {
        return internshipRepository.findByFilters(
                companyId,
                normalize(direction),
                normalize(selectionStatus)
        );
    }

    // Создание стажировки
    @Transactional
    public Internship create(Internship internship) {
        Company company = getCompany(internship.getCompany().getId());

        internship.setCompany(company);

        return internshipRepository.save(internship);
    }

    // Обновление стажировки
    @Transactional
    public Internship update(Long id, Internship updatedInternship) {
        Internship existing = internshipRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Стажировка не найдена")
                );

        Company company = getCompany(
                updatedInternship.getCompany().getId()
        );

        existing.setName(updatedInternship.getName());
        existing.setDirection(updatedInternship.getDirection());
        existing.setStartDate(updatedInternship.getStartDate());
        existing.setDeadline(updatedInternship.getDeadline());
        existing.setSelectionStatus(updatedInternship.getSelectionStatus());
        existing.setCompany(company);

        return internshipRepository.save(existing);
    }

    // Удаление стажировки
    @Transactional
    public void delete(Long id) {
        Internship internship = internshipRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Стажировка не найдена")
                );

        internshipRepository.delete(internship);
    }

    // Проверка существования компании
    private Company getCompany(Long companyId) {
        if (companyId == null) {
            throw new IllegalArgumentException("Необходимо выбрать компанию");
        }

        return companyRepository.findById(companyId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Компания не найдена")
                );
    }

    // Удаление пустых значений фильтров
    private String normalize(String value) {
        if (value == null || value.isBlank()) {
            return "";
        }

        return value.trim();
    }
}

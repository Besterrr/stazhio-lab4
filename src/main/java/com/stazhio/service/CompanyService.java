package com.stazhio.service;

import com.stazhio.entity.Company;
import com.stazhio.repository.CompanyRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class CompanyService {

    private final CompanyRepository repository;

    public CompanyService(CompanyRepository repository) {
        this.repository = repository;
    }

    // Получение всех компаний
    public List<Company> findAll() {
        return repository.findAll();
    }

    // Получение компании по ID
    public Company findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Компания не найдена"
                        )
                );
    }

    // Создание компании
    @Transactional
    public Company create(Company company) {
        company.setId(null);
        return repository.save(company);
    }

    // Изменение компании
    @Transactional
    public Company update(Long id, Company data) {
        Company company = findById(id);

        company.setName(data.getName());
        company.setWebsite(data.getWebsite());

        return repository.save(company);
    }

    // Удаление компании
    @Transactional
    public void delete(Long id) {
        Company company = findById(id);
        repository.delete(company);
    }
}

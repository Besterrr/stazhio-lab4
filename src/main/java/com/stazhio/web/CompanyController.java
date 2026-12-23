package com.stazhio.web;

import com.stazhio.entity.Company;
import com.stazhio.service.CompanyService;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/companies")
public class CompanyController {

    private final CompanyService companyService;

    public CompanyController(CompanyService companyService) {
        this.companyService = companyService;
    }

    // Просмотр всех компаний
    @GetMapping
    public String findAll(Model model) {
        model.addAttribute("companies", companyService.findAll());
        return "companies/list";
    }

    // Просмотр отдельной компании
    @GetMapping("/{id}")
    public String findById(@PathVariable Long id, Model model) {
        model.addAttribute("company", companyService.findById(id));
        return "companies/details";
    }

    // Форма добавления компании
    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("company", new Company());
        return "companies/form";
    }

    // Создание или обновление компании
    @PostMapping
    public String create(
            @Valid @ModelAttribute("company") Company company,
            BindingResult bindingResult) {

        if (bindingResult.hasErrors()) {
            return "companies/form";
        }

        companyService.create(company);
        return "redirect:/companies";
    }

    // Форма редактирования
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("company", companyService.findById(id));
        return "companies/form";
    }

    // Сохранение изменений
    @PostMapping("/{id}")
    public String update(
            @PathVariable Long id,
            @Valid @ModelAttribute("company") Company company,
            BindingResult bindingResult) {

        if (bindingResult.hasErrors()) {
            return "companies/form";
        }

        companyService.update(id, company);
        return "redirect:/companies";
    }

    // Удаление компании
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        companyService.delete(id);
        return "redirect:/companies";
    }
}

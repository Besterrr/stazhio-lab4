
package com.stazhio.web;

import com.stazhio.entity.Company;
import com.stazhio.entity.Internship;
import com.stazhio.repository.CompanyRepository;
import com.stazhio.service.InternshipService;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
@RequestMapping("/internships")
public class InternshipController {

    private final InternshipService internshipService;
    private final CompanyRepository companyRepository;

    public InternshipController(
            InternshipService internshipService,
            CompanyRepository companyRepository
    ) {
        this.internshipService = internshipService;
        this.companyRepository = companyRepository;
    }

    // Список стажировок и фильтрация
    @GetMapping
    public String list(
            @RequestParam(required = false) Long companyId,
            @RequestParam(required = false) String direction,
            @RequestParam(required = false) String selectionStatus,
            Model model
    ) {
        model.addAttribute(
                "internships",
                internshipService.filter(companyId, direction, selectionStatus)
        );

        model.addAttribute("companies", companyRepository.findAll());
        model.addAttribute("selectedCompanyId", companyId);
        model.addAttribute("selectedDirection", direction);
        model.addAttribute("selectedStatus", selectionStatus);

        return "internships/list";
    }

    // Форма создания стажировки
    @GetMapping("/new")
    public String createForm(Model model) {
        Internship internship = new Internship();
        internship.setCompany(new Company());

        model.addAttribute("internship", internship);
        model.addAttribute("companies", companyRepository.findAll());

        return "internships/form";
    }

    // Сохранение новой стажировки
    @PostMapping
    public String create(
            @Valid @ModelAttribute("internship") Internship internship,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("companies", companyRepository.findAll());
            return "internships/form";
        }

        try {
            internshipService.create(internship);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Стажировка успешно добавлена!"
            );

            return "redirect:/internships";

        } catch (IllegalArgumentException e) {
            bindingResult.reject("internship.error", e.getMessage());
            model.addAttribute("companies", companyRepository.findAll());

            return "internships/form";
        }
    }

    // Подробная информация о стажировке
    @GetMapping("/{id}")
    public String details(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        Optional<Internship> internship = internshipService.findDetailsById(id);

        if (internship.isEmpty()) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Стажировка не найдена."
            );

            return "redirect:/internships";
        }

        model.addAttribute("internship", internship.get());

        return "internships/details";
    }

    // Форма редактирования
    @GetMapping("/{id}/edit")
    public String editForm(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        Optional<Internship> internship = internshipService.findById(id);

        if (internship.isEmpty()) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Стажировка не найдена."
            );

            return "redirect:/internships";
        }

        model.addAttribute("internship", internship.get());
        model.addAttribute("companies", companyRepository.findAll());

        return "internships/form";
    }

    // Обновление стажировки
    @PostMapping("/{id}")
    public String update(
            @PathVariable Long id,
            @Valid @ModelAttribute("internship") Internship internship,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("companies", companyRepository.findAll());
            return "internships/form";
        }

        try {
            internshipService.update(id, internship);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Стажировка успешно обновлена!"
            );

            return "redirect:/internships/" + id;

        } catch (IllegalArgumentException e) {
            bindingResult.reject("internship.error", e.getMessage());
            model.addAttribute("companies", companyRepository.findAll());

            return "internships/form";
        }
    }

    // Удаление стажировки
    @PostMapping("/{id}/delete")
    public String delete(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes
    ) {
        try {
            internshipService.delete(id);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Стажировка успешно удалена!"
            );

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    e.getMessage()
            );

        } catch (DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Нельзя удалить стажировку, пока с ней связаны этапы отбора или подписки."
            );
        }

        return "redirect:/internships";
    }
}

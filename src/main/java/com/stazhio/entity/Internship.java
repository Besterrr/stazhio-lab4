package com.stazhio.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "internships")
public class Internship {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Название стажировки обязательно")
    @Size(max = 200)
    @Column(nullable = false, length = 200)
    private String name;

    @NotBlank(message = "Направление обязательно")
    @Size(max = 100)
    @Column(nullable = false, length = 100)
    private String direction;

    @NotNull(message = "Укажите дату начала")
    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @NotNull(message = "Укажите дедлайн")
    @Column(name = "deadline", nullable = false)
    private LocalDate deadline;

    @NotBlank(message = "Укажите статус отбора")
    @Size(max = 50)
    @Column(name = "selection_status", nullable = false, length = 50)
    private String selectionStatus;

    @NotNull(message = "Необходимо выбрать компанию")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @OneToMany(mappedBy = "internship", fetch = FetchType.LAZY)
    private List<SelectionStage> selectionStages = new ArrayList<>();

    @OneToMany(mappedBy = "internship", fetch = FetchType.LAZY)
    private List<Subscription> subscriptions = new ArrayList<>();

    public Internship() {
    }

    public Internship(String name, String direction,
                      LocalDate startDate, LocalDate deadline,
                      String selectionStatus, Company company) {
        this.name = name;
        this.direction = direction;
        this.startDate = startDate;
        this.deadline = deadline;
        this.selectionStatus = selectionStatus;
        this.company = company;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDirection() {
        return direction;
    }

    public void setDirection(String direction) {
        this.direction = direction;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public void setDeadline(LocalDate deadline) {
        this.deadline = deadline;
    }

    public String getSelectionStatus() {
        return selectionStatus;
    }

    public void setSelectionStatus(String selectionStatus) {
        this.selectionStatus = selectionStatus;
    }

    public Company getCompany() {
        return company;
    }

    public void setCompany(Company company) {
        this.company = company;
    }

    public List<SelectionStage> getSelectionStages() {
        return selectionStages;
    }

    public void setSelectionStages(List<SelectionStage> selectionStages) {
        this.selectionStages = selectionStages;
    }

    public List<Subscription> getSubscriptions() {
        return subscriptions;
    }

    public void setSubscriptions(List<Subscription> subscriptions) {
        this.subscriptions = subscriptions;
    }
}

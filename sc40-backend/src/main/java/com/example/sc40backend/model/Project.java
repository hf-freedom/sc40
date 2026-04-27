package com.example.sc40backend.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Project {
    private Long id;
    private String name;
    private String description;
    private LocalDateTime registrationStartTime;
    private LocalDateTime registrationEndTime;
    private LocalDateTime tenderDeadline;
    private BigDecimal budgetAmount;
    private EvaluationRule evaluationRule;
    private ProjectStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<Long> tenderIds = new ArrayList<>();
    private Long winnerTenderId;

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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getRegistrationStartTime() {
        return registrationStartTime;
    }

    public void setRegistrationStartTime(LocalDateTime registrationStartTime) {
        this.registrationStartTime = registrationStartTime;
    }

    public LocalDateTime getRegistrationEndTime() {
        return registrationEndTime;
    }

    public void setRegistrationEndTime(LocalDateTime registrationEndTime) {
        this.registrationEndTime = registrationEndTime;
    }

    public LocalDateTime getTenderDeadline() {
        return tenderDeadline;
    }

    public void setTenderDeadline(LocalDateTime tenderDeadline) {
        this.tenderDeadline = tenderDeadline;
    }

    public BigDecimal getBudgetAmount() {
        return budgetAmount;
    }

    public void setBudgetAmount(BigDecimal budgetAmount) {
        this.budgetAmount = budgetAmount;
    }

    public EvaluationRule getEvaluationRule() {
        return evaluationRule;
    }

    public void setEvaluationRule(EvaluationRule evaluationRule) {
        this.evaluationRule = evaluationRule;
    }

    public ProjectStatus getStatus() {
        return status;
    }

    public void setStatus(ProjectStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public List<Long> getTenderIds() {
        return tenderIds;
    }

    public void setTenderIds(List<Long> tenderIds) {
        this.tenderIds = tenderIds;
    }

    public Long getWinnerTenderId() {
        return winnerTenderId;
    }

    public void setWinnerTenderId(Long winnerTenderId) {
        this.winnerTenderId = winnerTenderId;
    }
}
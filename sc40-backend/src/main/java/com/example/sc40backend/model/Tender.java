package com.example.sc40backend.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Tender {
    private Long id;
    private Long projectId;
    private Long supplierId;
    private LocalDateTime registrationTime;
    private Long depositOrderId;
    private String tenderFile;
    private LocalDateTime tenderSubmitTime;
    private TenderStatus status;
    private BigDecimal quotedPrice;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    public Long getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(Long supplierId) {
        this.supplierId = supplierId;
    }

    public LocalDateTime getRegistrationTime() {
        return registrationTime;
    }

    public void setRegistrationTime(LocalDateTime registrationTime) {
        this.registrationTime = registrationTime;
    }

    public Long getDepositOrderId() {
        return depositOrderId;
    }

    public void setDepositOrderId(Long depositOrderId) {
        this.depositOrderId = depositOrderId;
    }

    public String getTenderFile() {
        return tenderFile;
    }

    public void setTenderFile(String tenderFile) {
        this.tenderFile = tenderFile;
    }

    public LocalDateTime getTenderSubmitTime() {
        return tenderSubmitTime;
    }

    public void setTenderSubmitTime(LocalDateTime tenderSubmitTime) {
        this.tenderSubmitTime = tenderSubmitTime;
    }

    public TenderStatus getStatus() {
        return status;
    }

    public void setStatus(TenderStatus status) {
        this.status = status;
    }

    public BigDecimal getQuotedPrice() {
        return quotedPrice;
    }

    public void setQuotedPrice(BigDecimal quotedPrice) {
        this.quotedPrice = quotedPrice;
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
}
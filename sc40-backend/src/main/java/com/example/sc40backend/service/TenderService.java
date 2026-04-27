package com.example.sc40backend.service;

import com.example.sc40backend.model.*;
import com.example.sc40backend.store.DataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class TenderService {

    @Autowired
    private DataStore dataStore;

    @Autowired
    private ProjectService projectService;

    @Autowired
    private SupplierService supplierService;

    @Autowired
    private DepositService depositService;

    public Tender registerForProject(Long projectId, Long supplierId) {
        Project project = projectService.getProjectById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found"));

        if (project.getStatus() != ProjectStatus.REGISTRATION) {
            throw new RuntimeException("Project is not in registration status");
        }

        LocalDateTime now = LocalDateTime.now();
        if ((project.getRegistrationStartTime() != null && now.isBefore(project.getRegistrationStartTime())) || 
            (project.getRegistrationEndTime() != null && now.isAfter(project.getRegistrationEndTime()))) {
            throw new RuntimeException("Not in registration period");
        }

        Supplier supplier = supplierService.getSupplierById(supplierId)
                .orElseThrow(() -> new RuntimeException("Supplier not found"));

        if (supplierService.isBlacklisted(supplierId)) {
            throw new RuntimeException("Supplier is blacklisted");
        }

        boolean alreadyRegistered = dataStore.getAllTenders().stream()
                .anyMatch(t -> t.getProjectId().equals(projectId) && t.getSupplierId().equals(supplierId));
        if (alreadyRegistered) {
            throw new RuntimeException("Supplier already registered for this project");
        }

        Tender tender = new Tender();
        long tenderId = dataStore.getNextTenderId();
        tender.setId(tenderId);
        tender.setProjectId(projectId);
        tender.setSupplierId(supplierId);
        tender.setRegistrationTime(LocalDateTime.now());
        tender.setStatus(TenderStatus.REGISTERED);
        tender.setCreatedAt(LocalDateTime.now());
        tender.setUpdatedAt(LocalDateTime.now());

        dataStore.getTenders().put(tenderId, tender);

        project.getTenderIds().add(tenderId);

        DepositOrder depositOrder = depositService.createDepositOrder(project, supplier, tender);
        tender.setDepositOrderId(depositOrder.getId());

        return tender;
    }

    public Optional<Tender> getTenderById(Long id) {
        return Optional.ofNullable(dataStore.getTenders().get(id));
    }

    public List<Tender> getTendersByProjectId(Long projectId) {
        return dataStore.getAllTenders().stream()
                .filter(t -> t.getProjectId().equals(projectId))
                .collect(Collectors.toList());
    }

    public List<Tender> getTendersBySupplierId(Long supplierId) {
        return dataStore.getAllTenders().stream()
                .filter(t -> t.getSupplierId().equals(supplierId))
                .collect(Collectors.toList());
    }

    public Tender submitTender(Long tenderId, String tenderFile, BigDecimal quotedPrice) {
        Tender tender = dataStore.getTenders().get(tenderId);
        if (tender == null) {
            throw new RuntimeException("Tender not found");
        }

        if (tender.getStatus() == TenderStatus.TENDER_SUBMITTED) {
            throw new RuntimeException("Tender already submitted");
        }

        Project project = projectService.getProjectById(tender.getProjectId())
                .orElseThrow(() -> new RuntimeException("Project not found"));

        if (project.getStatus() != ProjectStatus.TENDER) {
            throw new RuntimeException("Project is not in tender status");
        }

        if (tender.getStatus() != TenderStatus.DEPOSIT_PAID) {
            throw new RuntimeException("Deposit not paid, cannot submit tender");
        }

        LocalDateTime now = LocalDateTime.now();
        if (project.getTenderDeadline() != null && now.isAfter(project.getTenderDeadline())) {
            throw new RuntimeException("Tender deadline has passed");
        }

        tender.setTenderFile(tenderFile);
        tender.setQuotedPrice(quotedPrice);
        tender.setTenderSubmitTime(LocalDateTime.now());
        tender.setStatus(TenderStatus.TENDER_SUBMITTED);
        tender.setUpdatedAt(LocalDateTime.now());

        return tender;
    }

    public Tender updateTender(Long tenderId, String tenderFile, BigDecimal quotedPrice) {
        Tender tender = dataStore.getTenders().get(tenderId);
        if (tender == null) {
            throw new RuntimeException("Tender not found");
        }

        if (tender.getStatus() != TenderStatus.TENDER_SUBMITTED) {
            throw new RuntimeException("Tender not submitted yet");
        }

        Project project = projectService.getProjectById(tender.getProjectId())
                .orElseThrow(() -> new RuntimeException("Project not found"));

        LocalDateTime now = LocalDateTime.now();
        if (project.getTenderDeadline() != null && now.isAfter(project.getTenderDeadline())) {
            throw new RuntimeException("Tender deadline has passed, cannot modify");
        }

        if (tenderFile != null) {
            tender.setTenderFile(tenderFile);
        }
        if (quotedPrice != null) {
            tender.setQuotedPrice(quotedPrice);
        }
        tender.setUpdatedAt(LocalDateTime.now());

        return tender;
    }
}
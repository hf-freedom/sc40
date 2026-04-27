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
public class DepositService {

    private static final BigDecimal DEPOSIT_RATE = new BigDecimal("0.02");

    @Autowired
    private DataStore dataStore;

    @Autowired
    private SupplierService supplierService;

    public DepositOrder createDepositOrder(Project project, Supplier supplier, Tender tender) {
        BigDecimal depositAmount = project.getBudgetAmount().multiply(DEPOSIT_RATE);

        DepositOrder depositOrder = new DepositOrder();
        long id = dataStore.getNextDepositOrderId();
        depositOrder.setId(id);
        depositOrder.setTenderId(tender.getId());
        depositOrder.setProjectId(project.getId());
        depositOrder.setSupplierId(supplier.getId());
        depositOrder.setAmount(depositAmount);
        depositOrder.setStatus(DepositStatus.PENDING);
        depositOrder.setCreateTime(LocalDateTime.now());

        dataStore.getDepositOrders().put(id, depositOrder);

        return depositOrder;
    }

    public Optional<DepositOrder> getDepositOrderById(Long id) {
        return Optional.ofNullable(dataStore.getDepositOrders().get(id));
    }

    public List<DepositOrder> getAllDepositOrders() {
        return dataStore.getAllDepositOrders();
    }

    public List<DepositOrder> getDepositOrdersByProjectId(Long projectId) {
        return dataStore.getAllDepositOrders().stream()
                .filter(d -> d.getProjectId().equals(projectId))
                .collect(Collectors.toList());
    }

    public List<DepositOrder> getDepositOrdersBySupplierId(Long supplierId) {
        return dataStore.getAllDepositOrders().stream()
                .filter(d -> d.getSupplierId().equals(supplierId))
                .collect(Collectors.toList());
    }

    public DepositOrder payDeposit(Long depositOrderId) {
        DepositOrder depositOrder = dataStore.getDepositOrders().get(depositOrderId);
        if (depositOrder == null) {
            throw new RuntimeException("Deposit order not found");
        }

        if (depositOrder.getStatus() != DepositStatus.PENDING) {
            throw new RuntimeException("Deposit order is not in pending status");
        }

        Project project = dataStore.getProjects().get(depositOrder.getProjectId());
        if (project == null) {
            throw new RuntimeException("Project not found");
        }

        if (project.getStatus() != ProjectStatus.REGISTRATION && project.getStatus() != ProjectStatus.TENDER) {
            throw new RuntimeException("Cannot pay deposit in current project status");
        }

        Supplier supplier = supplierService.getSupplierById(depositOrder.getSupplierId())
                .orElseThrow(() -> new RuntimeException("Supplier not found"));

        if (supplier.getDepositAccountBalance().compareTo(depositOrder.getAmount()) < 0) {
            throw new RuntimeException("Insufficient balance in deposit account");
        }

        supplier.setDepositAccountBalance(supplier.getDepositAccountBalance().subtract(depositOrder.getAmount()));
        supplier.setUpdatedAt(LocalDateTime.now());

        depositOrder.setStatus(DepositStatus.PAID);
        depositOrder.setPayTime(LocalDateTime.now());

        Tender tender = dataStore.getTenders().get(depositOrder.getTenderId());
        if (tender != null) {
            tender.setStatus(TenderStatus.DEPOSIT_PAID);
            tender.setUpdatedAt(LocalDateTime.now());
        }

        return depositOrder;
    }

    public DepositOrder refundDeposit(Long depositOrderId, String reason) {
        DepositOrder depositOrder = dataStore.getDepositOrders().get(depositOrderId);
        if (depositOrder == null) {
            throw new RuntimeException("Deposit order not found");
        }

        if (depositOrder.getStatus() != DepositStatus.PAID) {
            throw new RuntimeException("Deposit order is not in paid status");
        }

        Supplier supplier = supplierService.getSupplierById(depositOrder.getSupplierId())
                .orElseThrow(() -> new RuntimeException("Supplier not found"));

        supplier.setDepositAccountBalance(supplier.getDepositAccountBalance().add(depositOrder.getAmount()));
        supplier.setUpdatedAt(LocalDateTime.now());

        depositOrder.setStatus(DepositStatus.REFUNDED);
        depositOrder.setRefundTime(LocalDateTime.now());
        depositOrder.setRefundReason(reason);

        return depositOrder;
    }

    public DepositOrder forfeitDeposit(Long depositOrderId) {
        DepositOrder depositOrder = dataStore.getDepositOrders().get(depositOrderId);
        if (depositOrder == null) {
            throw new RuntimeException("Deposit order not found");
        }

        if (depositOrder.getStatus() != DepositStatus.PAID) {
            throw new RuntimeException("Deposit order is not in paid status");
        }

        depositOrder.setStatus(DepositStatus.FORFEITED);

        return depositOrder;
    }

    public List<DepositOrder> getOverdueDepositOrders() {
        LocalDateTime now = LocalDateTime.now();
        return dataStore.getAllDepositOrders().stream()
                .filter(d -> d.getStatus() == DepositStatus.PENDING)
                .filter(d -> {
                    Tender tender = dataStore.getTenders().get(d.getTenderId());
                    if (tender == null) return false;
                    Project project = dataStore.getProjects().get(tender.getProjectId());
                    if (project == null) return false;
                    return now.isAfter(project.getRegistrationEndTime());
                })
                .collect(Collectors.toList());
    }
}
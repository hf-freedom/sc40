package com.example.sc40backend.service;

import com.example.sc40backend.model.*;
import com.example.sc40backend.store.DataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ContractService {

    private static final int SIGN_DEADLINE_DAYS = 30;

    @Autowired
    private DataStore dataStore;

    @Autowired
    private ProjectService projectService;

    @Autowired
    private AwardService awardService;

    @Autowired
    private DepositService depositService;

    @Autowired
    private SupplierService supplierService;

    public Contract createContract(Long projectId) {
        Project project = projectService.getProjectById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found"));

        if (project.getStatus() != ProjectStatus.AWARDED) {
            throw new RuntimeException("Project is not in awarded status");
        }

        Tender winnerTender = awardService.getWinnerTender(projectId)
                .orElseThrow(() -> new RuntimeException("Winner tender not found"));

        Supplier supplier = supplierService.getSupplierById(winnerTender.getSupplierId())
                .orElseThrow(() -> new RuntimeException("Supplier not found"));

        Contract contract = new Contract();
        long id = dataStore.getNextContractId();
        contract.setId(id);
        contract.setProjectId(projectId);
        contract.setTenderId(winnerTender.getId());
        contract.setSupplierId(supplier.getId());
        contract.setContractNo(generateContractNo());
        contract.setAmount(winnerTender.getQuotedPrice());
        contract.setSignDeadline(LocalDateTime.now().plusDays(SIGN_DEADLINE_DAYS));
        contract.setStatus(ContractStatus.PENDING);
        contract.setCreatedAt(LocalDateTime.now());
        contract.setUpdatedAt(LocalDateTime.now());

        dataStore.getContracts().put(id, contract);

        return contract;
    }

    private String generateContractNo() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        return "CT" + LocalDateTime.now().format(formatter);
    }

    public List<Contract> getAllContracts() {
        return dataStore.getAllContracts();
    }

    public Optional<Contract> getContractById(Long id) {
        return Optional.ofNullable(dataStore.getContracts().get(id));
    }

    public Optional<Contract> getContractByProjectId(Long projectId) {
        return dataStore.getAllContracts().stream()
                .filter(c -> c.getProjectId().equals(projectId))
                .findFirst();
    }

    public List<Contract> getContractsBySupplierId(Long supplierId) {
        return dataStore.getAllContracts().stream()
                .filter(c -> c.getSupplierId().equals(supplierId))
                .collect(Collectors.toList());
    }

    public Contract signContract(Long contractId, String content) {
        Contract contract = dataStore.getContracts().get(contractId);
        if (contract == null) {
            throw new RuntimeException("Contract not found");
        }

        if (contract.getStatus() != ContractStatus.PENDING) {
            throw new RuntimeException("Contract is not in pending status");
        }

        LocalDateTime now = LocalDateTime.now();
        if (now.isAfter(contract.getSignDeadline())) {
            throw new RuntimeException("Sign deadline has passed");
        }

        contract.setContent(content);
        contract.setSignTime(now);
        contract.setStatus(ContractStatus.SIGNED);
        contract.setUpdatedAt(now);

        Tender tender = dataStore.getTenders().get(contract.getTenderId());
        if (tender != null && tender.getDepositOrderId() != null) {
            DepositOrder depositOrder = dataStore.getDepositOrders().get(tender.getDepositOrderId());
            if (depositOrder != null && depositOrder.getStatus() == DepositStatus.PAID) {
                depositService.refundDeposit(depositOrder.getId(), "合同签署后保证金退还");
            }
        }

        Project project = projectService.getProjectById(contract.getProjectId())
                .orElseThrow(() -> new RuntimeException("Project not found"));
        project.setStatus(ProjectStatus.CONTRACT_SIGNED);
        project.setUpdatedAt(now);

        return contract;
    }

    public Contract rejectContract(Long contractId, String reason) {
        Contract contract = dataStore.getContracts().get(contractId);
        if (contract == null) {
            throw new RuntimeException("Contract not found");
        }

        if (contract.getStatus() != ContractStatus.PENDING) {
            throw new RuntimeException("Contract is not in pending status");
        }

        contract.setStatus(ContractStatus.REJECTED);
        contract.setRejectReason(reason);
        contract.setUpdatedAt(LocalDateTime.now());

        Tender tender = dataStore.getTenders().get(contract.getTenderId());
        if (tender != null && tender.getDepositOrderId() != null) {
            DepositOrder depositOrder = dataStore.getDepositOrders().get(tender.getDepositOrderId());
            if (depositOrder != null && depositOrder.getStatus() == DepositStatus.PAID) {
                depositService.forfeitDeposit(depositOrder.getId());
            }
        }

        supplierService.addToBlacklist(contract.getSupplierId(), "中标后拒签合同");

        return contract;
    }

    public List<Contract> getOverdueContracts() {
        LocalDateTime now = LocalDateTime.now();
        return dataStore.getAllContracts().stream()
                .filter(c -> c.getStatus() == ContractStatus.PENDING)
                .filter(c -> now.isAfter(c.getSignDeadline()))
                .collect(Collectors.toList());
    }

    public Contract expireContract(Long contractId) {
        Contract contract = dataStore.getContracts().get(contractId);
        if (contract == null) {
            throw new RuntimeException("Contract not found");
        }

        if (contract.getStatus() != ContractStatus.PENDING) {
            throw new RuntimeException("Contract is not in pending status");
        }

        contract.setStatus(ContractStatus.EXPIRED);
        contract.setUpdatedAt(LocalDateTime.now());

        return contract;
    }
}
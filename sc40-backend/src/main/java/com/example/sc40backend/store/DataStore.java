package com.example.sc40backend.store;

import com.example.sc40backend.model.*;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class DataStore {
    private final ConcurrentHashMap<Long, Project> projects = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<Long, Supplier> suppliers = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<Long, Tender> tenders = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<Long, DepositOrder> depositOrders = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<Long, Evaluation> evaluations = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<Long, Contract> contracts = new ConcurrentHashMap<>();

    private long projectIdCounter = 1;
    private long supplierIdCounter = 1;
    private long tenderIdCounter = 1;
    private long depositOrderIdCounter = 1;
    private long evaluationIdCounter = 1;
    private long contractIdCounter = 1;

    public synchronized long getNextProjectId() {
        return projectIdCounter++;
    }

    public synchronized long getNextSupplierId() {
        return supplierIdCounter++;
    }

    public synchronized long getNextTenderId() {
        return tenderIdCounter++;
    }

    public synchronized long getNextDepositOrderId() {
        return depositOrderIdCounter++;
    }

    public synchronized long getNextEvaluationId() {
        return evaluationIdCounter++;
    }

    public synchronized long getNextContractId() {
        return contractIdCounter++;
    }

    public ConcurrentHashMap<Long, Project> getProjects() {
        return projects;
    }

    public ConcurrentHashMap<Long, Supplier> getSuppliers() {
        return suppliers;
    }

    public ConcurrentHashMap<Long, Tender> getTenders() {
        return tenders;
    }

    public ConcurrentHashMap<Long, DepositOrder> getDepositOrders() {
        return depositOrders;
    }

    public ConcurrentHashMap<Long, Evaluation> getEvaluations() {
        return evaluations;
    }

    public ConcurrentHashMap<Long, Contract> getContracts() {
        return contracts;
    }

    public List<Project> getAllProjects() {
        return new ArrayList<>(projects.values());
    }

    public List<Supplier> getAllSuppliers() {
        return new ArrayList<>(suppliers.values());
    }

    public List<Tender> getAllTenders() {
        return new ArrayList<>(tenders.values());
    }

    public List<DepositOrder> getAllDepositOrders() {
        return new ArrayList<>(depositOrders.values());
    }

    public List<Evaluation> getAllEvaluations() {
        return new ArrayList<>(evaluations.values());
    }

    public List<Contract> getAllContracts() {
        return new ArrayList<>(contracts.values());
    }
}
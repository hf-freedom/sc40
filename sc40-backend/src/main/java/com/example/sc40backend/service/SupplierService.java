package com.example.sc40backend.service;

import com.example.sc40backend.model.Supplier;
import com.example.sc40backend.model.SupplierQualification;
import com.example.sc40backend.store.DataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class SupplierService {

    @Autowired
    private DataStore dataStore;

    public Supplier createSupplier(Supplier supplier) {
        long id = dataStore.getNextSupplierId();
        supplier.setId(id);
        supplier.setBlacklisted(false);
        supplier.setDepositAccountBalance(BigDecimal.ZERO);
        supplier.setCreatedAt(LocalDateTime.now());
        supplier.setUpdatedAt(LocalDateTime.now());
        dataStore.getSuppliers().put(id, supplier);
        return supplier;
    }

    public Optional<Supplier> getSupplierById(Long id) {
        return Optional.ofNullable(dataStore.getSuppliers().get(id));
    }

    public List<Supplier> getAllSuppliers() {
        return dataStore.getAllSuppliers();
    }

    public Supplier updateSupplier(Long id, Supplier supplier) {
        Supplier existingSupplier = dataStore.getSuppliers().get(id);
        if (existingSupplier == null) {
            throw new RuntimeException("Supplier not found");
        }
        existingSupplier.setName(supplier.getName());
        existingSupplier.setCreditCode(supplier.getCreditCode());
        existingSupplier.setContactPerson(supplier.getContactPerson());
        existingSupplier.setContactPhone(supplier.getContactPhone());
        existingSupplier.setAddress(supplier.getAddress());
        existingSupplier.setQualification(supplier.getQualification());
        existingSupplier.setUpdatedAt(LocalDateTime.now());
        return existingSupplier;
    }

    public void deleteSupplier(Long id) {
        dataStore.getSuppliers().remove(id);
    }

    public void addToBlacklist(Long id, String reason) {
        Supplier supplier = dataStore.getSuppliers().get(id);
        if (supplier == null) {
            throw new RuntimeException("Supplier not found");
        }
        supplier.setBlacklisted(true);
        supplier.setBlacklistReason(reason);
        supplier.setBlacklistTime(LocalDateTime.now());
        supplier.setUpdatedAt(LocalDateTime.now());
    }

    public void removeFromBlacklist(Long id) {
        Supplier supplier = dataStore.getSuppliers().get(id);
        if (supplier == null) {
            throw new RuntimeException("Supplier not found");
        }
        supplier.setBlacklisted(false);
        supplier.setBlacklistReason(null);
        supplier.setBlacklistTime(null);
        supplier.setUpdatedAt(LocalDateTime.now());
    }

    public void topUpDepositAccount(Long id, BigDecimal amount) {
        Supplier supplier = dataStore.getSuppliers().get(id);
        if (supplier == null) {
            throw new RuntimeException("Supplier not found");
        }
        supplier.setDepositAccountBalance(supplier.getDepositAccountBalance().add(amount));
        supplier.setUpdatedAt(LocalDateTime.now());
    }

    public boolean checkQualification(Long supplierId, SupplierQualification requiredQualification) {
        Supplier supplier = dataStore.getSuppliers().get(supplierId);
        if (supplier == null) {
            return false;
        }
        if (supplier.getQualification() == null) {
            return false;
        }
        return supplier.getQualification().compareTo(requiredQualification) >= 0;
    }

    public boolean isBlacklisted(Long supplierId) {
        Supplier supplier = dataStore.getSuppliers().get(supplierId);
        if (supplier == null) {
            return false;
        }
        return supplier.isBlacklisted();
    }
}
package com.example.sc40backend.controller;

import com.example.sc40backend.dto.ApiResponse;
import com.example.sc40backend.model.Supplier;
import com.example.sc40backend.service.SupplierService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/suppliers")
@CrossOrigin(origins = "http://localhost:3001")
public class SupplierController {

    @Autowired
    private SupplierService supplierService;

    @PostMapping
    public ApiResponse<Supplier> createSupplier(@RequestBody Supplier supplier) {
        try {
            Supplier createdSupplier = supplierService.createSupplier(supplier);
            return ApiResponse.success("供应商创建成功", createdSupplier);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public ApiResponse<Supplier> getSupplierById(@PathVariable Long id) {
        return supplierService.getSupplierById(id)
                .map(supplier -> ApiResponse.success(supplier))
                .orElse(ApiResponse.error("供应商不存在"));
    }

    @GetMapping
    public ApiResponse<List<Supplier>> getAllSuppliers() {
        List<Supplier> suppliers = supplierService.getAllSuppliers();
        return ApiResponse.success(suppliers);
    }

    @PutMapping("/{id}")
    public ApiResponse<Supplier> updateSupplier(@PathVariable Long id, @RequestBody Supplier supplier) {
        try {
            Supplier updatedSupplier = supplierService.updateSupplier(id, supplier);
            return ApiResponse.success("供应商更新成功", updatedSupplier);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteSupplier(@PathVariable Long id) {
        try {
            supplierService.deleteSupplier(id);
            return ApiResponse.success("供应商删除成功", null);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PostMapping("/{id}/blacklist")
    public ApiResponse<Void> addToBlacklist(@PathVariable Long id, @RequestBody Map<String, String> body) {
        try {
            String reason = body.get("reason");
            supplierService.addToBlacklist(id, reason);
            return ApiResponse.success("已加入黑名单", null);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}/blacklist")
    public ApiResponse<Void> removeFromBlacklist(@PathVariable Long id) {
        try {
            supplierService.removeFromBlacklist(id);
            return ApiResponse.success("已移出黑名单", null);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PostMapping("/{id}/topup")
    public ApiResponse<Void> topUpDepositAccount(@PathVariable Long id, @RequestBody Map<String, BigDecimal> body) {
        try {
            BigDecimal amount = body.get("amount");
            supplierService.topUpDepositAccount(id, amount);
            return ApiResponse.success("充值成功", null);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
}
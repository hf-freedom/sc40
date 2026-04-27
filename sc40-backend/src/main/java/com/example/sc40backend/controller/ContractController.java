package com.example.sc40backend.controller;

import com.example.sc40backend.dto.ApiResponse;
import com.example.sc40backend.model.Contract;
import com.example.sc40backend.service.ContractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/contracts")
@CrossOrigin(origins = "http://localhost:3001")
public class ContractController {

    @Autowired
    private ContractService contractService;

    @GetMapping
    public ApiResponse<List<Contract>> getAllContracts() {
        List<Contract> contracts = contractService.getAllContracts();
        return ApiResponse.success(contracts);
    }

    @PostMapping("/create/{projectId}")
    public ApiResponse<Contract> createContract(@PathVariable Long projectId) {
        try {
            Contract contract = contractService.createContract(projectId);
            return ApiResponse.success("合同创建成功", contract);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public ApiResponse<Contract> getContractById(@PathVariable Long id) {
        Optional<Contract> contract = contractService.getContractById(id);
        return contract
                .map(c -> ApiResponse.success(c))
                .orElse(ApiResponse.error("合同不存在"));
    }

    @GetMapping("/project/{projectId}")
    public ApiResponse<Contract> getContractByProjectId(@PathVariable Long projectId) {
        Optional<Contract> contract = contractService.getContractByProjectId(projectId);
        return contract
                .map(c -> ApiResponse.success(c))
                .orElse(ApiResponse.error("该项目暂无合同"));
    }

    @GetMapping("/supplier/{supplierId}")
    public ApiResponse<List<Contract>> getContractsBySupplierId(@PathVariable Long supplierId) {
        List<Contract> contracts = contractService.getContractsBySupplierId(supplierId);
        return ApiResponse.success(contracts);
    }

    @PostMapping("/{id}/sign")
    public ApiResponse<Contract> signContract(@PathVariable Long id, @RequestBody Map<String, String> body) {
        try {
            String content = body.get("content");
            Contract contract = contractService.signContract(id, content);
            return ApiResponse.success("合同签署成功", contract);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PostMapping("/{id}/reject")
    public ApiResponse<Contract> rejectContract(@PathVariable Long id, @RequestBody Map<String, String> body) {
        try {
            String reason = body.get("reason");
            Contract contract = contractService.rejectContract(id, reason);
            return ApiResponse.success("合同已拒签", contract);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/overdue")
    public ApiResponse<List<Contract>> getOverdueContracts() {
        List<Contract> contracts = contractService.getOverdueContracts();
        return ApiResponse.success(contracts);
    }
}
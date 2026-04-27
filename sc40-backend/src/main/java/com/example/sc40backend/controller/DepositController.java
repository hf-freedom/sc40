package com.example.sc40backend.controller;

import com.example.sc40backend.dto.ApiResponse;
import com.example.sc40backend.model.DepositOrder;
import com.example.sc40backend.service.DepositService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/deposits")
@CrossOrigin(origins = "http://localhost:3001")
public class DepositController {

    @Autowired
    private DepositService depositService;

    @GetMapping
    public ApiResponse<List<DepositOrder>> getAllDepositOrders() {
        List<DepositOrder> orders = depositService.getAllDepositOrders();
        return ApiResponse.success(orders);
    }

    @GetMapping("/{id}")
    public ApiResponse<DepositOrder> getDepositOrderById(@PathVariable Long id) {
        return depositService.getDepositOrderById(id)
                .map(order -> ApiResponse.success(order))
                .orElse(ApiResponse.error("保证金订单不存在"));
    }

    @GetMapping("/project/{projectId}")
    public ApiResponse<List<DepositOrder>> getDepositOrdersByProjectId(@PathVariable Long projectId) {
        List<DepositOrder> orders = depositService.getDepositOrdersByProjectId(projectId);
        return ApiResponse.success(orders);
    }

    @GetMapping("/supplier/{supplierId}")
    public ApiResponse<List<DepositOrder>> getDepositOrdersBySupplierId(@PathVariable Long supplierId) {
        List<DepositOrder> orders = depositService.getDepositOrdersBySupplierId(supplierId);
        return ApiResponse.success(orders);
    }

    @PostMapping("/{id}/pay")
    public ApiResponse<DepositOrder> payDeposit(@PathVariable Long id) {
        try {
            DepositOrder order = depositService.payDeposit(id);
            return ApiResponse.success("保证金缴纳成功", order);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PostMapping("/{id}/refund")
    public ApiResponse<DepositOrder> refundDeposit(@PathVariable Long id, @RequestBody Map<String, String> body) {
        try {
            String reason = body.getOrDefault("reason", "保证金退还");
            DepositOrder order = depositService.refundDeposit(id, reason);
            return ApiResponse.success("保证金退还成功", order);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PostMapping("/{id}/forfeit")
    public ApiResponse<DepositOrder> forfeitDeposit(@PathVariable Long id) {
        try {
            DepositOrder order = depositService.forfeitDeposit(id);
            return ApiResponse.success("保证金已没收", order);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/overdue")
    public ApiResponse<List<DepositOrder>> getOverdueDepositOrders() {
        List<DepositOrder> orders = depositService.getOverdueDepositOrders();
        return ApiResponse.success(orders);
    }
}
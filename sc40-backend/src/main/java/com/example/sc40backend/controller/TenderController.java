package com.example.sc40backend.controller;

import com.example.sc40backend.dto.ApiResponse;
import com.example.sc40backend.model.Tender;
import com.example.sc40backend.service.TenderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tenders")
@CrossOrigin(origins = "http://localhost:3001")
public class TenderController {

    @Autowired
    private TenderService tenderService;

    @PostMapping("/register")
    public ApiResponse<Tender> registerForProject(@RequestBody Map<String, Long> body) {
        try {
            Long projectId = body.get("projectId");
            Long supplierId = body.get("supplierId");
            Tender tender = tenderService.registerForProject(projectId, supplierId);
            return ApiResponse.success("报名成功", tender);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public ApiResponse<Tender> getTenderById(@PathVariable Long id) {
        return tenderService.getTenderById(id)
                .map(tender -> ApiResponse.success(tender))
                .orElse(ApiResponse.error("投标不存在"));
    }

    @GetMapping("/project/{projectId}")
    public ApiResponse<List<Tender>> getTendersByProjectId(@PathVariable Long projectId) {
        List<Tender> tenders = tenderService.getTendersByProjectId(projectId);
        return ApiResponse.success(tenders);
    }

    @GetMapping("/supplier/{supplierId}")
    public ApiResponse<List<Tender>> getTendersBySupplierId(@PathVariable Long supplierId) {
        List<Tender> tenders = tenderService.getTendersBySupplierId(supplierId);
        return ApiResponse.success(tenders);
    }

    @PostMapping("/{id}/submit")
    public ApiResponse<Tender> submitTender(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        try {
            String tenderFile = (String) body.get("tenderFile");
            BigDecimal quotedPrice = new BigDecimal(body.get("quotedPrice").toString());
            Tender tender = tenderService.submitTender(id, tenderFile, quotedPrice);
            return ApiResponse.success("投标文件提交成功", tender);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/update")
    public ApiResponse<Tender> updateTender(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        try {
            String tenderFile = (String) body.get("tenderFile");
            BigDecimal quotedPrice = body.get("quotedPrice") != null 
                    ? new BigDecimal(body.get("quotedPrice").toString()) 
                    : null;
            Tender tender = tenderService.updateTender(id, tenderFile, quotedPrice);
            return ApiResponse.success("投标文件更新成功", tender);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
}
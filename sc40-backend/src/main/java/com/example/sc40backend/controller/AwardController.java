package com.example.sc40backend.controller;

import com.example.sc40backend.dto.ApiResponse;
import com.example.sc40backend.model.Tender;
import com.example.sc40backend.service.AwardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/awards")
@CrossOrigin(origins = "http://localhost:3001")
public class AwardController {

    @Autowired
    private AwardService awardService;

    @PostMapping("/award/{projectId}")
    public ApiResponse<Tender> award(@PathVariable Long projectId) {
        try {
            Tender winner = awardService.award(projectId);
            return ApiResponse.success("中标结果已确定", winner);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/winner/{projectId}")
    public ApiResponse<Tender> getWinnerTender(@PathVariable Long projectId) {
        Optional<Tender> winner = awardService.getWinnerTender(projectId);
        return winner
                .map(tender -> ApiResponse.success(tender))
                .orElse(ApiResponse.error("尚未确定中标供应商"));
    }
}
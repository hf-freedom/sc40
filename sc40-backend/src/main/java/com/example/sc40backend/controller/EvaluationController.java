package com.example.sc40backend.controller;

import com.example.sc40backend.dto.ApiResponse;
import com.example.sc40backend.model.Evaluation;
import com.example.sc40backend.model.Tender;
import com.example.sc40backend.service.EvaluationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/evaluations")
@CrossOrigin(origins = "http://localhost:3001")
public class EvaluationController {

    @Autowired
    private EvaluationService evaluationService;

    @PostMapping("/evaluate")
    public ApiResponse<Evaluation> evaluate(@RequestBody Map<String, Object> body) {
        try {
            Long tenderId = Long.valueOf(body.get("tenderId").toString());
            String judgeName = (String) body.get("judgeName");
            BigDecimal priceScore = new BigDecimal(body.get("priceScore").toString());
            BigDecimal techScore = new BigDecimal(body.get("techScore").toString());
            BigDecimal businessScore = new BigDecimal(body.get("businessScore").toString());

            Evaluation evaluation = evaluationService.evaluate(
                    tenderId, judgeName, priceScore, techScore, businessScore
            );
            return ApiResponse.success("评分完成", evaluation);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public ApiResponse<Evaluation> getEvaluationById(@PathVariable Long id) {
        return evaluationService.getEvaluationById(id)
                .map(evaluation -> ApiResponse.success(evaluation))
                .orElse(ApiResponse.error("评标记录不存在"));
    }

    @GetMapping("/project/{projectId}")
    public ApiResponse<List<Evaluation>> getEvaluationsByProjectId(@PathVariable Long projectId) {
        List<Evaluation> evaluations = evaluationService.getEvaluationsByProjectId(projectId);
        return ApiResponse.success(evaluations);
    }

    @GetMapping("/tender/{tenderId}")
    public ApiResponse<List<Evaluation>> getEvaluationsByTenderId(@PathVariable Long tenderId) {
        List<Evaluation> evaluations = evaluationService.getEvaluationsByTenderId(tenderId);
        return ApiResponse.success(evaluations);
    }

    @GetMapping("/sorted-tenders/{projectId}")
    public ApiResponse<List<Tender>> getSortedTendersByScore(@PathVariable Long projectId) {
        List<Tender> tenders = evaluationService.getSortedTendersByScore(projectId);
        return ApiResponse.success(tenders);
    }

    @GetMapping("/average-score/{tenderId}")
    public ApiResponse<BigDecimal> getAverageScore(@PathVariable Long tenderId) {
        BigDecimal score = evaluationService.getAverageScore(tenderId);
        return ApiResponse.success(score);
    }
}
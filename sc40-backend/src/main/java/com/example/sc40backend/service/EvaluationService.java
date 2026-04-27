package com.example.sc40backend.service;

import com.example.sc40backend.model.*;
import com.example.sc40backend.store.DataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class EvaluationService {

    @Autowired
    private DataStore dataStore;

    @Autowired
    private ProjectService projectService;

    @Autowired
    private TenderService tenderService;

    public Evaluation evaluate(Long tenderId, String judgeName, BigDecimal priceScore,
                               BigDecimal techScore, BigDecimal businessScore) {
        Tender tender = tenderService.getTenderById(tenderId)
                .orElseThrow(() -> new RuntimeException("Tender not found"));

        if (tender.getStatus() != TenderStatus.TENDER_SUBMITTED) {
            throw new RuntimeException("Tender not submitted yet");
        }

        Project project = projectService.getProjectById(tender.getProjectId())
                .orElseThrow(() -> new RuntimeException("Project not found"));

        if (project.getStatus() != ProjectStatus.EVALUATION) {
            throw new RuntimeException("Project is not in evaluation status");
        }

        EvaluationRule rule = project.getEvaluationRule();
        if (rule == null) {
            throw new RuntimeException("Evaluation rule not set for project");
        }

        if (priceScore.compareTo(BigDecimal.ZERO) < 0 || priceScore.compareTo(new BigDecimal("100")) > 0) {
            throw new RuntimeException("Price score must be between 0 and 100");
        }
        if (techScore.compareTo(BigDecimal.ZERO) < 0 || techScore.compareTo(new BigDecimal("100")) > 0) {
            throw new RuntimeException("Tech score must be between 0 and 100");
        }
        if (businessScore.compareTo(BigDecimal.ZERO) < 0 || businessScore.compareTo(new BigDecimal("100")) > 0) {
            throw new RuntimeException("Business score must be between 0 and 100");
        }

        BigDecimal totalScore = calculateTotalScore(priceScore, techScore, businessScore, rule);

        Evaluation evaluation = new Evaluation();
        long id = dataStore.getNextEvaluationId();
        evaluation.setId(id);
        evaluation.setTenderId(tenderId);
        evaluation.setProjectId(project.getId());
        evaluation.setJudgeName(judgeName);
        evaluation.setPriceScore(priceScore);
        evaluation.setTechScore(techScore);
        evaluation.setBusinessScore(businessScore);
        evaluation.setTotalScore(totalScore);
        evaluation.setEvaluateTime(LocalDateTime.now());

        dataStore.getEvaluations().put(id, evaluation);

        tender.setStatus(TenderStatus.EVALUATED);
        tender.setUpdatedAt(LocalDateTime.now());

        return evaluation;
    }

    private BigDecimal calculateTotalScore(BigDecimal priceScore, BigDecimal techScore,
                                            BigDecimal businessScore, EvaluationRule rule) {
        BigDecimal weightedPrice = priceScore.multiply(rule.getPriceWeight())
                .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
        BigDecimal weightedTech = techScore.multiply(rule.getTechWeight())
                .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
        BigDecimal weightedBusiness = businessScore.multiply(rule.getBusinessWeight())
                .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);

        return weightedPrice.add(weightedTech).add(weightedBusiness);
    }

    public Optional<Evaluation> getEvaluationById(Long id) {
        return Optional.ofNullable(dataStore.getEvaluations().get(id));
    }

    public List<Evaluation> getEvaluationsByProjectId(Long projectId) {
        return dataStore.getAllEvaluations().stream()
                .filter(e -> e.getProjectId().equals(projectId))
                .collect(Collectors.toList());
    }

    public List<Evaluation> getEvaluationsByTenderId(Long tenderId) {
        return dataStore.getAllEvaluations().stream()
                .filter(e -> e.getTenderId().equals(tenderId))
                .collect(Collectors.toList());
    }

    public List<Tender> getSortedTendersByScore(Long projectId) {
        List<Tender> tenders = tenderService.getTendersByProjectId(projectId);

        return tenders.stream()
                .filter(t -> t.getStatus() == TenderStatus.EVALUATED)
                .sorted(Comparator.comparing(
                        tender -> getAverageScore(tender.getId()),
                        Comparator.reverseOrder()
                ))
                .collect(Collectors.toList());
    }

    public BigDecimal getAverageScore(Long tenderId) {
        List<Evaluation> evaluations = getEvaluationsByTenderId(tenderId);
        if (evaluations.isEmpty()) {
            return BigDecimal.ZERO;
        }

        BigDecimal total = evaluations.stream()
                .map(Evaluation::getTotalScore)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return total.divide(new BigDecimal(evaluations.size()), 2, RoundingMode.HALF_UP);
    }
}
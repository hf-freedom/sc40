package com.example.sc40backend.service;

import com.example.sc40backend.model.*;
import com.example.sc40backend.store.DataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class AwardService {

    @Autowired
    private DataStore dataStore;

    @Autowired
    private ProjectService projectService;

    @Autowired
    private EvaluationService evaluationService;

    @Autowired
    private DepositService depositService;

    public Tender award(Long projectId) {
        Project project = projectService.getProjectById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found"));

        if (project.getStatus() != ProjectStatus.EVALUATION) {
            throw new RuntimeException("Project is not in evaluation status");
        }

        List<Tender> sortedTenders = evaluationService.getSortedTendersByScore(projectId);

        if (sortedTenders.isEmpty()) {
            throw new RuntimeException("No evaluated tenders found");
        }

        Tender winner = sortedTenders.get(0);

        winner.setStatus(TenderStatus.WON);
        winner.setUpdatedAt(LocalDateTime.now());

        project.setStatus(ProjectStatus.AWARDED);
        project.setWinnerTenderId(winner.getId());
        project.setUpdatedAt(LocalDateTime.now());

        for (int i = 1; i < sortedTenders.size(); i++) {
            Tender loser = sortedTenders.get(i);
            loser.setStatus(TenderStatus.LOST);
            loser.setUpdatedAt(LocalDateTime.now());

            DepositOrder depositOrder = dataStore.getDepositOrders().get(loser.getDepositOrderId());
            if (depositOrder != null && depositOrder.getStatus() == DepositStatus.PAID) {
                depositService.refundDeposit(depositOrder.getId(), "未中标保证金退还");
            }
        }

        return winner;
    }

    public Optional<Tender> getWinnerTender(Long projectId) {
        Project project = projectService.getProjectById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found"));

        if (project.getWinnerTenderId() == null) {
            return Optional.empty();
        }

        return dataStore.getTenders().entrySet().stream()
                .filter(e -> e.getValue().getId().equals(project.getWinnerTenderId()))
                .map(e -> e.getValue())
                .findFirst();
    }
}
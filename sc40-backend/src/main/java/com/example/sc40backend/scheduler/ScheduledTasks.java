package com.example.sc40backend.scheduler;

import com.example.sc40backend.model.Contract;
import com.example.sc40backend.model.DepositOrder;
import com.example.sc40backend.model.Tender;
import com.example.sc40backend.model.TenderStatus;
import com.example.sc40backend.service.ContractService;
import com.example.sc40backend.service.DepositService;
import com.example.sc40backend.store.DataStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ScheduledTasks {

    private static final Logger logger = LoggerFactory.getLogger(ScheduledTasks.class);

    @Autowired
    private DepositService depositService;

    @Autowired
    private ContractService contractService;

    @Autowired
    private DataStore dataStore;

    @Scheduled(fixedRate = 60000)
    public void scanOverdueDepositOrders() {
        logger.info("开始扫描超期未缴保证金订单...");

        List<DepositOrder> overdueOrders = depositService.getOverdueDepositOrders();

        for (DepositOrder order : overdueOrders) {
            logger.warn("发现超期未缴保证金订单: 订单ID={}, 供应商ID={}, 项目ID={}",
                    order.getId(), order.getSupplierId(), order.getProjectId());

            Tender tender = dataStore.getTenders().get(order.getTenderId());
            if (tender != null) {
                tender.setStatus(TenderStatus.DISQUALIFIED);
                logger.warn("投标已被取消资格: 投标ID={}", tender.getId());
            }
        }

        logger.info("超期未缴保证金订单扫描完成，共处理 {} 条", overdueOrders.size());
    }

    @Scheduled(fixedRate = 60000)
    public void scanOverdueContracts() {
        logger.info("开始扫描超期未签合同...");

        List<Contract> overdueContracts = contractService.getOverdueContracts();

        for (Contract contract : overdueContracts) {
            logger.warn("发现超期未签合同: 合同ID={}, 供应商ID={}, 项目ID={}",
                    contract.getId(), contract.getSupplierId(), contract.getProjectId());

            contractService.expireContract(contract.getId());
        }

        logger.info("超期未签合同扫描完成，共处理 {} 条", overdueContracts.size());
    }
}
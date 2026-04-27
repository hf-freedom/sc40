package com.example.sc40backend.model;

import java.math.BigDecimal;

public class EvaluationRule {
    private BigDecimal priceWeight;
    private BigDecimal techWeight;
    private BigDecimal businessWeight;
    private String priceRule;
    private String techRule;
    private String businessRule;

    public BigDecimal getPriceWeight() {
        return priceWeight;
    }

    public void setPriceWeight(BigDecimal priceWeight) {
        this.priceWeight = priceWeight;
    }

    public BigDecimal getTechWeight() {
        return techWeight;
    }

    public void setTechWeight(BigDecimal techWeight) {
        this.techWeight = techWeight;
    }

    public BigDecimal getBusinessWeight() {
        return businessWeight;
    }

    public void setBusinessWeight(BigDecimal businessWeight) {
        this.businessWeight = businessWeight;
    }

    public String getPriceRule() {
        return priceRule;
    }

    public void setPriceRule(String priceRule) {
        this.priceRule = priceRule;
    }

    public String getTechRule() {
        return techRule;
    }

    public void setTechRule(String techRule) {
        this.techRule = techRule;
    }

    public String getBusinessRule() {
        return businessRule;
    }

    public void setBusinessRule(String businessRule) {
        this.businessRule = businessRule;
    }
}
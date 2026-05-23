package com.example.mobicommobile.models;

public class MonthlyBalanceModel {

    private String id;

    private String month;

    private double salesUsd;
    private double salesUzs;

    private double submissionUsd;
    private double submissionUzs;

    private double reconRate;

    private double finalDebtUzs;

    private String status;

    private long createdAt;

    public MonthlyBalanceModel() {
    }

    public MonthlyBalanceModel(
            String month,
            double salesUsd,
            double salesUzs,
            double submissionUsd,
            double submissionUzs,
            double reconRate,
            double finalDebtUzs,
            String status,
            long createdAt
    ) {
        this.month = month;
        this.salesUsd = salesUsd;
        this.salesUzs = salesUzs;
        this.submissionUsd = submissionUsd;
        this.submissionUzs = submissionUzs;
        this.reconRate = reconRate;
        this.finalDebtUzs = finalDebtUzs;
        this.status = status;
        this.createdAt = createdAt;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getMonth() {
        return month;
    }

    public double getSalesUsd() {
        return salesUsd;
    }

    public double getSalesUzs() {
        return salesUzs;
    }

    public double getSubmissionUsd() {
        return submissionUsd;
    }

    public double getSubmissionUzs() {
        return submissionUzs;
    }

    public double getReconRate() {
        return reconRate;
    }

    public double getFinalDebtUzs() {
        return finalDebtUzs;
    }

    public String getStatus() {
        return status;
    }

    public long getCreatedAt() {
        return createdAt;
    }
}
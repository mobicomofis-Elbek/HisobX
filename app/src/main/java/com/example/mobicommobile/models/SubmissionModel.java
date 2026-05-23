package com.example.mobicommobile.models;

public class SubmissionModel {

    public SubmissionModel(String id, String date, double usdAmount, double uzsAmount, double externalRate,
                           double uzsToUsd, double totalUsd, String note, String createdBy, long createdAt, boolean reconciled) {
        this.id = id;
        this.date = date;
        this.usdAmount = usdAmount;
        this.uzsAmount = uzsAmount;
        this.externalRate = externalRate;
        this.uzsToUsd = uzsToUsd;
        this.totalUsd = totalUsd;
        this.note = note;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
        this.reconciled = reconciled;
    }

    private String id;
    private String date;

    private double usdAmount;
    private double uzsAmount;

    public boolean isReconciled() {
        return reconciled;
    }

    public void setReconciled(boolean reconciled) {
        this.reconciled = reconciled;
    }

    private boolean reconciled;
    // External real exchange rate
    private double externalRate;

    private double uzsToUsd;
    private double totalUsd;

    private String note;

    private String createdBy;
    private long createdAt;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public double getUsdAmount() {
        return usdAmount;
    }

    public void setUsdAmount(double usdAmount) {
        this.usdAmount = usdAmount;
    }

    public double getUzsAmount() {
        return uzsAmount;
    }

    public void setUzsAmount(double uzsAmount) {
        this.uzsAmount = uzsAmount;
    }

    public double getExternalRate() {
        return externalRate;
    }

    public void setExternalRate(double externalRate) {
        this.externalRate = externalRate;
    }

    public double getUzsToUsd() {
        return uzsToUsd;
    }

    public void setUzsToUsd(double uzsToUsd) {
        this.uzsToUsd = uzsToUsd;
    }

    public double getTotalUsd() {
        return totalUsd;
    }

    public void setTotalUsd(double totalUsd) {
        this.totalUsd = totalUsd;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public SubmissionModel() {
    }

    public double calculateUzsToUsd() {
        if (externalRate == 0) return 0;
        return uzsAmount / externalRate;
    }

    public double calculateTotalUsd() {
        return usdAmount + calculateUzsToUsd();
    }

    public void refreshCalculatedFields() {
        this.uzsToUsd = calculateUzsToUsd();
        this.totalUsd = calculateTotalUsd();
    }
}
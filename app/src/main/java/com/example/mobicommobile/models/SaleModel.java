
package com.example.mobicommobile.models;

public class SaleModel {
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }
    public boolean isReconciled() {
        return reconciled;
    }

    public void setReconciled(boolean reconciled) {
        this.reconciled = reconciled;
    }

    private String id;
    private String date;



    private boolean reconciled;
    private double usdAmount;
    private double uzsAmount;

    private double internalRate;

    private double uzsToUsd;
    private double totalUsd;

    private String note;

    private String createdBy;
    private long createdAt;

    public SaleModel() {
    }

    public double calculateUzsToUsd() {
        if (internalRate == 0) return 0;
        return uzsAmount / internalRate;
    }

    public double calculateTotalUsd() {
        return usdAmount + calculateUzsToUsd();
    }

    public void refreshCalculatedFields() {
        this.uzsToUsd = calculateUzsToUsd();
        this.totalUsd = calculateTotalUsd();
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

    public double getInternalRate() {
        return internalRate;
    }

    public void setInternalRate(double internalRate) {
        this.internalRate = internalRate;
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
}
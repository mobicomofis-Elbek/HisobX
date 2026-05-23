package com.example.mobicommobile.models;

public class CarryOverModel {

    private double carryAmountUzs;

    private long createdAt;

    public CarryOverModel() {
    }

    public CarryOverModel(
            double carryAmountUzs,
            long createdAt
    ) {
        this.carryAmountUzs = carryAmountUzs;
        this.createdAt = createdAt;
    }

    public double getCarryAmountUzs() {
        return carryAmountUzs;
    }

    public long getCreatedAt() {
        return createdAt;
    }
}
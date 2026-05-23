package com.example.mobicommobile.models;

public class DailyRateModel {
    public String date;
    public String storeId;
    public double salesUsd;
    public double salesUzs;
    public double rate;
    public double totalUsdEquivalent;

    // Firebase Firestore uchun bo'sh konstruktor shart
    public DailyRateModel() {}

    public DailyRateModel(String date, String storeId, double salesUsd, double salesUzs, double rate) {
        this.date = date;
        this.storeId = storeId;
        this.salesUsd = salesUsd;
        this.salesUzs = salesUzs;
        this.rate = rate;

        // Asosiy mantiq: So'mni kursga bo'lib dollarga aylantiramiz va jami dollarni topamiz
        this.totalUsdEquivalent = salesUsd + (salesUzs / rate);
    }
}
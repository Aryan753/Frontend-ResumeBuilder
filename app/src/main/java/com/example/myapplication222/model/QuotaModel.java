package com.example.myapplication222.model;

import com.google.gson.annotations.SerializedName;
public class QuotaModel {
    @SerializedName("freeRemaining") private int freeRemaining;
    @SerializedName("dailyLimit") private int dailyLimit;
    @SerializedName("pricePerResume") private int pricePerResume;
    @SerializedName("currency") private String currency;
    public int getFreeRemaining() { return freeRemaining; }
    public int getDailyLimit() { return dailyLimit; }
    public int getPricePerResume() { return pricePerResume; }
    public String getCurrency() { return currency; }
}

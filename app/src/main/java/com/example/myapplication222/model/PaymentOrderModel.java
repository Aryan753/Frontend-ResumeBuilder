package com.example.myapplication222.model;

import com.google.gson.annotations.SerializedName;
public class PaymentOrderModel {
    @SerializedName("orderId") private String orderId;
    @SerializedName("amount") private long amount;
    @SerializedName("currency") private String currency;
    @SerializedName("keyId") private String keyId;
    @SerializedName("resumeId") private String resumeId;
    public String getOrderId() { return orderId; }
    public long getAmount() { return amount; }
    public String getCurrency() { return currency; }
    public String getKeyId() { return keyId; }
    public String getResumeId() { return resumeId; }
}

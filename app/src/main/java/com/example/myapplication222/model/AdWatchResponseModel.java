package com.example.myapplication222.model;

import com.google.gson.annotations.SerializedName;
public class AdWatchResponseModel {
    @SerializedName("resumeUnlocked") private boolean resumeUnlocked;
    @SerializedName("adUnlockedResumesRemaining") private int adUnlockedResumesRemaining;
    @SerializedName("message") private String message;
    public boolean isResumeUnlocked() { return resumeUnlocked; }
    public int getAdUnlockedResumesRemaining() { return adUnlockedResumesRemaining; }
    public String getMessage() { return message; }
}

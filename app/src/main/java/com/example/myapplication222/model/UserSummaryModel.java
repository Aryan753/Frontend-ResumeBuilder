package com.example.myapplication222.model;

import com.google.gson.annotations.SerializedName;

public class UserSummaryModel {
    @SerializedName("id") private String id;
    @SerializedName("name") private String name;
    @SerializedName("email") private String email;
    @SerializedName("totalResumes") private int totalResumes;
    @SerializedName("totalPaid") private double totalPaid;
    @SerializedName("joinedDate") private String joinedDate;
    @SerializedName("lastSeen") private String lastSeen;
    @SerializedName("active") private boolean active;
    public String getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public int getTotalResumes() { return totalResumes; }
    public double getTotalPaid() { return totalPaid; }
    public String getJoinedDate() { return joinedDate; }
    public String getLastSeen() { return lastSeen; }
    public boolean isActive() { return active; }
}

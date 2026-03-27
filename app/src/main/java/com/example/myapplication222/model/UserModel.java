package com.example.myapplication222.model;

import com.google.gson.annotations.SerializedName;
public class UserModel {
    @SerializedName("id") private String id;
    @SerializedName("name") private String name;
    @SerializedName("email") private String email;
    @SerializedName("phone") private String phone;
    @SerializedName("profilePicture") private String profilePicture;
    @SerializedName("dailyFreeResumesUsed") private int dailyFreeResumesUsed;
    @SerializedName("freeResumesRemaining") private int freeResumesRemaining;
    @SerializedName("role") private String role;
    public String getRole() { return role; }
    public String getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getProfilePicture() { return profilePicture; }
    public int getFreeResumesRemaining() { return freeResumesRemaining; }
    public void setName(String n) { this.name = n; }
    public void setPhone(String p) { this.phone = p; }
}


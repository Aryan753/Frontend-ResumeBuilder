package com.example.myapplication222.model;

import com.google.gson.annotations.SerializedName;
public class AuthResponse {
    @SerializedName("accessToken")  private String accessToken;
    @SerializedName("refreshToken") private String refreshToken;
    @SerializedName("user")         private UserModel user;
    public String getAccessToken()  { return accessToken; }
    public String getRefreshToken() { return refreshToken; }
    public UserModel getUser()      { return user; }
}

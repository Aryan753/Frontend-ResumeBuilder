package com.example.myapplication222.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;
public class AdminDashboardModel {
    @SerializedName("totalUsers") private long totalUsers;
    @SerializedName("activeUsersToday") private long activeUsersToday;
    @SerializedName("newUsersToday") private long newUsersToday;
    @SerializedName("newUsersThisWeek") private long newUsersThisWeek;
    @SerializedName("newUsersThisMonth") private long newUsersThisMonth;
    @SerializedName("totalResumes") private long totalResumes;
    @SerializedName("totalRevenue") private double totalRevenue;
    @SerializedName("revenueToday") private double revenueToday;
    @SerializedName("revenueThisWeek") private double revenueThisWeek;
    @SerializedName("revenueThisMonth") private double revenueThisMonth;
    @SerializedName("totalAdsWatched") private long totalAdsWatched;
    @SerializedName("adsWatchedToday") private long adsWatchedToday;
    @SerializedName("last7Days") private List<DailyStatModel> last7Days;
    @SerializedName("topUsers") private List<UserSummaryModel> topUsers;

    public long getTotalUsers() { return totalUsers; }
    public long getActiveUsersToday() { return activeUsersToday; }
    public long getNewUsersToday() { return newUsersToday; }
    public long getNewUsersThisWeek() { return newUsersThisWeek; }
    public long getNewUsersThisMonth() { return newUsersThisMonth; }
    public long getTotalResumes() { return totalResumes; }
    public double getTotalRevenue() { return totalRevenue; }
    public double getRevenueToday() { return revenueToday; }
    public double getRevenueThisWeek() { return revenueThisWeek; }
    public double getRevenueThisMonth() { return revenueThisMonth; }
    public long getTotalAdsWatched() { return totalAdsWatched; }
    public long getAdsWatchedToday() { return adsWatchedToday; }
    public List<DailyStatModel> getLast7Days() { return last7Days; }
    public List<UserSummaryModel> getTopUsers() { return topUsers; }

    public static class DailyStatModel {
        @SerializedName("date") private String date;
        @SerializedName("newUsers") private int newUsers;
        @SerializedName("resumesCreated") private int resumesCreated;
        @SerializedName("adWatches") private int adWatches;
        @SerializedName("revenue") private double revenue;
        public String getDate() { return date; }
        public int getNewUsers() { return newUsers; }
        public int getResumesCreated() { return resumesCreated; }
        public int getAdWatches() { return adWatches; }
        public double getRevenue() { return revenue; }
    }


}

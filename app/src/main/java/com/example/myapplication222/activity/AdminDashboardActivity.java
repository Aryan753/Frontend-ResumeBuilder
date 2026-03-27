package com.example.myapplication222.activity;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.myapplication222.R;
import com.example.myapplication222.adaptar.AdminUserAdapter;
import com.example.myapplication222.api.ApiClient;
import com.example.myapplication222.model.AdminDashboardModel;
import com.example.myapplication222.model.ApiResponse;
import com.example.myapplication222.util.AppUtils;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class AdminDashboardActivity extends AppCompatActivity {

    // Stats cards
    private TextView tvTotalUsers, tvActiveToday, tvNewToday, tvNewWeek;
    private TextView tvTotalResumes, tvTotalRevenue, tvRevenueToday, tvAdsToday;
    private TextView tvRevenueWeek, tvRevenueMonth;

    // Chart area (simple text chart for now)
    private TextView tvLast7DaysChart;

    // Users list
    private RecyclerView rvUsers;
    private AdminUserAdapter userAdapter;
    private ProgressBar progressBar;
    private SwipeRefreshLayout swipeRefresh;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_deshboard);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Admin Dashboard");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        bindViews();
        loadDashboard();

        swipeRefresh.setOnRefreshListener(this::loadDashboard);
    }

    private void bindViews() {
        tvTotalUsers    = findViewById(R.id.tvTotalUsers);
        tvActiveToday   = findViewById(R.id.tvActiveToday);
        tvNewToday      = findViewById(R.id.tvNewToday);
        tvNewWeek       = findViewById(R.id.tvNewWeek);
        tvTotalResumes  = findViewById(R.id.tvTotalResumes);
        tvTotalRevenue  = findViewById(R.id.tvTotalRevenue);
        tvRevenueToday  = findViewById(R.id.tvRevenueToday);
        tvAdsToday      = findViewById(R.id.tvAdsToday);
        tvRevenueWeek   = findViewById(R.id.tvRevenueWeek);
        tvRevenueMonth  = findViewById(R.id.tvRevenueMonth);
        tvLast7DaysChart = findViewById(R.id.tvLast7DaysChart);
        progressBar     = findViewById(R.id.progressBar);
        swipeRefresh    = findViewById(R.id.swipeRefresh);
        rvUsers         = findViewById(R.id.rvUsers);

        userAdapter = new AdminUserAdapter(this, new java.util.ArrayList<>(),
                userId -> toggleUser(userId));
        rvUsers.setLayoutManager(new LinearLayoutManager(this));
        rvUsers.setAdapter(userAdapter);
    }

    private void loadDashboard() {
        progressBar.setVisibility(View.VISIBLE);

        ApiClient.getApiService(this).getAdminDashboard()
                .enqueue(new Callback<ApiResponse<AdminDashboardModel>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<AdminDashboardModel>> call,
                                           Response<ApiResponse<AdminDashboardModel>> response) {
                        progressBar.setVisibility(View.GONE);
                        swipeRefresh.setRefreshing(false);

                        if (response.isSuccessful() && response.body() != null
                                && response.body().isSuccess()) {
                            populateDashboard(response.body().getData());
                        } else {
                            AppUtils.showToast(AdminDashboardActivity.this, "Failed to load dashboard.");
                        }
                    }
                    @Override
                    public void onFailure(Call<ApiResponse<AdminDashboardModel>> call, Throwable t) {
                        progressBar.setVisibility(View.GONE);
                        swipeRefresh.setRefreshing(false);
                        AppUtils.showToast(AdminDashboardActivity.this, "Network error.");
                    }
                });
    }

    private void populateDashboard(AdminDashboardModel d) {
        if (d == null) return;

        tvTotalUsers.setText(String.valueOf(d.getTotalUsers()));
        tvActiveToday.setText(String.valueOf(d.getActiveUsersToday()));
        tvNewToday.setText(String.valueOf(d.getNewUsersToday()));
        tvNewWeek.setText(String.valueOf(d.getNewUsersThisWeek()));
        tvTotalResumes.setText(String.valueOf(d.getTotalResumes()));
        tvTotalRevenue.setText("₹" + String.format("%.2f", d.getTotalRevenue()));
        tvRevenueToday.setText("₹" + String.format("%.2f", d.getRevenueToday()));
        tvAdsToday.setText(String.valueOf(d.getAdsWatchedToday()));
        tvRevenueWeek.setText("₹" + String.format("%.2f", d.getRevenueThisWeek()));
        tvRevenueMonth.setText("₹" + String.format("%.2f", d.getRevenueThisMonth()));

        // Simple text-based chart for last 7 days
        if (d.getLast7Days() != null) {
            StringBuilder chart = new StringBuilder("📅 Last 7 Days:\n\n");
            for (AdminDashboardModel.DailyStatModel day : d.getLast7Days()) {
                chart.append(day.getDate()).append("  |  ")
                        .append("👤 ").append(day.getNewUsers()).append("  ")
                        .append("📄 ").append(day.getResumesCreated()).append("  ")
                        .append("📺 ").append(day.getAdWatches()).append("  ")
                        .append("₹").append(String.format("%.0f", day.getRevenue()))
                        .append("\n");
            }
            tvLast7DaysChart.setText(chart.toString());
        }

        // Top users
        if (d.getTopUsers() != null) {
            userAdapter.updateData(d.getTopUsers());
        }
    }

    private void toggleUser(String userId) {
        ApiClient.getApiService(this).toggleUserActive(userId)
                .enqueue(new Callback<ApiResponse<Void>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<Void>> call,
                                           Response<ApiResponse<Void>> response) {
                        AppUtils.showToast(AdminDashboardActivity.this, "User status updated.");
                        loadDashboard();
                    }
                    @Override
                    public void onFailure(Call<ApiResponse<Void>> call, Throwable t) {
                        AppUtils.showToast(AdminDashboardActivity.this, "Failed to update user.");
                    }
                });
    }

    @Override
    public boolean onSupportNavigateUp() { finish(); return true; }
}


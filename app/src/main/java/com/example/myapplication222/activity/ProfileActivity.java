package com.example.myapplication222.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication222.R;
import com.example.myapplication222.api.ApiClient;
import com.example.myapplication222.model.ApiResponse;
import com.example.myapplication222.model.UserModel;
import com.example.myapplication222.util.AppUtils;
import com.example.myapplication222.util.SessionManager;


import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileActivity extends AppCompatActivity {

    private EditText etName, etPhone;
    private TextView tvEmail, tvQuota, tvAdCredits;
    private Button btnSave, btnLogout, btnAdmin;
    private ProgressBar progressBar;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("My Profile");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        sessionManager = new SessionManager(this);
        etName      = findViewById(R.id.etName);
        etPhone     = findViewById(R.id.etPhone);
        tvEmail     = findViewById(R.id.tvEmail);
        tvQuota     = findViewById(R.id.tvQuota);
        tvAdCredits = findViewById(R.id.tvAdCredits);
        btnSave     = findViewById(R.id.btnSave);
        btnLogout   = findViewById(R.id.btnLogout);
        btnAdmin    = findViewById(R.id.btnAdmin);
        progressBar = findViewById(R.id.progressBar);

        etName.setText(sessionManager.getUserName());
        etPhone.setText(sessionManager.getUserPhone());
        tvEmail.setText(sessionManager.getUserEmail());

        int remaining = sessionManager.getFreeRemaining();
        int adCredits = sessionManager.getAdCredits();
        tvQuota.setText("Free resumes today: " + remaining + " / 2  |  Watch ad to unlock more");
        tvAdCredits.setText("Ad-unlocked credits: " + adCredits + "  (watch ad for +1 free)");

        // Show admin button only for admins
        btnAdmin.setVisibility(sessionManager.isAdmin() ? View.VISIBLE : View.GONE);

        btnSave.setOnClickListener(v -> saveProfile());
        btnLogout.setOnClickListener(v -> confirmLogout());
        btnAdmin.setOnClickListener(v ->
                startActivity(new Intent(this, AdminDashboardActivity.class)));
    }

    private void saveProfile() {
        String name  = etName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        if (name.isEmpty()) { AppUtils.showToast(this, "Name cannot be empty."); return; }
        if (!phone.isEmpty() && !AppUtils.isValidPhone(phone)) {
            AppUtils.showToast(this, "Enter valid 10-digit mobile number."); return;
        }
        setLoading(true);
        Map<String, String> body = new HashMap<>();
        body.put("name", name); body.put("phone", phone);
        ApiClient.getApiService(this).updateProfile(body)
                .enqueue(new Callback<ApiResponse<UserModel>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<UserModel>> call, Response<ApiResponse<UserModel>> r) {
                        setLoading(false);
                        if (r.isSuccessful() && r.body() != null && r.body().isSuccess()) {
                            sessionManager.updateProfile(name, phone);
                            AppUtils.showToast(ProfileActivity.this, "Profile updated! ✅");
                        } else AppUtils.showToast(ProfileActivity.this, "Update failed.");
                    }
                    @Override public void onFailure(Call<ApiResponse<UserModel>> call, Throwable t) {
                        setLoading(false); AppUtils.showToast(ProfileActivity.this, "Network error.");
                    }
                });
    }

    private void confirmLogout() {
        new AlertDialog.Builder(this).setTitle("Logout").setMessage("Are you sure?")
                .setPositiveButton("Logout", (d, w) -> {
                    sessionManager.clearSession();
                    ApiClient.reset();
                    startActivity(new Intent(this, LoginActivity.class));
                    finishAffinity();
                }).setNegativeButton("Cancel", null).show();
    }

    private void setLoading(boolean l) {
        progressBar.setVisibility(l ? View.VISIBLE : View.GONE);
        btnSave.setEnabled(!l);
    }

    @Override public boolean onSupportNavigateUp() { finish(); return true; }
}

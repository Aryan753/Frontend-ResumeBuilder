package com.example.myapplication222.activity;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication222.R;
import com.example.myapplication222.api.ApiClient;
import com.example.myapplication222.model.ApiResponse;
import com.example.myapplication222.model.AuthResponse;
import com.example.myapplication222.util.AppUtils;
import com.example.myapplication222.util.SessionManager;

import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterActivity extends AppCompatActivity {

    private EditText etName, etEmail, etPassword, etPhone, etOtp;
    private Button btnRegister, btnSendOtp;
    private LinearLayout layoutOtp;
    private TextView tvLogin, tvError, tvOtpTimer;
    private ProgressBar progressBar;
    private SessionManager sessionManager;
    private CountDownTimer countDownTimer;
    private boolean otpSent = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        sessionManager = new SessionManager(this);
        etName      = findViewById(R.id.etName);
        etEmail     = findViewById(R.id.etEmail);
        etPassword  = findViewById(R.id.etPassword);
        etPhone     = findViewById(R.id.etPhone);
        etOtp       = findViewById(R.id.etOtp);
        btnRegister = findViewById(R.id.btnRegister);
        btnSendOtp  = findViewById(R.id.btnSendOtp);
        layoutOtp   = findViewById(R.id.layoutOtp);
        tvLogin     = findViewById(R.id.tvLogin);
        tvError     = findViewById(R.id.tvError);
        tvOtpTimer  = findViewById(R.id.tvOtpTimer);
        progressBar = findViewById(R.id.progressBar);

        // Show OTP section only after basic fields are filled
        etEmail.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) checkAndShowOtpSection();
        });

        btnSendOtp.setOnClickListener(v -> sendOtp());
        btnRegister.setOnClickListener(v -> doRegisterWithOtp());
        tvLogin.setOnClickListener(v -> finish());
    }
    private void checkAndShowOtpSection() {
        String email = etEmail.getText().toString().trim();
        if (AppUtils.isValidEmail(email)) {
            layoutOtp.setVisibility(View.VISIBLE);
        }
    }
    private void sendOtp() {
        String email = etEmail.getText().toString().trim();
        String name  = etName.getText().toString().trim();
        if (name.isEmpty()) { showError("Please enter your name first."); return; }
        if (!AppUtils.isValidEmail(email)) { showError("Enter a valid email address."); return; }

        setLoading(true);
        Map<String, String> body = new HashMap<>();
        body.put("email", email);
        ApiClient.getApiService(this).sendOtp(body).enqueue(new Callback<ApiResponse<Void>>() {
            @Override
            public void onResponse(Call<ApiResponse<Void>> call, Response<ApiResponse<Void>> response) {
                setLoading(false);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    otpSent = true;
                    btnRegister.setEnabled(true);
                    btnSendOtp.setEnabled(false);
                    AppUtils.showToast(RegisterActivity.this, "OTP sent to " + email);
                    startOtpTimer();
                } else {
                    String msg = response.body() != null ? response.body().getMessage() : "Failed to send OTP.";
                    showError(msg);
                }
            }
            @Override
            public void onFailure(Call<ApiResponse<Void>> call, Throwable t) {
                setLoading(false);
                showError("Network error. Check connection.");
            }
        });
    }

    private void startOtpTimer() {
        if (countDownTimer != null) countDownTimer.cancel();
        countDownTimer = new CountDownTimer(5 * 60 * 1000, 1000) {
            @Override
            public void onTick(long ms) {
                long minutes = ms / 60000;
                long seconds = (ms % 60000) / 1000;
                tvOtpTimer.setText(String.format("OTP expires in %d:%02d", minutes, seconds));
            }
            @Override
            public void onFinish() {
                tvOtpTimer.setText("OTP expired. Please request a new one.");
                btnSendOtp.setEnabled(true);
                btnRegister.setEnabled(false);
                otpSent = false;
            }
        }.start();
    }
    private void doRegisterWithOtp() {
        String name     = etName.getText().toString().trim();
        String email    = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String phone    = etPhone.getText().toString().trim();
        String otp      = etOtp.getText().toString().trim();

        if (name.isEmpty())                        { showError("Name is required."); return; }
        if (!AppUtils.isValidEmail(email))         { showError("Enter a valid email."); return; }
        if (password.length() < 6)                 { showError("Password must be at least 6 characters."); return; }
        if (!phone.isEmpty() && !AppUtils.isValidPhone(phone)) { showError("Enter a valid 10-digit number."); return; }
        if (otp.length() != 6)                     { showError("Enter the 6-digit OTP."); return; }

        tvError.setVisibility(View.GONE);
        setLoading(true);

        Map<String, String> body = new HashMap<>();
        body.put("name", name);
        body.put("email", email);
        body.put("password", password);
        body.put("otp", otp);
        if (!phone.isEmpty()) body.put("phone", phone);

        ApiClient.getApiService(this).registerWithOtp(body).enqueue(new Callback<ApiResponse<AuthResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<AuthResponse>> call, Response<ApiResponse<AuthResponse>> response) {
                setLoading(false);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    AuthResponse auth = response.body().getData();
                    boolean isAdmin = "ADMIN".equals(auth.getUser().getRole());
                    sessionManager.saveSession(
                            auth.getAccessToken(), auth.getRefreshToken(),
                            auth.getUser().getId(), auth.getUser().getName(),
                            auth.getUser().getEmail(), auth.getUser().getPhone(),
                            auth.getUser().getProfilePicture(), auth.getUser().getFreeResumesRemaining(),
                            isAdmin
                    );
                    ApiClient.reset();
                    startActivity(new Intent(RegisterActivity.this, MainActivity.class));
                    finishAffinity();
                } else {
                    String msg = response.body() != null ? response.body().getMessage() : "Registration failed.";
                    showError(msg);
                }
            }
            @Override
            public void onFailure(Call<ApiResponse<AuthResponse>> call, Throwable t) {
                setLoading(false);
                showError("Network error. Check connection.");
            }
        });
    }

    private void showError(String msg) {
        tvError.setText(msg);
        tvError.setVisibility(View.VISIBLE);
    }

    private void setLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnRegister.setEnabled(!loading);
        // Only enable send OTP button if loading is finished AND OTP hasn't been sent yet
        if (!loading) {
            btnSendOtp.setEnabled(!otpSent);
        } else {
            btnSendOtp.setEnabled(false);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) countDownTimer.cancel();
    }
}

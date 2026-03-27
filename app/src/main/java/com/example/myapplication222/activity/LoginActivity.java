package com.example.myapplication222.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication222.R;
import com.example.myapplication222.api.ApiClient;
import com.example.myapplication222.model.ApiResponse;
import com.example.myapplication222.model.AuthResponse;
import com.example.myapplication222.util.AppUtils;
import com.example.myapplication222.util.SessionManager;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;

import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private static final int RC_SIGN_IN = 9001;

    private EditText etEmail, etPassword;
    private Button btnLogin, btnGoogle;
    private TextView tvRegister, tvError;
    private ProgressBar progressBar;

    private GoogleSignInClient googleSignInClient;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        sessionManager = new SessionManager(this);

        etEmail     = findViewById(R.id.etEmail);
        etPassword  = findViewById(R.id.etPassword);
        btnLogin    = findViewById(R.id.btnLogin);
        btnGoogle   = findViewById(R.id.btnGoogle);
        tvRegister  = findViewById(R.id.tvRegister);
        tvError     = findViewById(R.id.tvError);
        progressBar = findViewById(R.id.progressBar);

        // Google Sign-In setup
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build();
        googleSignInClient = GoogleSignIn.getClient(this, gso);

        btnLogin.setOnClickListener(v -> doLogin());
        btnGoogle.setOnClickListener(v -> doGoogleLogin());
        tvRegister.setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
        });
    }

    private void doLogin() {
        String email    = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (!AppUtils.isValidEmail(email)) {
            tvError.setText("Please enter a valid email."); tvError.setVisibility(View.VISIBLE); return;
        }
        if (password.length() < 6) {
            tvError.setText("Password must be at least 6 characters."); tvError.setVisibility(View.VISIBLE); return;
        }
        tvError.setVisibility(View.GONE);
        setLoading(true);

        Map<String, String> body = new HashMap<>();
        body.put("email", email);
        body.put("password", password);

        ApiClient.getApiService(this).login(body).enqueue(new Callback<ApiResponse<AuthResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<AuthResponse>> call, Response<ApiResponse<AuthResponse>> response) {
                setLoading(false);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    handleAuthSuccess(response.body().getData());
                } else {
                    String msg = response.body() != null ? response.body().getMessage() : "Login failed.";
                    tvError.setText(msg); tvError.setVisibility(View.VISIBLE);
                }
            }
            @Override
            public void onFailure(Call<ApiResponse<AuthResponse>> call, Throwable t) {
                setLoading(false);
                tvError.setText("Network error. Check connection."); tvError.setVisibility(View.VISIBLE);
            }
        });
    }

    private void doGoogleLogin() {
        Intent signInIntent = googleSignInClient.getSignInIntent();
        startActivityForResult(signInIntent, RC_SIGN_IN);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == RC_SIGN_IN) {
            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
            try {
                GoogleSignInAccount account = task.getResult(ApiException.class);
                String idToken = account.getIdToken();
                if (idToken == null) {
                    AppUtils.showToast(this, "Google sign-in failed. Try again."); return;
                }
                setLoading(true);
                Map<String, String> body = new HashMap<>();
                body.put("idToken", idToken);
                ApiClient.getApiService(this).googleLogin(body).enqueue(new Callback<ApiResponse<AuthResponse>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<AuthResponse>> call, Response<ApiResponse<AuthResponse>> response) {
                        setLoading(false);
                        if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                            handleAuthSuccess(response.body().getData());
                        } else {
                            String msg = response.body() != null ? response.body().getMessage() : "Google login failed.";
                            tvError.setText(msg); tvError.setVisibility(View.VISIBLE);
                        }
                    }
                    @Override
                    public void onFailure(Call<ApiResponse<AuthResponse>> call, Throwable t) {
                        setLoading(false);
                        tvError.setText("Network error."); tvError.setVisibility(View.VISIBLE);
                    }
                });
            } catch (ApiException e) {
                AppUtils.showToast(this, "Google sign-in cancelled.");
            }
        }
    }

    private void handleAuthSuccess(AuthResponse auth) {
        boolean isAdmin = "ADMIN".equals(auth.getUser().getRole());
        sessionManager.saveSession(
                auth.getAccessToken(),
                auth.getRefreshToken(),
                auth.getUser().getId(),
                auth.getUser().getName(),
                auth.getUser().getEmail(),
                auth.getUser().getPhone(),
                auth.getUser().getProfilePicture(),
                auth.getUser().getFreeResumesRemaining(),
                isAdmin
        );
        ApiClient.reset();
        startActivity(new Intent(this, MainActivity.class));
        finishAffinity();
    }

    private void setLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnLogin.setEnabled(!loading);
        btnGoogle.setEnabled(!loading);
    }
}


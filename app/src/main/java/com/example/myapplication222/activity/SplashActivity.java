package com.example.myapplication222.activity;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication222.R;
import com.example.myapplication222.adaptar.AdminUserAdapter;
import com.example.myapplication222.api.ApiClient;
import com.example.myapplication222.model.AdminDashboardModel;
import com.example.myapplication222.model.ApiResponse;
import com.example.myapplication222.util.AppUtils;
import com.example.myapplication222.util.SessionManager;

@SuppressLint("CustomSplashScreen")
public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            SessionManager sm = new SessionManager(this);
            Intent intent;
            if (sm.isLoggedIn() && sm.getAccessToken() != null) {
                intent = new Intent(SplashActivity.this, MainActivity.class);
            } else {
                intent = new Intent(SplashActivity.this, LoginActivity.class);
            }
            startActivity(intent);
            finish();
        }, 1800);
    }
}

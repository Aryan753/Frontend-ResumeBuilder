package com.example.myapplication222.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;


import com.example.myapplication222.R;
import com.example.myapplication222.api.ApiClient;
import com.example.myapplication222.model.AdWatchResponseModel;
import com.example.myapplication222.model.ApiResponse;
import com.example.myapplication222.util.AdManager;
import com.example.myapplication222.util.AppUtils;
import com.example.myapplication222.util.SessionManager;

import java.util.HashMap;
import java.util.Map;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * WatchAdActivity — User watches a rewarded ad to earn 1 free resume.
 *
 * Flow:
 *  1. User taps "Watch Ad" button
 *  2. AdMob rewarded ad plays
 *  3. On completion → backend records the watch
 *  4. User gets 1 ad-unlocked resume credit
 *  5. Activity returns RESULT_OK → caller creates the resume
 */
public class WatchAdActivity extends AppCompatActivity {

    public static final String EXTRA_RESUME_UNLOCKED = "resume_unlocked";
    public static final int REQUEST_WATCH_AD = 300;

    private Button btnWatchAd;
    private ProgressBar progressBar;
    private TextView tvStatus;
    private ImageView ivReward;
    private SessionManager sessionManager;
    private boolean adWatched = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_watchad);

        sessionManager = new SessionManager(this);

        btnWatchAd   = findViewById(R.id.btnWatchAd);
        progressBar  = findViewById(R.id.progressBar);
        tvStatus     = findViewById(R.id.tvStatus);
        ivReward     = findViewById(R.id.ivReward);

        btnWatchAd.setOnClickListener(v -> startRewardedAd());

        // Back button
        findViewById(R.id.btnBack).setOnClickListener(v -> {
            setResult(RESULT_CANCELED);
            finish();
        });
    }

    private void startRewardedAd() {
        btnWatchAd.setEnabled(false);
        tvStatus.setText("Loading ad…");
        progressBar.setVisibility(View.VISIBLE);

        AdManager.init(this, () -> runOnUiThread(() ->
            AdManager.loadAndShowRewarded(this, new AdManager.RewardListener() {
                @Override
                public void onRewarded(String rewardType, int amount) {
                    // Ad fully watched — notify backend
                    adWatched = true;
                    progressBar.setVisibility(View.VISIBLE);
                    tvStatus.setText("Recording your reward…");
                    notifyBackend("REWARDED");
                }

                @Override
                public void onAdDismissed() {
                    progressBar.setVisibility(View.GONE);
                    if (!adWatched) {
                        tvStatus.setText("You must watch the full ad to unlock a resume.");
                        btnWatchAd.setEnabled(true);
                    }
                }

                @Override
                public void onAdFailed(String reason) {
                    progressBar.setVisibility(View.GONE);
                    tvStatus.setText("Ad not available right now. Please try again later.");
                    btnWatchAd.setEnabled(true);
                    AppUtils.showToast(WatchAdActivity.this, "Ad failed to load.");
                }
            })
        ));
    }

    private void notifyBackend(String adType) {
        Map<String, String> body = new HashMap<>();
        body.put("adType", adType);

        ApiClient.getApiService(this).recordAdWatch(body)
                .enqueue(new Callback<ApiResponse<AdWatchResponseModel>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<AdWatchResponseModel>> call,
                                           Response<ApiResponse<AdWatchResponseModel>> response) {
                        progressBar.setVisibility(View.GONE);
                        if (response.isSuccessful() && response.body() != null
                                && response.body().isSuccess()) {
                            AdWatchResponseModel data = response.body().getData();

                            // Save ad credit to session so ProfileActivity shows correct count
                            if (data != null) {
                                sessionManager.updateAdCredits(data.getAdUnlockedResumesRemaining());
                            }

                            tvStatus.setText("🎉 " + (data != null ? data.getMessage() : "Resume unlocked!"));
                            ivReward.setVisibility(View.VISIBLE);
                            btnWatchAd.setEnabled(false);
                            btnWatchAd.setText("✅ Ad Watched!");

                            btnWatchAd.postDelayed(() -> {
                                Intent result = new Intent();
                                result.putExtra(EXTRA_RESUME_UNLOCKED, true);
                                setResult(RESULT_OK, result);
                                finish();
                            }, 1500);
                        } else {
                            tvStatus.setText("Something went wrong. Please try again.");
                            btnWatchAd.setEnabled(true);
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiResponse<AdWatchResponseModel>> call, Throwable t) {
                        progressBar.setVisibility(View.GONE);
                        tvStatus.setText("Network error. But your ad was counted — try creating resume.");
                        btnWatchAd.setEnabled(true);
                    }
                });
    }
}

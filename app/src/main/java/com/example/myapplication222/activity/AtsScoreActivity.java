package com.example.myapplication222.activity;

import android.os.Bundle;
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
import com.example.myapplication222.model.AtsScoreModel;
import com.example.myapplication222.util.AppUtils;

import java.util.HashMap;
import java.util.Map;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class AtsScoreActivity extends AppCompatActivity {

    private TextView tvScore, tvGrade, tvSummary, tvStrengths, tvImprovements, tvMissingKeywords;
    private TextView tvScoreLabel;
    private EditText etJobDescription;
    private Button btnAnalyze;
    private ProgressBar progressBar, progressScore;
    private LinearLayout layoutResult;
    private String resumeId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ats_score);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("ATS Score Analysis");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        resumeId = getIntent().getStringExtra("resumeId");

        tvScore           = findViewById(R.id.tvScore);
        tvGrade           = findViewById(R.id.tvGrade);
        tvSummary         = findViewById(R.id.tvSummary);
        tvStrengths       = findViewById(R.id.tvStrengths);
        tvImprovements    = findViewById(R.id.tvImprovements);
        tvMissingKeywords = findViewById(R.id.tvMissingKeywords);
        tvScoreLabel      = findViewById(R.id.tvScoreLabel);
        etJobDescription  = findViewById(R.id.etJobDescription);
        btnAnalyze        = findViewById(R.id.btnAnalyze);
        progressBar       = findViewById(R.id.progressBar);
        progressScore     = findViewById(R.id.progressScore);
        layoutResult      = findViewById(R.id.layoutResult);

        btnAnalyze.setOnClickListener(v -> analyzeAts());

        // Auto-analyze if we have a resume
        if (resumeId != null) analyzeAts();
    }

    private void analyzeAts() {
        String jd = etJobDescription.getText().toString().trim();
        setLoading(true);
        layoutResult.setVisibility(View.GONE);

        Map<String, String> body = new HashMap<>();
        body.put("jobDescription", jd);

        ApiClient.getApiService(this).getAtsScore(resumeId, body)
                .enqueue(new Callback<ApiResponse<AtsScoreModel>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<AtsScoreModel>> call,
                                           Response<ApiResponse<AtsScoreModel>> response) {
                        setLoading(false);
                        if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                            displayScore(response.body().getData());
                        } else {
                            AppUtils.showToast(AtsScoreActivity.this, "Analysis failed. Try again.");
                        }
                    }
                    @Override
                    public void onFailure(Call<ApiResponse<AtsScoreModel>> call, Throwable t) {
                        setLoading(false);
                        AppUtils.showToast(AtsScoreActivity.this, "Network error.");
                    }
                });
    }

    private void displayScore(AtsScoreModel score) {
        layoutResult.setVisibility(View.VISIBLE);

        int scoreInt = (int) score.getScore();
        tvScore.setText(String.valueOf(scoreInt));
        tvGrade.setText(score.getGrade() != null ? score.getGrade() : "N/A");
        tvSummary.setText(score.getSummary() != null ? score.getSummary() : "");

        // Animate progress bar
        progressScore.setMax(100);
        progressScore.setProgress(scoreInt);

        // Color score based on value
        int color = AppUtils.getAtsGradeColorRes(score.getScore());
        tvScore.setTextColor(color);
        tvGrade.setTextColor(color);
        progressScore.getProgressDrawable().setTint(color);

        // Strengths
        if (score.getStrengths() != null && !score.getStrengths().isEmpty()) {
            StringBuilder sb = new StringBuilder();
            for (String s : score.getStrengths()) sb.append("✅ ").append(s).append("\n");
            tvStrengths.setText(sb.toString().trim());
        } else {
            tvStrengths.setText("No specific strengths detected.");
        }

        // Improvements
        if (score.getImprovements() != null && !score.getImprovements().isEmpty()) {
            StringBuilder sb = new StringBuilder();
            for (String s : score.getImprovements()) sb.append("💡 ").append(s).append("\n");
            tvImprovements.setText(sb.toString().trim());
        } else {
            tvImprovements.setText("Resume looks good!");
        }

        // Missing Keywords
        if (score.getMissingKeywords() != null && !score.getMissingKeywords().isEmpty()) {
            StringBuilder sb = new StringBuilder();
            for (String k : score.getMissingKeywords()) sb.append("🔑 ").append(k).append("\n");
            tvMissingKeywords.setText(sb.toString().trim());
        } else {
            tvMissingKeywords.setText("All key terms found!");
        }

        // Score label
        if (scoreInt >= 80) tvScoreLabel.setText("Excellent! Your resume is ATS-ready 🚀");
        else if (scoreInt >= 60) tvScoreLabel.setText("Good score. Some improvements suggested.");
        else tvScoreLabel.setText("Needs improvement. Follow suggestions below.");
    }

    private void setLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnAnalyze.setEnabled(!loading);
        btnAnalyze.setText(loading ? "Analyzing…" : "Analyze ATS Score");
    }

    @Override
    public boolean onSupportNavigateUp() { finish(); return true; }
}

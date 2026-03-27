package com.example.myapplication222.activity;


import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.myapplication222.R;
import com.example.myapplication222.adaptar.ResumeAdapter;
import com.example.myapplication222.api.ApiClient;
import com.example.myapplication222.model.ApiResponse;
import com.example.myapplication222.model.QuotaModel;
import com.example.myapplication222.model.ResumeModel;
import com.example.myapplication222.util.AdManager;
import com.example.myapplication222.util.AppUtils;
import com.example.myapplication222.util.SessionManager;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity implements ResumeAdapter.ResumeClickListener {

    private RecyclerView rvResumes;
    private SwipeRefreshLayout swipeRefresh;
    private TextView tvWelcome, tvQuota, tvEmpty;
    private ExtendedFloatingActionButton fabCreate, fabUpload;
    private View fabMenu;

    private ResumeAdapter adapter;
    private SessionManager sessionManager;
    private boolean fabExpanded = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        sessionManager = new SessionManager(this);

        tvWelcome    = findViewById(R.id.tvWelcome);
        tvQuota      = findViewById(R.id.tvQuota);
        tvEmpty      = findViewById(R.id.tvEmpty);
        rvResumes    = findViewById(R.id.rvResumes);
        swipeRefresh = findViewById(R.id.swipeRefresh);
        fabCreate    = findViewById(R.id.fabCreate);
        fabUpload    = findViewById(R.id.fabUpload);
        fabMenu      = findViewById(R.id.fabMenu);

        tvWelcome.setText("Hello, " + sessionManager.getUserName().split(" ")[0] + " 👋");
        updateQuotaBadge();

        adapter = new ResumeAdapter(this, new ArrayList<>(), this);
        rvResumes.setLayoutManager(new LinearLayoutManager(this));
        rvResumes.setAdapter(adapter);

        swipeRefresh.setColorSchemeResources(R.color.primary, R.color.accent);
        swipeRefresh.setOnRefreshListener(this::loadResumes);

        // Initial state set karo
        fabCreate.setVisibility(View.INVISIBLE);
        fabUpload.setVisibility(View.INVISIBLE);
        fabMenu.setOnClickListener(v -> toggleFab());
        fabCreate.setOnClickListener(v -> {
            collapseFab();
            startActivity(new Intent(this, TemplatePickerActivity.class));
        });
        fabUpload.setOnClickListener(v -> {
            collapseFab();
            startActivity(new Intent(this, ResumeEditorActivity.class)
                    .putExtra("mode", "upload"));
        });


        // Toolbar profile icon
        findViewById(R.id.ivProfile).setOnClickListener(v ->
                startActivity(new Intent(this, ProfileActivity.class)));

        // Banner Ad
        FrameLayout adContainer = findViewById(R.id.adContainer);
        AdManager.init(this, () -> runOnUiThread(() ->
                AdManager.loadBannerInto(this, adContainer)));

        loadResumes();

    }

    @Override
    protected void onResume() {
        super.onResume();
        loadResumes();
        refreshQuotaFromServer();
    }

    private void refreshQuotaFromServer() {
        ApiClient.getApiService(this).getQuota()
                .enqueue(new Callback<ApiResponse<QuotaModel>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<QuotaModel>> call,
                                           Response<ApiResponse<QuotaModel>> response) {
                        if (response.isSuccessful() && response.body() != null
                                && response.body().isSuccess()) {
                            QuotaModel q = response.body().getData();
                            sessionManager.updateFreeRemaining(q.getFreeRemaining());
                            updateQuotaBadge();
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiResponse<QuotaModel>> call, Throwable t) {
                        // silent fail — badge stays with local value
                    }
                });
    }
    private void loadResumes() {
        swipeRefresh.setRefreshing(true);
        ApiClient.getApiService(this).getAllResumes().enqueue(new Callback<ApiResponse<List<ResumeModel>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<ResumeModel>>> call,
                                   Response<ApiResponse<List<ResumeModel>>> response) {
                swipeRefresh.setRefreshing(false);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    List<ResumeModel> resumes = response.body().getData();
                    adapter.updateData(resumes);
                    tvEmpty.setVisibility(resumes.isEmpty() ? View.VISIBLE : View.GONE);
                    rvResumes.setVisibility(resumes.isEmpty() ? View.GONE : View.VISIBLE);
                } else {
                    AppUtils.showToast(MainActivity.this, "Failed to load resumes.");
                }
            }
            @Override
            public void onFailure(Call<ApiResponse<List<ResumeModel>>> call, Throwable t) {
                swipeRefresh.setRefreshing(false);
                AppUtils.showToast(MainActivity.this, "Network error.");
            }
        });
    }

    private void updateQuotaBadge() {
        int remaining = sessionManager.getFreeRemaining();
        if (remaining > 0) {
            tvQuota.setText(remaining + " free resume" + (remaining == 1 ? "" : "s") + " left today");
            tvQuota.setBackgroundResource(R.drawable.bg_chip);
        } else {
            tvQuota.setText("Watch ad to unlock free resume");
            tvQuota.setBackgroundColor(0xFFFFF3CD);
        }
    }

    private void toggleFab() {
        if (fabExpanded) collapseFab(); else expandFab();
    }

    private void expandFab() {
        fabExpanded = true;
        fabCreate.show();
        fabUpload.show();
    }

    private void collapseFab() {
        fabExpanded = false;

        // ✅ Fix 1: ExtendedFloatingActionButton ka sahi callback use karo
        fabCreate.hide(new ExtendedFloatingActionButton.OnChangedCallback() {
            @Override
            public void onHidden(ExtendedFloatingActionButton fab) {
                fab.setVisibility(View.INVISIBLE);
            }
        });

        fabUpload.hide(new ExtendedFloatingActionButton.OnChangedCallback() {
            @Override
            public void onHidden(ExtendedFloatingActionButton fab) {
                fab.setVisibility(View.INVISIBLE);
            }
        });
    }

    // ===== ResumeAdapter callbacks =====
    @Override
    public void onResumeClick(ResumeModel resume) {
        Intent intent = new Intent(this, ResumeEditorActivity.class);
        intent.putExtra("resumeId", resume.getId());
        intent.putExtra("mode", "edit");
        startActivity(intent);
    }

    @Override
    public void onDownloadClick(ResumeModel resume) {
        showDownloadDialog(resume);
    }

    @Override
    public void onAtsClick(ResumeModel resume) {
        if (resume.getId() == null) {
            AppUtils.showToast(this, "Resume ID is missing!");
            return;
        }
        Intent intent = new Intent(this, AtsScoreActivity.class);
        intent.putExtra("resumeId", resume.getId());
        startActivity(intent);
    }

    @Override
    public void onDeleteClick(ResumeModel resume) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Resume")
                .setMessage("Are you sure you want to delete \"" + resume.getTitle() + "\"?")
                .setPositiveButton("Delete", (d, w) -> deleteResume(resume.getId()))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showDownloadDialog(ResumeModel resume) {
        android.widget.EditText input = new android.widget.EditText(this);
        input.setText(resume.getFileName() != null ? resume.getFileName() : resume.getTitle());
        input.setHint("Enter filename");
        input.setPadding(48, 24, 48, 8);

        new AlertDialog.Builder(this)
                .setTitle("Download PDF")
                .setMessage("Enter a name for your PDF file:")
                .setView(input)
                .setPositiveButton("Download", (d, w) -> {
                    String filename = input.getText().toString().trim();
                    if (filename.isEmpty()) filename = resume.getTitle();
                    final String finalFilename = AppUtils.sanitizeFilename(filename);

                    // Show interstitial ad FIRST, then download
                    AdManager.loadAndShowInterstitial(this, new AdManager.AdCompleteListener() {
                        @Override
                        public void onAdComplete(boolean watched) {
                            downloadResume(resume.getId(), finalFilename);
                        }
                        @Override
                        public void onAdFailed(String reason) {
                            // Ad failed — still allow download
                            downloadResume(resume.getId(), finalFilename);
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void downloadResume(String resumeId, String filename) {
        AppUtils.showToast(this, "Preparing download…");
        ApiClient.getApiService(this).downloadResume(resumeId, filename)
                .enqueue(new Callback<okhttp3.ResponseBody>() {
                    @Override
                    public void onResponse(Call<okhttp3.ResponseBody> call,
                                           Response<okhttp3.ResponseBody> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            try {
                                byte[] bytes = response.body().bytes();
                                java.io.File file = AppUtils.savePdfToDownloads(
                                        MainActivity.this, bytes, filename);
                                AppUtils.showToast(MainActivity.this, "Saved to Downloads: " + file.getName());
                                AppUtils.openPdf(MainActivity.this, file);
                            } catch (Exception e) {
                                AppUtils.showToast(MainActivity.this, "Download failed: " + e.getMessage());
                            }
                        } else {
                            AppUtils.showToast(MainActivity.this, "Download failed.");
                        }
                    }
                    @Override
                    public void onFailure(Call<okhttp3.ResponseBody> call, Throwable t) {
                        AppUtils.showToast(MainActivity.this, "Network error during download.");
                    }
                });
    }

    private void deleteResume(String resumeId) {
        ApiClient.getApiService(this).deleteResume(resumeId)
                .enqueue(new Callback<ApiResponse<Void>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<Void>> call, Response<ApiResponse<Void>> response) {
                        if (response.isSuccessful()) {
                            AppUtils.showToast(MainActivity.this, "Resume deleted.");
                            loadResumes();
                        }
                    }
                    @Override
                    public void onFailure(Call<ApiResponse<Void>> call, Throwable t) {
                        AppUtils.showToast(MainActivity.this, "Delete failed.");
                    }
                });
    }


}

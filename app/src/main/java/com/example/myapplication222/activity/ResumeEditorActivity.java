package com.example.myapplication222.activity;

import android.app.AlertDialog;
import android.content.Intent;
import android.widget.ImageButton;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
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
import com.example.myapplication222.model.QuotaModel;
import com.example.myapplication222.model.ResumeModel;
import com.example.myapplication222.util.AdManager;
import com.example.myapplication222.util.AppUtils;
import com.example.myapplication222.util.SessionManager;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;


import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ResumeEditorActivity extends AppCompatActivity {

    private static final int PICK_PDF_REQUEST = 101;

    // Form fields
    private EditText etResumeTitle, etFullName, etEmail, etPhone, etLocation;
    private EditText etLinkedin, etGithub, etSummary;
    private EditText etSkillsTech, etSkillsTools, etSkillsSoft;
    private EditText etJobDescription;

    // Dynamic containers
    private LinearLayout containerExperience, containerEducation, containerProjects, containerCertifications;
    private Button btnAddExperience, btnAddEducation, btnAddProject, btnAddCertification;

    // Upload mode views
    private LinearLayout layoutForm, layoutUpload;
    private Button btnPickPdf, btnSave, btnPreview, btnAtsScore;
    private ImageButton btnBack;
    private TextView tvPdfSelected, tvQuotaInfo, tvMode;
    private ProgressBar progressBar;

    private String mode = "create";       // "create" | "edit" | "upload"
    private String templateId = "template_1";
    private String resumeId = null;
    private Uri selectedPdfUri = null;
    private SessionManager sessionManager;
    private ResumeModel existingResume;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_resume_editor);

        sessionManager = new SessionManager(this);
        mode           = getIntent().getStringExtra("mode") != null ? getIntent().getStringExtra("mode") : "create";
        templateId     = getIntent().getStringExtra("templateId") != null ? getIntent().getStringExtra("templateId") : "template_1";
        resumeId       = getIntent().getStringExtra("resumeId");

        initViews();
        setupActionBar();
        loadQuotaInfo();

        if ("upload".equals(mode)) {
            layoutForm.setVisibility(View.GONE);
            layoutUpload.setVisibility(View.VISIBLE);
            btnPickPdf.setOnClickListener(v -> openFilePicker());
        } else if ("edit".equals(mode) && resumeId !=null) {
            loadExistingResume();
        } else {
            // Default first entries
            addExperienceEntry(null);
            addEducationEntry(null);
            addProjectEntry(null);
            addCertificationEntry(null);
        }

        btnBack.setOnClickListener(v -> finish());
        btnSave.setOnClickListener(v -> checkQuotaAndSave());
        btnPreview.setOnClickListener(v -> previewOrDownload());
        btnAtsScore.setOnClickListener(v -> openAtsScore());

        btnAddExperience.setOnClickListener(v -> addExperienceEntry(null));
        btnAddEducation.setOnClickListener(v -> addEducationEntry(null));
        btnAddProject.setOnClickListener(v -> addProjectEntry(null));
        btnAddCertification.setOnClickListener(v -> addCertificationEntry(null));
    }

    private void initViews() {
        layoutForm   = findViewById(R.id.layoutForm);
        layoutUpload = findViewById(R.id.layoutUpload);
        progressBar  = findViewById(R.id.progressBar);
        tvMode       = findViewById(R.id.tvMode);
        tvQuotaInfo  = findViewById(R.id.tvQuotaInfo);
        tvPdfSelected = findViewById(R.id.tvPdfSelected);

        etResumeTitle    = findViewById(R.id.etResumeTitle);
        etFullName       = findViewById(R.id.etFullName);
        etEmail          = findViewById(R.id.etEmail);
        etPhone          = findViewById(R.id.etPhone);
        etLocation       = findViewById(R.id.etLocation);
        etLinkedin       = findViewById(R.id.etLinkedin);
        etGithub         = findViewById(R.id.etGithub);
        etSummary        = findViewById(R.id.etSummary);
        etSkillsTech     = findViewById(R.id.etSkillsTech);
        etSkillsTools    = findViewById(R.id.etSkillsTools);
        etSkillsSoft     = findViewById(R.id.etSkillsSoft);
        etJobDescription = findViewById(R.id.etJobDescription);

        containerExperience = findViewById(R.id.containerExperience);
        containerEducation = findViewById(R.id.containerEducation);
        containerProjects = findViewById(R.id.containerProjects);
        containerCertifications = findViewById(R.id.containerCertifications);

        btnAddExperience = findViewById(R.id.btnAddExperience);
        btnAddEducation = findViewById(R.id.btnAddEducation);
        btnAddProject = findViewById(R.id.btnAddProject);
        btnAddCertification = findViewById(R.id.btnAddCertification);

        btnBack     = findViewById(R.id.btnBack);
        btnPickPdf  = findViewById(R.id.btnPickPdf);
        btnSave     = findViewById(R.id.btnSave);
        btnPreview  = findViewById(R.id.btnPreview);
        btnAtsScore = findViewById(R.id.btnAtsScore);
    }

    private void addExperienceEntry(JsonObject data) {
        View view = LayoutInflater.from(this).inflate(R.layout.item_experience, containerExperience, false);
        EditText etCompany = view.findViewById(R.id.etExpCompany);
        EditText etPosition = view.findViewById(R.id.etExpPosition);
        EditText etStart = view.findViewById(R.id.etExpStart);
        EditText etEnd = view.findViewById(R.id.etExpEnd);
        EditText etDesc = view.findViewById(R.id.etExpDesc);
        TextView tvLabel = view.findViewById(R.id.tvExpLabel);
        ImageButton btnRemove = view.findViewById(R.id.btnRemoveExp);

        int count = containerExperience.getChildCount() + 1;
        tvLabel.setText("Experience #" + count);

        if (data != null) {
            etCompany.setText(data.has("company") ? data.get("company").getAsString() : "");
            etPosition.setText(data.has("position") ? data.get("position").getAsString() : "");
            etStart.setText(data.has("startDate") ? data.get("startDate").getAsString() : "");
            etEnd.setText(data.has("endDate") ? data.get("endDate").getAsString() : "");
            if (data.has("description") && data.get("description").isJsonArray()) {
                StringBuilder sb = new StringBuilder();
                for (JsonElement e : data.getAsJsonArray("description")) sb.append(e.getAsString()).append("\n");
                etDesc.setText(sb.toString().trim());
            }
        }

        btnRemove.setOnClickListener(v -> containerExperience.removeView(view));
        containerExperience.addView(view);
    }

    private void addEducationEntry(JsonObject data) {
        View view = LayoutInflater.from(this).inflate(R.layout.item_education, containerEducation, false);
        EditText etInstitution = view.findViewById(R.id.etEduInstitution);
        EditText etDegree = view.findViewById(R.id.etEduDegree);
        EditText etField = view.findViewById(R.id.etEduField);
        EditText etStart = view.findViewById(R.id.etEduStart);
        EditText etEnd = view.findViewById(R.id.etEduEnd);
        EditText etGrade = view.findViewById(R.id.etEduGrade);
        TextView tvLabel = view.findViewById(R.id.tvEduLabel);
        ImageButton btnRemove = view.findViewById(R.id.btnRemoveEdu);

        int count = containerEducation.getChildCount() + 1;
        tvLabel.setText("Education #" + count);

        if (data != null) {
            etInstitution.setText(data.has("institution") ? data.get("institution").getAsString() : "");
            etDegree.setText(data.has("degree") ? data.get("degree").getAsString() : "");
            etField.setText(data.has("field") ? data.get("field").getAsString() : "");
            etStart.setText(data.has("startDate") ? data.get("startDate").getAsString() : "");
            etEnd.setText(data.has("endDate") ? data.get("endDate").getAsString() : "");
            etGrade.setText(data.has("grade") ? data.get("grade").getAsString() : "");
        }

        btnRemove.setOnClickListener(v -> containerEducation.removeView(view));
        containerEducation.addView(view);
    }

    private void addProjectEntry(JsonObject data) {
        View view = LayoutInflater.from(this).inflate(R.layout.item_project, containerProjects, false);
        EditText etName = view.findViewById(R.id.etProjectName);
        EditText etDesc = view.findViewById(R.id.etProjectDesc);
        EditText etTech = view.findViewById(R.id.etProjectTech);
        TextView tvLabel = view.findViewById(R.id.tvProjectLabel);
        ImageButton btnRemove = view.findViewById(R.id.btnRemoveProject);

        int count = containerProjects.getChildCount() + 1;
        tvLabel.setText("Project #" + count);

        if (data != null) {
            etName.setText(data.has("name") ? data.get("name").getAsString() : "");
            etDesc.setText(data.has("description") ? data.get("description").getAsString() : "");
            if (data.has("technologies") && data.get("technologies").isJsonArray()) {
                etTech.setText(data.get("technologies").toString().replaceAll("[\\[\\]\"]",""));
            }
        }

        btnRemove.setOnClickListener(v -> containerProjects.removeView(view));
        containerProjects.addView(view);
    }

    private void addCertificationEntry(JsonObject data) {
        View view = LayoutInflater.from(this).inflate(R.layout.item_certification, containerCertifications, false);
        EditText etName = view.findViewById(R.id.etCertName);
        EditText etIssuer = view.findViewById(R.id.etCertIssuer);
        EditText etDate = view.findViewById(R.id.etCertDate);
        TextView tvLabel = view.findViewById(R.id.tvCertLabel);
        ImageButton btnRemove = view.findViewById(R.id.btnRemoveCert);

        int count = containerCertifications.getChildCount() + 1;
        tvLabel.setText("Certification #" + count);

        if (data != null) {
            etName.setText(data.has("name") ? data.get("name").getAsString() : "");
            etIssuer.setText(data.has("issuer") ? data.get("issuer").getAsString() : "");
            etDate.setText(data.has("date") ? data.get("date").getAsString() : "");
        }

        btnRemove.setOnClickListener(v -> containerCertifications.removeView(view));
        containerCertifications.addView(view);
    }

    private void setupActionBar() {
        if (getSupportActionBar() != null) {
            String title = "create".equals(mode) ? "Create Resume" :
                    "edit".equals(mode)   ? "Edit Resume"   : "Upload Resume";
            getSupportActionBar().setTitle(title);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }

    private void loadQuotaInfo() {
        int remaining = sessionManager.getFreeRemaining();
        if (remaining > 0) {
            tvQuotaInfo.setText("✅ " + remaining + " free resume" + (remaining == 1 ? "" : "s") + " remaining today");
            tvQuotaInfo.setTextColor(0xFF27AE60);
        } else {
            tvQuotaInfo.setText("⚠ Daily free limit reached. Watch an ad to unlock.");
            tvQuotaInfo.setTextColor(0xFFF39C12);
        }
    }

    private void loadExistingResume() {
        setLoading(true);
        ApiClient.getApiService(this).getResume(resumeId)
                .enqueue(new Callback<ApiResponse<ResumeModel>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<ResumeModel>> call, Response<ApiResponse<ResumeModel>> response) {
                        setLoading(false);
                        if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                            existingResume = response.body().getData();
                            populateForm(existingResume);
                        }
                    }
                    @Override
                    public void onFailure(Call<ApiResponse<ResumeModel>> call, Throwable t) {
                        setLoading(false);
                        AppUtils.showToast(ResumeEditorActivity.this, "Failed to load resume.");
                    }
                });
    }

    private void populateForm(ResumeModel resume) {
        etResumeTitle.setText(resume.getTitle());
        if (resume.getResumeData() == null) return;
        try {
            Gson gson = new Gson();
            JsonObject data = gson.fromJson(resume.getResumeData(), JsonObject.class);
            JsonObject pi = data.has("personalInfo") ? data.getAsJsonObject("personalInfo") : new JsonObject();

            etFullName.setText(pi.has("name") ? pi.get("name").getAsString() : "");
            etEmail.setText(pi.has("email") ? pi.get("email").getAsString() : "");
            etPhone.setText(pi.has("phone") ? pi.get("phone").getAsString() : "");
            etLocation.setText(pi.has("location") ? pi.get("location").getAsString() : "");
            etLinkedin.setText(pi.has("linkedin") ? pi.get("linkedin").getAsString() : "");
            etGithub.setText(pi.has("github") ? pi.get("github").getAsString() : "");
            etSummary.setText(data.has("summary") ? data.get("summary").getAsString() : "");

            // Skills
            if (data.has("skills")) {
                JsonObject skills = data.getAsJsonObject("skills");
                if (skills.has("technical")) etSkillsTech.setText(skills.get("technical").toString().replaceAll("[\\[\\]\"]",""));
                if (skills.has("tools"))     etSkillsTools.setText(skills.get("tools").toString().replaceAll("[\\[\\]\"]",""));
                if (skills.has("soft"))      etSkillsSoft.setText(skills.get("soft").toString().replaceAll("[\\[\\]\"]",""));
            }

            // Dynamic sections
            if (data.has("experience")) {
                containerExperience.removeAllViews();
                for (JsonElement e : data.getAsJsonArray("experience")) addExperienceEntry(e.getAsJsonObject());
            }
            if (data.has("education")) {
                containerEducation.removeAllViews();
                for (JsonElement e : data.getAsJsonArray("education")) addEducationEntry(e.getAsJsonObject());
            }
            if (data.has("projects")) {
                containerProjects.removeAllViews();
                for (JsonElement e : data.getAsJsonArray("projects")) addProjectEntry(e.getAsJsonObject());
            }
            if (data.has("certifications")) {
                containerCertifications.removeAllViews();
                for (JsonElement e : data.getAsJsonArray("certifications")) addCertificationEntry(e.getAsJsonObject());
            }

        } catch (Exception ignored) {}
    }

    private void checkQuotaAndSave() {
        setLoading(true);
        ApiClient.getApiService(this).getQuota()
                .enqueue(new Callback<ApiResponse<QuotaModel>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<QuotaModel>> call, Response<ApiResponse<QuotaModel>> response) {
                        setLoading(false);
                        if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                            int remaining = response.body().getData().getFreeRemaining();
                            sessionManager.updateFreeRemaining(remaining);
                            if (remaining <= 0 && !"edit".equals(mode)) {
                                showPaymentDialog();
                            } else {
                                saveResume(false);
                            }
                        } else {
                            fallbackToCheckQuota();
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiResponse<QuotaModel>> call, Throwable t) {
                        setLoading(false);
                        fallbackToCheckQuota();
                    }
                });
    }

    private void fallbackToCheckQuota() {
        int remaining = sessionManager.getFreeRemaining();
        if (remaining <= 0 && !"edit".equals(mode)) {
            showPaymentDialog();
        } else {
            saveResume(false);
        }
    }

    private void showPaymentDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Daily Limit Reached")
                .setMessage("You've used your 2 free resumes today.\n\nWatch a short ad to unlock a free resume.")
                .setPositiveButton("Watch Ad (Free)", (d, w) -> startWatchAd())
                .setNegativeButton("Cancel", null)
                .show();
    }
    private void startWatchAd() {
        Intent intent = new Intent(this, WatchAdActivity.class);
        startActivityForResult(intent, WatchAdActivity.REQUEST_WATCH_AD);
    }


    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_PDF_REQUEST && resultCode == RESULT_OK && data != null) {
            selectedPdfUri = data.getData();
            tvPdfSelected.setText("✅ " + getFileNameFromUri(selectedPdfUri));
        }

        // ✅ Handle rewarded ad completion
        if (requestCode == WatchAdActivity.REQUEST_WATCH_AD && resultCode == RESULT_OK) {
            saveResumeAdUnlocked();
        }

    }
    private void saveResumeAdUnlocked() {
        String title = etResumeTitle.getText().toString().trim();
        if (title.isEmpty()) { AppUtils.showToast(this, "Please enter a resume title."); return; }

        Map<String, String> body = new HashMap<>();
        body.put("title", title);
        body.put("templateId", templateId);
        body.put("resumeData", buildResumeDataJson());
        String jd = etJobDescription.getText().toString().trim();
        if (!jd.isEmpty()) body.put("jobDescription", jd);

        setLoading(true);
        ApiClient.getApiService(this).createResumeAdUnlock(body)
                .enqueue(new Callback<ApiResponse<ResumeModel>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<ResumeModel>> call,
                                           Response<ApiResponse<ResumeModel>> response) {
                        setLoading(false);
                        if (response.isSuccessful() && response.body() != null
                                && response.body().isSuccess()) {
                            resumeId = response.body().getData().getId();
                            AppUtils.showToast(ResumeEditorActivity.this, "Resume created with ad credit! ✅");
                            btnPreview.setEnabled(true);
                            btnAtsScore.setEnabled(true);
                        } else {
                            String msg = response.body() != null ? response.body().getMessage() : "Failed.";
                            AppUtils.showToast(ResumeEditorActivity.this, msg);
                        }
                    }
                    @Override
                    public void onFailure(Call<ApiResponse<ResumeModel>> call, Throwable t) {
                        setLoading(false);
                        AppUtils.showToast(ResumeEditorActivity.this, "Network error.");
                    }
                });
    }

    private void saveResume(boolean isPaid) {
        if ("upload".equals(mode)) {
            uploadPdf(isPaid);
            return;
        }

        String title = etResumeTitle.getText().toString().trim();
        if (title.isEmpty()) {
            AppUtils.showToast(this, "Please enter a resume title."); return;
        }
        String resumeDataJson = buildResumeDataJson();
        String jd = etJobDescription.getText().toString().trim();

        Map<String, String> body = new HashMap<>();
        body.put("title",       title);
        body.put("templateId",  templateId);
        body.put("resumeData",  resumeDataJson);
        body.put("experienceLevel", "EXPERIENCED");   // or FRESHER based on user selection
        body.put("creationMethod", "FORM");
        if (!jd.isEmpty()) body.put("jobDescription", jd);

        setLoading(true);
        Call<ApiResponse<ResumeModel>> call;
        if ("edit".equals(mode) && resumeId != null) {
            call = ApiClient.getApiService(this).updateResume(resumeId, body);
        } else {
            call = ApiClient.getApiService(this).createResume(body);
        }

        call.enqueue(new Callback<ApiResponse<ResumeModel>>() {
            @Override
            public void onResponse(Call<ApiResponse<ResumeModel>> call, Response<ApiResponse<ResumeModel>> response) {
                setLoading(false);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    ResumeModel saved = response.body().getData();
                    resumeId = saved.getId();
                    if (!isPaid) sessionManager.updateFreeRemaining(sessionManager.getFreeRemaining() - 1);
                    AppUtils.showToast(ResumeEditorActivity.this, "Resume saved! ✅");
                    btnPreview.setEnabled(true);
                    btnAtsScore.setEnabled(true);
                } else {
                    String msg = response.body() != null ? response.body().getMessage() : "Save failed.";
                    AppUtils.showToast(ResumeEditorActivity.this, msg);
                }
            }
            @Override
            public void onFailure(Call<ApiResponse<ResumeModel>> call, Throwable t) {
                setLoading(false);
                AppUtils.showToast(ResumeEditorActivity.this, "Network error.");
            }
        });
    }

    private void uploadPdf(boolean isPaid) {
        if (selectedPdfUri == null) {
            AppUtils.showToast(this, "Please select a PDF file first.");
            return;
        }
        setLoading(true);
        try {
            InputStream is = getContentResolver().openInputStream(selectedPdfUri);
            byte[] bytes = getBytes(is);
            is.close();

            RequestBody reqFile = RequestBody.create(bytes, MediaType.parse("application/pdf"));
            MultipartBody.Part filePart = MultipartBody.Part.createFormData("file",
                    getFileNameFromUri(selectedPdfUri), reqFile);

            String jd = etJobDescription.getText().toString().trim();
            RequestBody jdBody = RequestBody.create(jd, MediaType.parse("text/plain"));
            RequestBody expLevel = RequestBody.create("EXPERIENCED", MediaType.parse("text/plain"));

            Call<ApiResponse<ResumeModel>> call;
            if (isPaid) {
                call = ApiClient.getApiService(this).uploadResumePaid(filePart, true, false);
            } else {
                call = ApiClient.getApiService(this).uploadResume(filePart, jdBody, expLevel);
            }

            call.enqueue(new Callback<ApiResponse<ResumeModel>>() {
                @Override
                public void onResponse(Call<ApiResponse<ResumeModel>> call,
                                       Response<ApiResponse<ResumeModel>> response) {
                    setLoading(false);
                    if (response.isSuccessful() && response.body() != null
                            && response.body().isSuccess()) {
                        ResumeModel saved = response.body().getData();
                        resumeId = saved.getId();
                        if (!isPaid) {
                            sessionManager.updateFreeRemaining(
                                    sessionManager.getFreeRemaining() - 1);
                        }
                        AppUtils.showToast(ResumeEditorActivity.this,
                                "Resume uploaded & analyzed! ✅");
                        Intent intent = new Intent(ResumeEditorActivity.this,
                                AtsScoreActivity.class);
                        intent.putExtra("resumeId", resumeId);
                        startActivity(intent);
                    } else {
                        String msg = response.body() != null
                                ? response.body().getMessage()
                                : "Upload failed.";
                        AppUtils.showToast(ResumeEditorActivity.this, msg);
                    }
                }

                @Override
                public void onFailure(Call<ApiResponse<ResumeModel>> call, Throwable t) {
                    setLoading(false);
                    AppUtils.showToast(ResumeEditorActivity.this, "Network error.");
                }
            });

        } catch (Exception e) {
            setLoading(false);
            AppUtils.showToast(this, "Failed to read PDF: " + e.getMessage());
        }
    }
    private void previewOrDownload() {
        if (resumeId == null) { AppUtils.showToast(this, "Save resume first."); return; }
        showDownloadDialog();
    }

    private void showDownloadDialog() {
        android.widget.EditText input = new android.widget.EditText(this);
        String defaultName = etResumeTitle.getText().toString().trim();
        input.setText(AppUtils.sanitizeFilename(defaultName.isEmpty() ? "my_resume" : defaultName));
        input.setHint("Enter filename (without .pdf)");
        input.setPadding(48, 24, 48, 8);

        new AlertDialog.Builder(this)
                .setTitle("Download PDF")
                .setMessage("Enter filename for your PDF:")
                .setView(input)
                .setPositiveButton("Download", (d, w) -> {
                    String filename = AppUtils.sanitizeFilename(input.getText().toString().trim());
                    final String finalFilename = filename;

                    // Show interstitial ad FIRST, then download
                    AdManager.loadAndShowInterstitial(this, new AdManager.AdCompleteListener() {
                        @Override
                        public void onAdComplete(boolean watched) {
                            downloadPdf(resumeId, finalFilename);
                        }
                        @Override
                        public void onAdFailed(String reason) {
                            // Ad failed — still allow download
                            downloadPdf(resumeId, finalFilename);
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void downloadPdf(String id, String filename) {
        setLoading(true);
        ApiClient.getApiService(this).downloadResume(id, filename)
                .enqueue(new Callback<ResponseBody>() {
                    @Override
                    public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                        setLoading(false);
                        if (response.isSuccessful() && response.body() != null) {
                            try {
                                byte[] bytes = response.body().bytes();
                                java.io.File file = AppUtils.savePdfToDownloads(ResumeEditorActivity.this, bytes, filename);
                                AppUtils.showToast(ResumeEditorActivity.this, "Saved: " + file.getName());
                                AppUtils.openPdf(ResumeEditorActivity.this, file);
                            } catch (Exception e) {
                                AppUtils.showToast(ResumeEditorActivity.this, "Save failed: " + e.getMessage());
                            }
                        }
                    }
                    @Override
                    public void onFailure(Call<ResponseBody> call, Throwable t) {
                        setLoading(false);
                        AppUtils.showToast(ResumeEditorActivity.this, "Download failed.");
                    }
                });
    }

    private void openAtsScore() {
        if (resumeId == null) { AppUtils.showToast(this, "Save resume first."); return; }
        Intent intent = new Intent(this, AtsScoreActivity.class);
        intent.putExtra("resumeId", resumeId);
        startActivity(intent);
    }

    private void openFilePicker() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("application/pdf");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        try {
            startActivityForResult(Intent.createChooser(intent, "Select Resume PDF"), PICK_PDF_REQUEST);
        } catch (android.content.ActivityNotFoundException e) {
            AppUtils.showToast(this, "No file manager app found. Please install one.");
        }
    }

    private String buildResumeDataJson() {
        String techList   = etSkillsTech.getText().toString().trim();
        String toolsList  = etSkillsTools.getText().toString().trim();
        String softList   = etSkillsSoft.getText().toString().trim();

        // Build minimal JSON from form fields
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"personalInfo\":{");
        sb.append("\"name\":").append(q(etFullName.getText().toString().trim())).append(",");
        sb.append("\"email\":").append(q(etEmail.getText().toString().trim())).append(",");
        sb.append("\"phone\":").append(q(etPhone.getText().toString().trim())).append(",");
        sb.append("\"location\":").append(q(etLocation.getText().toString().trim())).append(",");
        sb.append("\"linkedin\":").append(q(etLinkedin.getText().toString().trim())).append(",");
        sb.append("\"github\":").append(q(etGithub.getText().toString().trim()));
        sb.append("},");
        sb.append("\"summary\":").append(q(etSummary.getText().toString().trim())).append(",");

        // Dynamic Experience
        sb.append("\"experience\":[");
        for (int i = 0; i < containerExperience.getChildCount(); i++) {
            View v = containerExperience.getChildAt(i);
            EditText etCompany = v.findViewById(R.id.etExpCompany);
            EditText etPos = v.findViewById(R.id.etExpPosition);
            EditText etStart = v.findViewById(R.id.etExpStart);
            EditText etEnd = v.findViewById(R.id.etExpEnd);
            EditText etDesc = v.findViewById(R.id.etExpDesc);

            if (i > 0) sb.append(",");
            sb.append("{");
            sb.append("\"company\":").append(q(etCompany.getText().toString().trim())).append(",");
            sb.append("\"position\":").append(q(etPos.getText().toString().trim())).append(",");
            sb.append("\"startDate\":").append(q(etStart.getText().toString().trim())).append(",");
            sb.append("\"endDate\":").append(q(etEnd.getText().toString().trim())).append(",");
            sb.append("\"current\":false,");
            sb.append("\"description\":[").append(buildBullets(etDesc.getText().toString().trim())).append("]");
            sb.append("}");
        }
        sb.append("],");

        // Dynamic Education
        sb.append("\"education\":[");
        for (int i = 0; i < containerEducation.getChildCount(); i++) {
            View v = containerEducation.getChildAt(i);
            EditText etInst = v.findViewById(R.id.etEduInstitution);
            EditText etDeg = v.findViewById(R.id.etEduDegree);
            EditText etField = v.findViewById(R.id.etEduField);
            EditText etStart = v.findViewById(R.id.etEduStart);
            EditText etEnd = v.findViewById(R.id.etEduEnd);
            EditText etGrade = v.findViewById(R.id.etEduGrade);

            if (i > 0) sb.append(",");
            sb.append("{");
            sb.append("\"institution\":").append(q(etInst.getText().toString().trim())).append(",");
            sb.append("\"degree\":").append(q(etDeg.getText().toString().trim())).append(",");
            sb.append("\"field\":").append(q(etField.getText().toString().trim())).append(",");
            sb.append("\"startDate\":").append(q(etStart.getText().toString().trim())).append(",");
            sb.append("\"endDate\":").append(q(etEnd.getText().toString().trim())).append(",");
            sb.append("\"grade\":").append(q(etGrade.getText().toString().trim()));
            sb.append("}");
        }
        sb.append("],");

        sb.append("\"skills\":{");
        sb.append("\"technical\":").append(buildStringArray(techList)).append(",");
        sb.append("\"tools\":").append(buildStringArray(toolsList)).append(",");
        sb.append("\"soft\":").append(buildStringArray(softList)).append(",");
        sb.append("\"languages\":[]");
        sb.append("},");

        // Dynamic Projects
        sb.append("\"projects\":[");
        for (int i = 0; i < containerProjects.getChildCount(); i++) {
            View v = containerProjects.getChildAt(i);
            EditText etName = v.findViewById(R.id.etProjectName);
            EditText etProjectSkills = v.findViewById(R.id.etProjectSkills);
            EditText etDesc = v.findViewById(R.id.etProjectDesc);
            EditText etTech = v.findViewById(R.id.etProjectTech);
            EditText etProjectLink = v.findViewById(R.id.etProjectLink);

            if (i > 0) sb.append(",");
            sb.append("{");
            sb.append("\"name\":").append(q(etName.getText().toString().trim())).append(",");
            sb.append("\"skills\":").append(buildStringArray(etProjectSkills.getText().toString().trim())).append(",");
            sb.append("\"description\":").append(q(etDesc.getText().toString().trim())).append(",");
            sb.append("\"technologies\":").append(buildStringArray(etTech.getText().toString().trim())).append(",");
            sb.append("\"link\":").append(q(etProjectLink.getText().toString().trim()));
            sb.append("}");
        }
        sb.append("],");

        // Dynamic Certifications
        sb.append("\"certifications\":[");
        for (int i = 0; i < containerCertifications.getChildCount(); i++) {
            View v = containerCertifications.getChildAt(i);
            EditText etName = v.findViewById(R.id.etCertName);
            EditText etIss = v.findViewById(R.id.etCertIssuer);
            EditText etDate = v.findViewById(R.id.etCertDate);

            if (i > 0) sb.append(",");
            sb.append("{");
            sb.append("\"name\":").append(q(etName.getText().toString().trim())).append(",");
            sb.append("\"issuer\":").append(q(etIss.getText().toString().trim())).append(",");
            sb.append("\"date\":").append(q(etDate.getText().toString().trim()));
            sb.append("}");
        }
        sb.append("]");

        sb.append("}");
        return sb.toString();
    }

    private String q(String s) {
        return "\"" + s.replace("\"", "'") + "\"";
    }

    private String buildStringArray(String commaSeparated) {
        if (commaSeparated.isEmpty()) return "[]";
        String[] parts = commaSeparated.split(",");
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < parts.length; i++) {
            if (i > 0) sb.append(",");
            sb.append("\"").append(parts[i].trim().replace("\"", "'")).append("\"");
        }
        return sb.append("]").toString();
    }

    private String buildBullets(String text) {
        if (text.isEmpty()) return "";
        String[] lines = text.split("\n");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < lines.length; i++) {
            if (!lines[i].trim().isEmpty()) {
                if (sb.length() > 0) sb.append(",");
                sb.append("\"").append(lines[i].trim().replace("\"", "'")).append("\"");
            }
        }
        return sb.toString();
    }

    private String getFileNameFromUri(Uri uri) {
        String path = uri.getPath();
        if (path == null) return "resume.pdf";
        int slash = path.lastIndexOf('/');
        return slash >= 0 ? path.substring(slash + 1) : path;
    }

    private void setLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnSave.setEnabled(!loading);
        if (loading) AppUtils.hideKeyboard(this);
    }

    @Override
    public boolean onSupportNavigateUp() { finish(); return true; }
    private byte[] getBytes(InputStream is) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        int nRead;
        byte[] data = new byte[4096];
        while ((nRead = is.read(data, 0, data.length)) != -1) {
            buffer.write(data, 0, nRead);
        }
        buffer.flush();
        return buffer.toByteArray();
    }
}

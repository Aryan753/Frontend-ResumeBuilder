package com.example.myapplication222.model;

import com.google.gson.annotations.SerializedName;
public class ResumeModel {
    @SerializedName("id") private String id;
    @SerializedName("title") private String title;
    @SerializedName("fileName") private String fileName;
    @SerializedName("templateId") private String templateId;
    @SerializedName("resumeData") private String resumeData;
    @SerializedName("atsScore") private Double atsScore;
    @SerializedName("atsFeedback") private String atsFeedback;
    @SerializedName("status") private String status;
    @SerializedName("isPaid") private boolean isPaid;
    @SerializedName("createdAt") private String createdAt;
    public String getId() { return id; }
    public String getTitle() { return title != null ? title : "Untitled"; }
    public String getFileName() { return fileName; }
    public String getTemplateId() { return templateId != null ? templateId : "template_1"; }
    public String getResumeData() { return resumeData; }
    public Double getAtsScore() { return atsScore; }
    public String getAtsFeedback() { return atsFeedback; }
    public String getStatus() { return status; }
    public boolean isPaid() { return isPaid; }
    public String getCreatedAt() { return createdAt; }
    public void setTitle(String t) { this.title = t; }
    public void setTemplateId(String t) { this.templateId = t; }
    public void setResumeData(String d) { this.resumeData = d; }
}


package com.example.myapplication222.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;
public class AtsScoreModel {
    @SerializedName("score") private double score;
    @SerializedName("grade") private String grade;
    @SerializedName("strengths") private List<String> strengths;
    @SerializedName("improvements") private List<String> improvements;
    @SerializedName("missingKeywords") private List<String> missingKeywords;
    @SerializedName("summary") private String summary;
    public double getScore() { return score; }
    public String getGrade() { return grade; }
    public List<String> getStrengths() { return strengths; }
    public List<String> getImprovements() { return improvements; }
    public List<String> getMissingKeywords() { return missingKeywords; }
    public String getSummary() { return summary; }
}

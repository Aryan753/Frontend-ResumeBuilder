package com.example.myapplication222.model;

public class TemplateModel {
    private String id;
    private String name;
    private String description;
    private int previewColor;
    private boolean isSelected;
    public TemplateModel(String id, String name, String description, int previewColor) {
        this.id = id; this.name = name; this.description = description; this.previewColor = previewColor;
    }
    public String getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public int getPreviewColor() { return previewColor; }
    public boolean isSelected() { return isSelected; }
    public void setSelected(boolean s) { this.isSelected = s; }
}


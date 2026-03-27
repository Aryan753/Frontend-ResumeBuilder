package com.example.myapplication222.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;


import com.example.myapplication222.R;
import com.example.myapplication222.adaptar.TemplateAdapter;
import com.example.myapplication222.model.TemplateModel;
import com.example.myapplication222.util.AppUtils;

import java.util.Arrays;
import java.util.List;

public class TemplatePickerActivity extends AppCompatActivity implements TemplateAdapter.TemplateClickListener {

    private RecyclerView rvTemplates;
    private Button btnNext;
    private TemplateAdapter adapter;
    private String selectedTemplateId = "template_1";

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_template_picker);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Choose Template");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        rvTemplates = findViewById(R.id.rvTemplates);
        btnNext     = findViewById(R.id.btnNext);

        List<TemplateModel> templates = Arrays.asList(
                new TemplateModel("template_1", "Classic Professional",
                        "Clean blue header. Best for IT, Finance, Consulting.", 0xFF1A3A5C),
                new TemplateModel("template_2", "Modern Dark Sidebar",
                        "Dark sidebar with skill bars. Great for Designers, Developers.", 0xFF2D2D2D),
                new TemplateModel("template_3", "Minimal Clean",
                        "Elegant serif font. Ideal for Academia, Research, Writers.", 0xFF888888),
                new TemplateModel("template_4", "Creative Green",
                        "Vibrant green accents. Perfect for Marketing, Sales, Startups.", 0xFF1B6B3A),
                new TemplateModel("template_5", "Executive Black",
                        "Bold gold + black. For Senior, Management, Executive roles.", 0xFF111111)
        );
        templates.get(0).setSelected(true);

        adapter = new TemplateAdapter(templates, this);
        rvTemplates.setLayoutManager(new GridLayoutManager(this, 2));
        rvTemplates.setAdapter(adapter);

        btnNext.setOnClickListener(v -> {
            Intent intent = new Intent(this, ResumeEditorActivity.class);
            intent.putExtra("templateId", selectedTemplateId);
            intent.putExtra("mode", "create");
            startActivity(intent);
            finish(); // Remove from back stack
        });
    }

    @Override
    public void onTemplateSelected(TemplateModel template) {
        selectedTemplateId = template.getId();
        AppUtils.showToast(this, template.getName() + " selected");
    }

    @Override
    public boolean onSupportNavigateUp() { finish(); return true; }
}

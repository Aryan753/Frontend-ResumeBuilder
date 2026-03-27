package com.example.myapplication222.adaptar;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication222.R;
import com.example.myapplication222.model.ResumeModel;
import com.example.myapplication222.util.AppUtils;


import java.util.List;

public class ResumeAdapter extends RecyclerView.Adapter<ResumeAdapter.ResumeViewHolder> {

    public interface ResumeClickListener {
        void onResumeClick(ResumeModel resume);
        void onDownloadClick(ResumeModel resume);
        void onAtsClick(ResumeModel resume);
        void onDeleteClick(ResumeModel resume);
    }

    private final Context context;
    private List<ResumeModel> resumes;
    private final ResumeClickListener listener;


    public ResumeAdapter(Context context, List<ResumeModel> resumes, ResumeClickListener listener) {
        this.context  = context;
        this.resumes  = resumes;
        this.listener = listener;
    }

    public void updateData(List<ResumeModel> newData) {
        this.resumes = newData;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ResumeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_resume, parent, false);
        return new ResumeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ResumeViewHolder holder, int position) {
        ResumeModel resume = resumes.get(position);
        holder.bind(resume);
    }

    @Override
    public int getItemCount() { return resumes.size(); }

    class ResumeViewHolder extends RecyclerView.ViewHolder {

        private final TextView tvTitle, tvDate, tvStatus, tvAtsScore, tvTemplate;
        private final ImageButton btnDownload, btnAts, btnDelete;
        private final View atsScoreContainer;

        ResumeViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle          = itemView.findViewById(R.id.tvTitle);
            tvDate           = itemView.findViewById(R.id.tvDate);
            tvStatus         = itemView.findViewById(R.id.tvStatus);
            tvAtsScore       = itemView.findViewById(R.id.tvAtsScore);
            tvTemplate       = itemView.findViewById(R.id.tvTemplate);
            btnDownload      = itemView.findViewById(R.id.btnDownload);
            btnAts           = itemView.findViewById(R.id.btnAts);
            btnDelete        = itemView.findViewById(R.id.btnDelete);
            atsScoreContainer = itemView.findViewById(R.id.atsScoreContainer);
        }

        void bind(ResumeModel resume) {
            tvTitle.setText(resume.getTitle());
            tvDate.setText(AppUtils.formatDate(resume.getCreatedAt()));
            tvTemplate.setText(templateName(resume.getTemplateId()));

            // ATS Score display
            if (resume.getAtsScore() != null) {
                atsScoreContainer.setVisibility(View.VISIBLE);
                tvAtsScore.setText(String.format("%.0f%%", resume.getAtsScore()));
                tvAtsScore.setTextColor(AppUtils.getAtsGradeColorRes(resume.getAtsScore()));
            } else {
                atsScoreContainer.setVisibility(View.GONE);
            }

            // Status badge
            String status = resume.getStatus() != null ? resume.getStatus() : "DRAFT";
            tvStatus.setText(status);
            switch (status) {
                case "OPTIMIZED": tvStatus.setTextColor(0xFF27AE60); break;
                case "COMPLETED": tvStatus.setTextColor(0xFF2E86C1); break;
                default:          tvStatus.setTextColor(0xFF888888);
            }

            // Click listeners
            itemView.setOnClickListener(v -> listener.onResumeClick(resume));
            btnDownload.setOnClickListener(v -> listener.onDownloadClick(resume));
            btnAts.setOnClickListener(v -> listener.onAtsClick(resume));
            btnDelete.setOnClickListener(v -> listener.onDeleteClick(resume));
        }

        private String templateName(String id) {
            if (id == null) return "Classic";
            return switch (id) {
                case "template_2" -> "Modern Dark";
                case "template_3" -> "Minimal";
                case "template_4" -> "Creative";
                case "template_5" -> "Executive";
                default           -> "Classic";
            };
        }
    }
}


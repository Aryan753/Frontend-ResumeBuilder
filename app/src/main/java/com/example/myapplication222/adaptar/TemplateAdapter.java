package com.example.myapplication222.adaptar;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;


import com.example.myapplication222.R;
import com.example.myapplication222.model.TemplateModel;

import java.util.List;

public class TemplateAdapter extends RecyclerView.Adapter<TemplateAdapter.TemplateViewHolder> {

    public interface TemplateClickListener {
        void onTemplateSelected(TemplateModel template);
    }

    private final List<TemplateModel> templates;
    private final TemplateClickListener listener;
    private int selectedPos = 0;

    public TemplateAdapter(List<TemplateModel> templates, TemplateClickListener listener) {
        this.templates = templates;
        this.listener  = listener;
    }

    @NonNull
    @Override
    public TemplateViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_template, parent, false);
        return new TemplateViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull TemplateViewHolder holder, int position) {
        TemplateModel t = templates.get(position);
        holder.bind(t, position == selectedPos);
        holder.itemView.setOnClickListener(v -> {
            int prev = selectedPos;
            selectedPos = holder.getAdapterPosition();
            notifyItemChanged(prev);
            notifyItemChanged(selectedPos);
            listener.onTemplateSelected(templates.get(selectedPos));
        });
    }

    @Override
    public int getItemCount() { return templates.size(); }

    static class TemplateViewHolder extends RecyclerView.ViewHolder {
        private final View colorStrip;
        private final TextView tvName, tvDesc, tvSelected;

        TemplateViewHolder(@NonNull View itemView) {
            super(itemView);
            colorStrip = itemView.findViewById(R.id.colorStrip);
            tvName     = itemView.findViewById(R.id.tvName);
            tvDesc     = itemView.findViewById(R.id.tvDesc);
            tvSelected = itemView.findViewById(R.id.tvSelected);
        }

        void bind(TemplateModel t, boolean selected) {
            colorStrip.setBackgroundColor(t.getPreviewColor());
            tvName.setText(t.getName());
            tvDesc.setText(t.getDescription());
            tvSelected.setVisibility(selected ? View.VISIBLE : View.GONE);
            itemView.setSelected(selected);
            itemView.setAlpha(selected ? 1.0f : 0.85f);
        }
    }
}


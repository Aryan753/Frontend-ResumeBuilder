package com.example.myapplication222.adaptar;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Switch;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;


import com.example.myapplication222.R;
import com.example.myapplication222.model.UserSummaryModel;

import java.util.List;

public class AdminUserAdapter extends RecyclerView.Adapter<AdminUserAdapter.ViewHolder> {


    public interface OnToggleUser { void onToggle(String userId); }

    private final Context context;
    private List<UserSummaryModel> users;
    private final OnToggleUser toggleListener;

    public AdminUserAdapter(Context context, List<UserSummaryModel> users, OnToggleUser listener) {
        this.context = context;
        this.users = users;
        this.toggleListener = listener;
    }

    public void updateData(List<UserSummaryModel> newUsers) {
        this.users = newUsers;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_admin_user, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int pos) {
        UserSummaryModel u = users.get(pos);
        h.tvName.setText(u.getName() != null ? u.getName() : "Unknown");
        h.tvEmail.setText(u.getEmail() != null ? u.getEmail() : "");
        h.tvResumes.setText("Resumes: " + u.getTotalResumes());
        h.tvPaid.setText("Paid: ₹" + String.format("%.2f", u.getTotalPaid()));
        h.tvJoined.setText("Joined: " + (u.getJoinedDate() != null ? u.getJoinedDate() : ""));
        h.tvLastSeen.setText("Last seen: " + (u.getLastSeen() != null ? u.getLastSeen() : "Never"));
        h.switchActive.setChecked(u.isActive());
        h.switchActive.setOnCheckedChangeListener(null);
        h.switchActive.setOnCheckedChangeListener((btn, checked) -> {
            if (toggleListener != null) toggleListener.onToggle(u.getId());
        });
    }

    @Override
    public int getItemCount() { return users != null ? users.size() : 0; }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvEmail, tvResumes, tvPaid, tvJoined, tvLastSeen;
        Switch switchActive;
        ViewHolder(@NonNull View v) {
            super(v);
            tvName     = v.findViewById(R.id.tvName);
            tvEmail    = v.findViewById(R.id.tvEmail);
            tvResumes  = v.findViewById(R.id.tvResumes);
            tvPaid     = v.findViewById(R.id.tvPaid);
            tvJoined   = v.findViewById(R.id.tvJoined);
            tvLastSeen = v.findViewById(R.id.tvLastSeen);
            switchActive = v.findViewById(R.id.switchActive);
        }
    }
}


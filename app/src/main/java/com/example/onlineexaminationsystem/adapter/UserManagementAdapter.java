package com.example.onlineexaminationsystem.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.onlineexaminationsystem.R;
import com.example.onlineexaminationsystem.model.User;

import java.util.ArrayList;
import java.util.List;

public class UserManagementAdapter extends RecyclerView.Adapter<UserManagementAdapter.UserViewHolder> {

    public interface OnUserClickListener {
        void onEdit(User user);
        void onDelete(User user);
    }

    private List<User> userList = new ArrayList<>();
    private final OnUserClickListener listener;

    public UserManagementAdapter(OnUserClickListener listener) {
        this.listener = listener;
    }

    public void setUsers(List<User> users) {
        this.userList = users;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_user_manage, parent, false);
        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        User u = userList.get(position);
        holder.tvName.setText(u.getName());
        holder.tvRoleBadge.setText(u.getRole());

        if (u.isTeacher()) {
            holder.tvRoleBadge.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), R.drawable.bg_badge_pass));
            holder.tvRoleBadge.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.pass_green));
        } else if (u.isAdmin()) {
            holder.tvRoleBadge.setBackgroundColor(0xFFFEF3C7);
            holder.tvRoleBadge.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.warning_yellow));
        } else {
            holder.tvRoleBadge.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), R.drawable.bg_badge_tag));
            holder.tvRoleBadge.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.primary));
        }

        holder.tvCodeEmail.setText("ID: " + (u.getUserCodeId() != null ? u.getUserCodeId() : "N/A") + " | " + u.getEmail());
        holder.tvDeptCourse.setText("Dept: " + (u.getDepartment() != null ? u.getDepartment() : "General") +
                " | Course: " + (u.getCourse() != null ? u.getCourse() : "All") +
                (u.isStudent() ? " | Year " + u.getAcademicYear() : ""));

        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) listener.onEdit(u);
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDelete(u);
        });
    }

    @Override
    public int getItemCount() {
        return userList.size();
    }

    static class UserViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvRoleBadge, tvCodeEmail, tvDeptCourse;
        ImageButton btnEdit, btnDelete;

        public UserViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvUserName);
            tvRoleBadge = itemView.findViewById(R.id.tvUserRoleBadge);
            tvCodeEmail = itemView.findViewById(R.id.tvUserCodeEmail);
            tvDeptCourse = itemView.findViewById(R.id.tvUserDeptCourse);
            btnEdit = itemView.findViewById(R.id.btnEditUser);
            btnDelete = itemView.findViewById(R.id.btnDeleteUser);
        }
    }
}

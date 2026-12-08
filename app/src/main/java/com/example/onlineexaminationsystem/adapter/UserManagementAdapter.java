package com.example.onlineexaminationsystem.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.onlineexaminationsystem.R;
import com.example.onlineexaminationsystem.model.Course;
import com.example.onlineexaminationsystem.model.User;

import java.util.ArrayList;
import java.util.Set;
import java.util.TreeSet;
import java.util.List;

public class UserManagementAdapter extends RecyclerView.Adapter<UserManagementAdapter.UserViewHolder> {

    public interface OnUserClickListener {
        void onEdit(User user);
        void onDelete(User user);
        void onResetPassword(User user);
        void onToggleBlock(User user);
    }

    private List<User> userList = new ArrayList<>();
    private List<User> allUsers = new ArrayList<>();
    private List<Course> courses = new ArrayList<>();
    private final OnUserClickListener listener;

    public UserManagementAdapter(OnUserClickListener listener) {
        this.listener = listener;
    }

    public void setUsers(List<User> users) {
        this.allUsers = new ArrayList<>(users);
        this.userList = new ArrayList<>(users);
        notifyDataSetChanged();
    }

    public void setCourses(List<Course> courses) {
        this.courses = courses == null ? new ArrayList<>() : new ArrayList<>(courses);
        notifyDataSetChanged();
    }

    public void filter(String query) {
        String normalized = query == null ? "" : query.trim().toLowerCase(java.util.Locale.ROOT);
        userList = new ArrayList<>();
        for (User user : allUsers) {
            String searchable = ((user.getUserCodeId() == null ? "" : user.getUserCodeId()) + " " +
                    (user.getName() == null ? "" : user.getName()) + " " +
                    (user.getEmail() == null ? "" : user.getEmail())).toLowerCase(java.util.Locale.ROOT);
            if (normalized.isEmpty() || searchable.contains(normalized)) userList.add(user);
        }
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

        holder.tvCodeEmail.setText("ID: " + valueOr(u.getUserCodeId(), "N/A") +
                " | " + valueOr(u.getEmail(), "Not provided"));
        if (u.isAdmin()) {
            holder.tvDeptCourse.setVisibility(View.VISIBLE);
            holder.tvDeptCourse.setText("Phone: " + valueOr(u.getPhone(), "Not provided") +
                    "  |  Gender: " + valueOr(u.getGender(), "Not provided") +
                    (u.isBlocked() ? "\nAccount blocked" : ""));
        } else {
            holder.tvDeptCourse.setVisibility(View.VISIBLE);
            String yearInfo = u.isTeacher() ? getAssignedCourseYears(u) : "";
            holder.tvDeptCourse.setText("Department: " + valueOr(u.getDepartment(), "Not assigned") +
                    "\nCourses: " + valueOr(u.getCourse(), "Not assigned") +
                    (yearInfo.isEmpty() ? "" : "\n" + yearInfo) +
                    (u.isStudent() ? "\nYear " + u.getAcademicYear() : "") +
                    "\nPhone: " + valueOr(u.getPhone(), "Not provided") +
                    "  |  Gender: " + valueOr(u.getGender(), "Not provided") +
                    (u.isBlocked() ? "\nAccount blocked" : ""));
        }
        holder.btnBlock.setText(u.isBlocked() ? "Unblock" : "Block");
        holder.btnBlock.setVisibility(u.isAdmin() && !u.isBlocked() ? View.GONE : View.VISIBLE);
        holder.btnBlock.setTextColor(ContextCompat.getColor(holder.itemView.getContext(),
                u.isBlocked() ? R.color.pass_green : R.color.warning_yellow));

        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) listener.onEdit(u);
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDelete(u);
        });
        holder.btnResetPassword.setOnClickListener(v -> {
            if (listener != null) listener.onResetPassword(u);
        });
        holder.btnBlock.setOnClickListener(v -> {
            if (listener != null) listener.onToggleBlock(u);
        });
    }

    private String getAssignedCourseYears(User teacher) {
        Set<Integer> years = new TreeSet<>();
        List<String> assignedCourses = teacher.getCourseList();
        boolean allCoursesAssigned = assignedCourses.size() == 1
                && "All".equalsIgnoreCase(assignedCourses.get(0));
        for (Course course : courses) {
            if (allCoursesAssigned || containsIgnoreCase(assignedCourses, course.getTitle())) {
                if (course.getAcademicYear() > 0) years.add(course.getAcademicYear());
            }
        }
        if (years.isEmpty()) return "";

        List<String> labels = new ArrayList<>();
        for (Integer year : years) labels.add("Year " + year);
        return "Course years: " + android.text.TextUtils.join(", ", labels);
    }

    private boolean containsIgnoreCase(List<String> values, String expected) {
        if (expected == null) return false;
        for (String value : values) {
            if (expected.equalsIgnoreCase(value)) return true;
        }
        return false;
    }

    private String valueOr(String value, String fallback) {
        return value == null || value.trim().isEmpty() ? fallback : value;
    }

    @Override
    public int getItemCount() {
        return userList.size();
    }

    static class UserViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvRoleBadge, tvCodeEmail, tvDeptCourse;
        com.google.android.material.button.MaterialButton btnEdit, btnDelete, btnResetPassword, btnBlock;

        public UserViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvUserName);
            tvRoleBadge = itemView.findViewById(R.id.tvUserRoleBadge);
            tvCodeEmail = itemView.findViewById(R.id.tvUserCodeEmail);
            tvDeptCourse = itemView.findViewById(R.id.tvUserDeptCourse);
            btnEdit = itemView.findViewById(R.id.btnEditUser);
            btnDelete = itemView.findViewById(R.id.btnDeleteUser);
            btnResetPassword = itemView.findViewById(R.id.btnResetPassword);
            btnBlock = itemView.findViewById(R.id.btnBlockUser);
        }
    }
}

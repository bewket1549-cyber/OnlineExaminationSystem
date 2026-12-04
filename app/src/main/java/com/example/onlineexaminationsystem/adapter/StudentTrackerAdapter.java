package com.example.onlineexaminationsystem.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.onlineexaminationsystem.R;
import com.example.onlineexaminationsystem.database.DatabaseHelper;
import com.example.onlineexaminationsystem.model.User;

import java.util.ArrayList;
import java.util.List;

public class StudentTrackerAdapter extends RecyclerView.Adapter<StudentTrackerAdapter.TrackerViewHolder> {

    private List<User> studentList = new ArrayList<>();
    private final DatabaseHelper dbHelper;
    private final User currentUser;

    public StudentTrackerAdapter(DatabaseHelper dbHelper, User currentUser) {
        this.dbHelper = dbHelper;
        this.currentUser = currentUser;
    }

    public void setStudents(List<User> students) {
        this.studentList = students;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TrackerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_student_tracker, parent, false);
        return new TrackerViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TrackerViewHolder holder, int position) {
        User student = studentList.get(position);
        holder.tvName.setText(student.getName());
        holder.tvDetails.setText("ID: " + (student.getUserCodeId() != null ? student.getUserCodeId() : "N/A") +
                " | Dept: " + (student.getDepartment() != null ? student.getDepartment() : "N/A") +
                " | Year " + student.getAcademicYear());

        boolean hasSubmitted = false;
        if (dbHelper != null) {
            if (currentUser != null && currentUser.isTeacher()) {
                hasSubmitted = dbHelper.hasStudentSubmittedForTeacher(student.getId(), currentUser);
            } else {
                hasSubmitted = !dbHelper.getUserResults(student.getId()).isEmpty();
            }
        }

        if (hasSubmitted) {
            holder.tvStatusBadge.setText("✅ Submitted Test(s)");
            holder.tvStatusBadge.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), R.drawable.bg_badge_pass));
            holder.tvStatusBadge.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.pass_green));
        } else {
            holder.tvStatusBadge.setText("⏳ Not Taken Yet");
            holder.tvStatusBadge.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), R.drawable.bg_badge_fail));
            holder.tvStatusBadge.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.fail_red));
        }
    }

    @Override
    public int getItemCount() {
        return studentList.size();
    }

    static class TrackerViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvDetails, tvStatusBadge;

        public TrackerViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvTrackerStudentName);
            tvDetails = itemView.findViewById(R.id.tvTrackerStudentDetails);
            tvStatusBadge = itemView.findViewById(R.id.tvTrackerStatusBadge);
        }
    }
}

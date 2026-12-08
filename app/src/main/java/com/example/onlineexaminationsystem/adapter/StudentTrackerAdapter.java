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
import com.example.onlineexaminationsystem.model.ExamResult;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class StudentTrackerAdapter extends RecyclerView.Adapter<StudentTrackerAdapter.TrackerViewHolder> {

    public interface OnStudentClickListener {
        void onStudentClick(User student);
    }

    private List<User> studentList = new ArrayList<>();
    private List<User> allStudents = new ArrayList<>();
    private final DatabaseHelper dbHelper;
    private User currentUser;
    private List<ExamResult> studentResults = new ArrayList<>();
    private OnStudentClickListener studentClickListener;

    public StudentTrackerAdapter(DatabaseHelper dbHelper, User currentUser) {
        this.dbHelper = dbHelper;
        this.currentUser = currentUser;
    }

    public void setOnStudentClickListener(OnStudentClickListener listener) {
        studentClickListener = listener;
    }

    public void setCurrentUser(User currentUser) {
        this.currentUser = currentUser;
    }

    public void setStudents(List<User> students) {
        allStudents = new ArrayList<>(students);
        studentList = new ArrayList<>(students);
        if (dbHelper != null) {
            studentResults = currentUser != null && currentUser.isTeacher()
                    ? dbHelper.getResultsForTeacherStrict(currentUser) : dbHelper.getAllResults();
        } else {
            studentResults = new ArrayList<>();
        }
        notifyDataSetChanged();
    }

    public void filter(String query) {
        String normalized = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        studentList = new ArrayList<>();
        for (User student : allStudents) {
            String searchable = ((student.getUserCodeId() == null ? "" : student.getUserCodeId()) + " " +
                    (student.getName() == null ? "" : student.getName())).toLowerCase(Locale.ROOT);
            if (normalized.isEmpty() || searchable.contains(normalized)) studentList.add(student);
        }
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
                " | " + (student.getEmail() == null ? "No email" : student.getEmail()) +
                "\nDepartment: " + (student.getDepartment() != null ? student.getDepartment() : "N/A") +
                " | Year " + student.getAcademicYear() +
                "\nCourses: " + (student.getCourse() == null || student.getCourse().trim().isEmpty()
                ? "Not assigned" : student.getCourse()) +
                " | Phone: " + (student.getPhone() == null || student.getPhone().trim().isEmpty()
                ? "Not provided" : student.getPhone()));

        int submissionCount = 0;
        String latestSubmission = null;
        for (ExamResult result : studentResults) {
            if (result.getUserId() == student.getId()) {
                submissionCount++;
                if (latestSubmission == null && result.getTimestamp() != null) {
                    latestSubmission = result.getTimestamp();
                }
            }
        }
        String latestText = latestSubmission == null
                ? holder.itemView.getContext().getString(R.string.not_available) : latestSubmission;
        holder.tvDetails.append("\n" + holder.itemView.getContext().getString(
                R.string.tracker_submission_summary, submissionCount, latestText));

        if (submissionCount > 0) {
            holder.tvStatusBadge.setText(holder.itemView.getContext().getString(
                    R.string.tracker_submission_count, submissionCount));
            holder.tvStatusBadge.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), R.drawable.bg_badge_pass));
            holder.tvStatusBadge.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.pass_green));
        } else {
            holder.tvStatusBadge.setText(R.string.tracker_no_submissions);
            holder.tvStatusBadge.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), R.drawable.bg_badge_fail));
            holder.tvStatusBadge.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.fail_red));
        }

        holder.itemView.setOnClickListener(currentUser != null && currentUser.isAdmin() &&
                studentClickListener != null ? v -> studentClickListener.onStudentClick(student) : null);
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

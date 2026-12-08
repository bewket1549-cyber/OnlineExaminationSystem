package com.example.onlineexaminationsystem.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.onlineexaminationsystem.R;
import com.example.onlineexaminationsystem.model.Course;
import com.example.onlineexaminationsystem.model.Department;

import java.util.ArrayList;
import java.util.List;

public class CourseAdapter extends RecyclerView.Adapter<CourseAdapter.CourseViewHolder> {

    public interface OnCourseClickListener {
        void onEdit(Course course);
        void onDelete(Course course);
    }

    private List<Course> courseList = new ArrayList<>();
    private List<Course> allCourses = new ArrayList<>();
    private final OnCourseClickListener listener;

    public CourseAdapter(OnCourseClickListener listener) {
        this.listener = listener;
    }

    public void setCourses(List<Course> courses) {
        this.allCourses = new ArrayList<>(courses);
        this.courseList = new ArrayList<>(courses);
        notifyDataSetChanged();
    }

    public void setCourses(List<Course> courses, List<Department> departments) {
        setCourses(courses);
    }

    public void filter(String query) {
        String normalized = query == null ? "" : query.trim().toLowerCase(java.util.Locale.ROOT);
        courseList = new ArrayList<>();
        for (Course course : allCourses) {
            String searchable = (course.getTitle() + " " + course.getCode() + " " +
                    course.getDepartmentCode() + " " + course.getAcademicYear()).toLowerCase(java.util.Locale.ROOT);
            if (normalized.isEmpty() || searchable.contains(normalized)) courseList.add(course);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CourseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_course_manage, parent, false);
        return new CourseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CourseViewHolder holder, int position) {
        Course c = courseList.get(position);
        holder.tvTitle.setText(c.getTitle());
        holder.tvDetails.setText("Code: " + c.getCode() + " | Dept: " + c.getDepartmentCode() + " | Target: Year " + c.getAcademicYear());

        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) listener.onEdit(c);
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDelete(c);
        });
    }

    @Override
    public int getItemCount() {
        return courseList.size();
    }

    static class CourseViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDetails;
        com.google.android.material.button.MaterialButton btnEdit, btnDelete;

        public CourseViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvCourseTitle);
            tvDetails = itemView.findViewById(R.id.tvCourseDetails);
            btnEdit = itemView.findViewById(R.id.btnEditCourse);
            btnDelete = itemView.findViewById(R.id.btnDeleteCourse);
        }
    }
}

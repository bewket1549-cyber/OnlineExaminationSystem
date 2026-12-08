package com.example.onlineexaminationsystem.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.onlineexaminationsystem.R;
import com.example.onlineexaminationsystem.database.DatabaseHelper;
import com.example.onlineexaminationsystem.model.Exam;
import com.example.onlineexaminationsystem.model.Course;
import com.example.onlineexaminationsystem.model.User;
import com.example.onlineexaminationsystem.utils.MatchingQuestionUtils;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class ExamAdapter extends RecyclerView.Adapter<ExamAdapter.ExamViewHolder> {

    public interface OnExamClickListener {
        void onExamClick(Exam exam);
        void onEditClick(Exam exam);
        void onDeleteClick(Exam exam);
    }

    private List<Exam> examList = new ArrayList<>();
    private List<Exam> allExams = new ArrayList<>();
    private String currentFilter = "";
    private final OnExamClickListener listener;
    private final boolean isAdminOrTeacher;
    private final DatabaseHelper dbHelper;
    private final User currentUser;

    public ExamAdapter(OnExamClickListener listener, boolean isAdminOrTeacher, DatabaseHelper dbHelper, User currentUser) {
        this.listener = listener;
        this.isAdminOrTeacher = isAdminOrTeacher;
        this.dbHelper = dbHelper;
        this.currentUser = currentUser;
    }

    public void setExams(List<Exam> exams) {
        this.allExams = new ArrayList<>(exams);
        applyFilter();
    }

    public void filter(String query) {
        currentFilter = query != null ? query.trim().toLowerCase(java.util.Locale.ROOT) : "";
        applyFilter();
    }

    private void applyFilter() {
        examList = new ArrayList<>();
        for (Exam exam : allExams) {
            if (currentFilter.isEmpty() ||
                    contains(exam.getTitle(), currentFilter) ||
                    contains(exam.getSubject(), currentFilter) ||
                    contains(exam.getCourse(), currentFilter) ||
                    contains(exam.getExamType(), currentFilter)) {
                examList.add(exam);
            }
        }
        notifyDataSetChanged();
    }

    private boolean contains(String value, String query) {
        return value != null && value.toLowerCase(java.util.Locale.ROOT).contains(query);
    }

    @NonNull
    @Override
    public ExamViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_exam, parent, false);
        return new ExamViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ExamViewHolder holder, int position) {
        Exam exam = examList.get(position);
        holder.tvTitle.setText(exam.getTitle());
        holder.tvSubject.setText(exam.getSubject());
        if (isAdminOrTeacher) bindExamMetadata(holder, exam);
        else bindStudentExamMetadata(holder, exam);
        holder.tvDuration.setText(exam.getFormattedDuration());
        holder.tvQuestions.setText(exam.getQuestionCount() + " Questions");
        holder.tvPassMark.setText(exam.getPassMarkPercent() > 0
                ? "Pass: " + exam.getPassMarkPercent() + "%"
                : "No pass mark");

        boolean hasBeenTakenByStudents = (dbHelper != null && dbHelper.hasAnyStudentTakenExam(exam.getId()));

        if (exam.isPractice()) {
            holder.tvExamTypeTag.setText("Practice Test");
            holder.tvExamTypeTag.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.primary));
            holder.tvExamTypeTag.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), R.drawable.bg_badge_tag));
        } else {
            holder.tvExamTypeTag.setText("Official Exam");
            holder.tvExamTypeTag.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.warning_yellow));
            holder.tvExamTypeTag.setBackgroundColor(0xFFFEF3C7);
        }

        if (isAdminOrTeacher) {
            holder.btnEdit.setVisibility(View.VISIBLE);
            holder.btnDelete.setVisibility(View.VISIBLE);
            holder.tvPublishStatus.setVisibility(View.VISIBLE);
            holder.tvParticipationStatus.setVisibility(View.VISIBLE);

            int eligibleStudents = 0;
            int completedStudents = 0;
            if (dbHelper != null) {
                for (User student : dbHelper.getUsersByRole(User.ROLE_STUDENT)) {
                    if (dbHelper.isExamForStudent(exam, student)) {
                        eligibleStudents++;
                        if (dbHelper.hasUserCompletedExam(student.getId(), exam.getId())) {
                            completedStudents++;
                        }
                    }
                }
            }

            if (eligibleStudents > 0 && completedStudents == eligibleStudents) {
                holder.tvParticipationStatus.setText("Completed " + completedStudents + "/" + eligibleStudents);
                holder.tvParticipationStatus.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), R.drawable.bg_badge_pass));
                holder.tvParticipationStatus.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.pass_green));
            } else if (completedStudents > 0) {
                holder.tvParticipationStatus.setText("Taken " + completedStudents + "/" + eligibleStudents);
                holder.tvParticipationStatus.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), R.drawable.bg_badge_pass));
                holder.tvParticipationStatus.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.pass_green));
            } else if (eligibleStudents == 0) {
                holder.tvParticipationStatus.setText("No eligible students");
                holder.tvParticipationStatus.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), R.drawable.bg_badge_tag));
                holder.tvParticipationStatus.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.text_secondary));
            } else {
                holder.tvParticipationStatus.setText("Not Started Yet");
                holder.tvParticipationStatus.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), R.drawable.bg_badge_tag));
                holder.tvParticipationStatus.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.text_secondary));
            }

            if (exam.isPublished()) {
                holder.tvPublishStatus.setText("Permission ON");
                holder.tvPublishStatus.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), R.drawable.bg_badge_pass));
                holder.tvPublishStatus.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.pass_green));
            } else {
                holder.tvPublishStatus.setText("Permission OFF");
                holder.tvPublishStatus.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), R.drawable.bg_badge_fail));
                holder.tvPublishStatus.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.fail_red));
            }

            holder.btnAction.setText("Manage Questions");
            holder.btnAction.setEnabled(true);

            holder.btnAction.setOnClickListener(v -> {
                if (hasBeenTakenByStudents && currentUser != null && currentUser.isTeacher()) {
                    Toast.makeText(holder.itemView.getContext(), "Students have submitted this exam. Questions are locked for editing.", Toast.LENGTH_LONG).show();
                } else {
                    if (listener != null) listener.onExamClick(exam);
                }
            });

            holder.btnEdit.setOnClickListener(v -> {
                if (hasBeenTakenByStudents && currentUser != null && currentUser.isTeacher()) {
                    Toast.makeText(holder.itemView.getContext(), "Students have submitted this exam. Settings are locked for editing by teachers.", Toast.LENGTH_LONG).show();
                } else {
                    if (listener != null) listener.onEditClick(exam);
                }
            });

        } else {
            // Student View
            holder.btnEdit.setVisibility(View.GONE);
            holder.btnDelete.setVisibility(View.GONE);
            holder.tvPublishStatus.setVisibility(View.GONE);
            holder.tvParticipationStatus.setVisibility(View.GONE);

            boolean isCompleted = (currentUser != null && dbHelper != null && dbHelper.hasUserCompletedExam(currentUser.getId(), exam.getId()));

            if (isCompleted) {
                holder.btnAction.setText("Already Submitted");
                holder.btnAction.setEnabled(false);
                holder.btnAction.setBackgroundTintList(ContextCompat.getColorStateList(holder.itemView.getContext(), R.color.text_muted));
            } else {
                holder.btnAction.setText(exam.isPractice() ? "Start Practice" : "Start Exam");
                holder.btnAction.setEnabled(true);
                holder.btnAction.setBackgroundTintList(ContextCompat.getColorStateList(holder.itemView.getContext(), R.color.primary));

                holder.btnAction.setOnClickListener(v -> {
                    if (listener != null) listener.onExamClick(exam);
                });
            }
        }

        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDeleteClick(exam);
        });
    }

    @Override
    public int getItemCount() {
        return examList.size();
    }

    static class ExamViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvSubject, tvExamTypeTag, tvParticipationStatus, tvPublishStatus, tvDuration, tvQuestions, tvPassMark;
        TextView tvMetadata;
        MaterialButton btnAction, btnEdit, btnDelete;

        public ExamViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvExamTitle);
            tvMetadata = itemView.findViewById(R.id.tvExamMetadata);
            tvSubject = itemView.findViewById(R.id.tvExamSubject);
            tvExamTypeTag = itemView.findViewById(R.id.tvExamTypeTag);
            tvParticipationStatus = itemView.findViewById(R.id.tvExamParticipationStatus);
            tvPublishStatus = itemView.findViewById(R.id.tvExamPublishStatus);
            tvDuration = itemView.findViewById(R.id.tvExamDuration);
            tvQuestions = itemView.findViewById(R.id.tvExamQuestions);
            tvPassMark = itemView.findViewById(R.id.tvExamPassMark);
            btnAction = itemView.findViewById(R.id.btnExamAction);
            btnEdit = itemView.findViewById(R.id.btnExamEdit);
            btnDelete = itemView.findViewById(R.id.btnExamDelete);
        }
    }

    private void bindExamMetadata(ExamViewHolder holder, Exam exam) {
        if (dbHelper == null) {
            holder.tvMetadata.setVisibility(View.GONE);
            return;
        }

        User creator = dbHelper.getUserById(exam.getCreatedBy());
        Set<Integer> years = new LinkedHashSet<>();
        Set<String> departments = new LinkedHashSet<>();
        if (exam.getCourse() != null) {
            for (String courseName : exam.getCourse().split(",")) {
                Course course = dbHelper.getCourseByTitle(courseName.trim());
                if (course != null) {
                    if (course.getAcademicYear() > 0) years.add(course.getAcademicYear());
                    if (course.getDepartmentCode() != null && !course.getDepartmentCode().trim().isEmpty()) {
                        departments.add(course.getDepartmentCode().trim());
                    }
                }
            }
        }

        StringBuilder metadata = new StringBuilder("Created by: ")
                .append(creator == null || creator.getName() == null ? "Unknown" : creator.getName());
        metadata.append(" | Total marks: ").append(formatExamTotalMarks(exam));
        if (exam.getCreatedAt() != null && exam.getCreatedAt().length() >= 10) {
            metadata.append(" | Created: ").append(exam.getCreatedAt(), 0, 10);
        } else {
            metadata.append(" | Created: Date not recorded");
        }
        if (!departments.isEmpty()) metadata.append(" | Department: ").append(android.text.TextUtils.join(", ", departments));
        if (!years.isEmpty()) metadata.append(" | Year: ").append(android.text.TextUtils.join(", ", years));
        holder.tvMetadata.setText(metadata);
        holder.tvMetadata.setVisibility(View.VISIBLE);
    }

    private void bindStudentExamMetadata(ExamViewHolder holder, Exam exam) {
        StringBuilder courseNames = new StringBuilder();
        if (exam.getCourse() != null) {
            for (String courseName : exam.getCourse().split(",")) {
                String trimmedName = courseName.trim();
                if (trimmedName.isEmpty()) continue;
                Course course = dbHelper == null ? null : dbHelper.getCourseByTitle(trimmedName);
                if (courseNames.length() > 0) courseNames.append(", ");
                courseNames.append(course != null ? course.getTitle() : trimmedName);
            }
        }
        if (courseNames.length() == 0 && exam.getSubject() != null) {
            courseNames.append(exam.getSubject());
        }

        User teacher = dbHelper == null ? null : dbHelper.getUserById(exam.getCreatedBy());
        String teacherName = teacher == null || teacher.getName() == null || teacher.getName().trim().isEmpty()
                ? holder.itemView.getContext().getString(R.string.unknown_teacher)
                : teacher.getName();
        holder.tvMetadata.setText(holder.itemView.getContext().getString(
                R.string.student_exam_course_teacher,
                courseNames.length() == 0
                        ? holder.itemView.getContext().getString(R.string.not_available)
                        : courseNames.toString(),
                teacherName) + " | " + holder.itemView.getContext().getString(
                R.string.exam_total_marks, formatExamTotalMarks(exam)));
        holder.tvMetadata.setVisibility(View.VISIBLE);
    }

    private String formatExamTotalMarks(Exam exam) {
        if (dbHelper == null) return MatchingQuestionUtils.formatPoints(0);
        double total = 0;
        for (com.example.onlineexaminationsystem.model.Question question :
                dbHelper.getQuestionsForExam(exam.getId())) {
            total += MatchingQuestionUtils.getTotalPoints(question);
        }
        return MatchingQuestionUtils.formatPoints(total);
    }
}

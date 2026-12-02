package com.example.onlineexaminationsystem.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.onlineexaminationsystem.R;
import com.example.onlineexaminationsystem.model.Exam;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class ExamAdapter extends RecyclerView.Adapter<ExamAdapter.ExamViewHolder> {

    public interface OnExamClickListener {
        void onExamClick(Exam exam);
        void onDeleteClick(Exam exam);
    }

    private List<Exam> examList = new ArrayList<>();
    private final OnExamClickListener listener;
    private final boolean isAdmin;

    public ExamAdapter(OnExamClickListener listener, boolean isAdmin) {
        this.listener = listener;
        this.isAdmin = isAdmin;
    }

    public void setExams(List<Exam> exams) {
        this.examList = exams;
        notifyDataSetChanged();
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
        holder.tvDuration.setText(exam.getDurationMinutes() + " mins");
        holder.tvQuestions.setText(exam.getQuestionCount() + " Questions");
        holder.tvPassMark.setText("Pass: " + exam.getPassMarkPercent() + "%");

        if (isAdmin) {
            holder.btnAction.setText("Manage");
            holder.btnDelete.setVisibility(View.VISIBLE);
        } else {
            holder.btnAction.setText("Start Exam");
            holder.btnDelete.setVisibility(View.GONE);
        }

        holder.btnAction.setOnClickListener(v -> {
            if (listener != null) listener.onExamClick(exam);
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDeleteClick(exam);
        });
    }

    @Override
    public int getItemCount() {
        return examList.size();
    }

    static class ExamViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvSubject, tvDuration, tvQuestions, tvPassMark;
        MaterialButton btnAction, btnDelete;

        public ExamViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvExamTitle);
            tvSubject = itemView.findViewById(R.id.tvExamSubject);
            tvDuration = itemView.findViewById(R.id.tvExamDuration);
            tvQuestions = itemView.findViewById(R.id.tvExamQuestions);
            tvPassMark = itemView.findViewById(R.id.tvExamPassMark);
            btnAction = itemView.findViewById(R.id.btnExamAction);
            btnDelete = itemView.findViewById(R.id.btnExamDelete);
        }
    }
}

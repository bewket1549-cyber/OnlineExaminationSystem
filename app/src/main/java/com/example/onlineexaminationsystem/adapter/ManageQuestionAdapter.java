package com.example.onlineexaminationsystem.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.onlineexaminationsystem.R;
import com.example.onlineexaminationsystem.model.Question;
import com.example.onlineexaminationsystem.utils.MatchingQuestionUtils;

import java.util.ArrayList;
import java.util.List;

public class ManageQuestionAdapter extends RecyclerView.Adapter<ManageQuestionAdapter.QuestionViewHolder> {

    public interface OnQuestionClickListener {
        void onEdit(Question question);
        void onDelete(Question question);
    }

    private List<Question> questions = new ArrayList<>();
    private final OnQuestionClickListener listener;

    public ManageQuestionAdapter(OnQuestionClickListener listener) {
        this.listener = listener;
    }

    public void setQuestions(List<Question> questions) {
        this.questions = questions;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public QuestionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_question_manage, parent, false);
        return new QuestionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull QuestionViewHolder holder, int position) {
        Question q = questions.get(position);
        holder.tvNum.setText("Q" + (position + 1));
        holder.tvTypeBadge.setText(q.getTypeDisplayName());
        if (q.isMatching()) {
            holder.tvPointsBadge.setText(MatchingQuestionUtils.formatPoints(q.getPoints()) + " each | " +
                    MatchingQuestionUtils.formatPoints(MatchingQuestionUtils.getTotalPoints(q)) + " Marks total");
        } else {
            holder.tvPointsBadge.setText(MatchingQuestionUtils.formatPoints(q.getPoints()) + " Mark" +
                    (q.getPoints() > 1 ? "s" : ""));
        }
        holder.tvText.setText(q.getQuestionText());

        if (q.isMCQ()) {
            char optChar = (char) ('A' + q.getCorrectOption());
            holder.tvCorrectOpt.setText("Correct Answer: Option " + optChar + ") " + q.getOptionText(q.getCorrectOption()));
        } else if (q.isTrueFalse()) {
            holder.tvCorrectOpt.setText("Correct Answer: " + (q.getCorrectOption() == 0 ? "True" : "False"));
        } else {
            holder.tvCorrectOpt.setText("Model Answer: " + (q.getCorrectTextAnswer() != null ? q.getCorrectTextAnswer() : "See grading guide"));
        }

        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) listener.onEdit(q);
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDelete(q);
        });
    }

    @Override
    public int getItemCount() {
        return questions.size();
    }

    static class QuestionViewHolder extends RecyclerView.ViewHolder {
        TextView tvNum, tvTypeBadge, tvPointsBadge, tvText, tvCorrectOpt;
        com.google.android.material.button.MaterialButton btnEdit, btnDelete;

        public QuestionViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNum = itemView.findViewById(R.id.tvQNumber);
            tvTypeBadge = itemView.findViewById(R.id.tvQTypeBadge);
            tvPointsBadge = itemView.findViewById(R.id.tvQPointsBadge);
            tvText = itemView.findViewById(R.id.tvQText);
            tvCorrectOpt = itemView.findViewById(R.id.tvQCorrectOpt);
            btnEdit = itemView.findViewById(R.id.btnEditQ);
            btnDelete = itemView.findViewById(R.id.btnDeleteQ);
        }
    }
}

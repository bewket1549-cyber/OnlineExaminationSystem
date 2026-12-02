package com.example.onlineexaminationsystem.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.onlineexaminationsystem.R;
import com.example.onlineexaminationsystem.model.Question;

import java.util.ArrayList;
import java.util.List;

public class ManageQuestionAdapter extends RecyclerView.Adapter<ManageQuestionAdapter.QuestionViewHolder> {

    public interface OnQuestionDeleteListener {
        void onDelete(Question question);
    }

    private List<Question> questions = new ArrayList<>();
    private final OnQuestionDeleteListener deleteListener;

    public ManageQuestionAdapter(OnQuestionDeleteListener deleteListener) {
        this.deleteListener = deleteListener;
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
        holder.tvText.setText(q.getQuestionText());

        char optChar = (char) ('A' + q.getCorrectOption());
        holder.tvCorrectOpt.setText("Correct Answer: Option " + optChar + ") " + q.getOptionText(q.getCorrectOption()));

        holder.btnDelete.setOnClickListener(v -> {
            if (deleteListener != null) deleteListener.onDelete(q);
        });
    }

    @Override
    public int getItemCount() {
        return questions.size();
    }

    static class QuestionViewHolder extends RecyclerView.ViewHolder {
        TextView tvNum, tvText, tvCorrectOpt;
        ImageButton btnDelete;

        public QuestionViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNum = itemView.findViewById(R.id.tvQNumber);
            tvText = itemView.findViewById(R.id.tvQText);
            tvCorrectOpt = itemView.findViewById(R.id.tvQCorrectOpt);
            btnDelete = itemView.findViewById(R.id.btnDeleteQ);
        }
    }
}

package com.example.onlineexaminationsystem.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.onlineexaminationsystem.R;
import com.example.onlineexaminationsystem.model.Question;

import java.util.ArrayList;
import java.util.List;

public class QuestionReviewAdapter extends RecyclerView.Adapter<QuestionReviewAdapter.ReviewViewHolder> {

    private List<Question> questionList = new ArrayList<>();

    public void setQuestions(List<Question> questions) {
        this.questionList = questions;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ReviewViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_question_review, parent, false);
        return new ReviewViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReviewViewHolder holder, int position) {
        Question q = questionList.get(position);
        holder.tvNum.setText("Question " + (position + 1));
        holder.tvQuestionText.setText(q.getQuestionText());

        int selected = q.getSelectedOption();
        int correct = q.getCorrectOption();

        boolean isCorrect = (selected == correct);

        if (selected == -1) {
            holder.tvStatus.setText("SKIPPED");
            holder.tvStatus.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), R.drawable.bg_badge_fail));
            holder.tvStatus.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.warning_yellow));
        } else if (isCorrect) {
            holder.tvStatus.setText("CORRECT");
            holder.tvStatus.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), R.drawable.bg_badge_pass));
            holder.tvStatus.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.pass_green));
        } else {
            holder.tvStatus.setText("INCORRECT");
            holder.tvStatus.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), R.drawable.bg_badge_fail));
            holder.tvStatus.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.fail_red));
        }

        TextView[] optionViews = {holder.tvOptA, holder.tvOptB, holder.tvOptC, holder.tvOptD};
        String[] prefixes = {"A) ", "B) ", "C) ", "D) "};

        for (int i = 0; i < 4; i++) {
            optionViews[i].setText(prefixes[i] + q.getOptionText(i));

            if (i == correct) {
                optionViews[i].setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), R.drawable.bg_option_correct));
                optionViews[i].setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.pass_green));
            } else if (i == selected) { // and incorrect
                optionViews[i].setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), R.drawable.bg_option_wrong));
                optionViews[i].setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.fail_red));
            } else {
                optionViews[i].setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), R.drawable.bg_option_default));
                optionViews[i].setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.text_primary));
            }
        }

        if (q.getExplanation() != null && !q.getExplanation().trim().isEmpty()) {
            holder.layoutExplanation.setVisibility(View.VISIBLE);
            holder.tvExplanation.setText(q.getExplanation());
        } else {
            holder.layoutExplanation.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return questionList.size();
    }

    static class ReviewViewHolder extends RecyclerView.ViewHolder {
        TextView tvNum, tvStatus, tvQuestionText;
        TextView tvOptA, tvOptB, tvOptC, tvOptD;
        View layoutExplanation;
        TextView tvExplanation;

        public ReviewViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNum = itemView.findViewById(R.id.tvRevNum);
            tvStatus = itemView.findViewById(R.id.tvRevStatus);
            tvQuestionText = itemView.findViewById(R.id.tvRevQuestionText);
            tvOptA = itemView.findViewById(R.id.tvRevOptA);
            tvOptB = itemView.findViewById(R.id.tvRevOptB);
            tvOptC = itemView.findViewById(R.id.tvRevOptC);
            tvOptD = itemView.findViewById(R.id.tvRevOptD);
            layoutExplanation = itemView.findViewById(R.id.layoutExplanation);
            tvExplanation = itemView.findViewById(R.id.tvRevExplanation);
        }
    }
}

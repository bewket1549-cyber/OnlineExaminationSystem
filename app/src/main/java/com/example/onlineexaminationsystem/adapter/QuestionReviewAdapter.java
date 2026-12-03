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
        holder.tvNum.setText("Q" + (position + 1) + " (" + q.getPoints() + " Marks)");
        holder.tvTypeBadge.setText(q.getTypeDisplayName());
        holder.tvQuestionText.setText(q.getQuestionText());

        if (q.isMCQ() || q.isTrueFalse()) {
            holder.layoutOptions.setVisibility(View.VISIBLE);
            holder.layoutTextAnswers.setVisibility(View.GONE);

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

            if (q.isMCQ()) {
                holder.tvOptA.setVisibility(View.VISIBLE);
                holder.tvOptB.setVisibility(View.VISIBLE);
                holder.tvOptC.setVisibility(View.VISIBLE);
                holder.tvOptD.setVisibility(View.VISIBLE);

                TextView[] optionViews = {holder.tvOptA, holder.tvOptB, holder.tvOptC, holder.tvOptD};
                String[] prefixes = {"A) ", "B) ", "C) ", "D) "};

                for (int i = 0; i < 4; i++) {
                    optionViews[i].setText(prefixes[i] + q.getOptionText(i));

                    if (i == correct) {
                        optionViews[i].setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), R.drawable.bg_option_correct));
                        optionViews[i].setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.pass_green));
                    } else if (i == selected) {
                        optionViews[i].setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), R.drawable.bg_option_wrong));
                        optionViews[i].setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.fail_red));
                    } else {
                        optionViews[i].setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), R.drawable.bg_option_default));
                        optionViews[i].setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.text_primary));
                    }
                }
            } else { // True/False
                holder.tvOptA.setVisibility(View.VISIBLE);
                holder.tvOptB.setVisibility(View.VISIBLE);
                holder.tvOptC.setVisibility(View.GONE);
                holder.tvOptD.setVisibility(View.GONE);

                holder.tvOptA.setText("True (እውነት)");
                holder.tvOptB.setText("False (ሐሰት)");

                TextView[] tfViews = {holder.tvOptA, holder.tvOptB};
                for (int i = 0; i < 2; i++) {
                    if (i == correct) {
                        tfViews[i].setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), R.drawable.bg_option_correct));
                        tfViews[i].setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.pass_green));
                    } else if (i == selected) {
                        tfViews[i].setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), R.drawable.bg_option_wrong));
                        tfViews[i].setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.fail_red));
                    } else {
                        tfViews[i].setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), R.drawable.bg_option_default));
                        tfViews[i].setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.text_primary));
                    }
                }
            }

        } else {
            // Text based review (Blank, Matching, Workout)
            holder.layoutOptions.setVisibility(View.GONE);
            holder.layoutTextAnswers.setVisibility(View.VISIBLE);

            String userAns = q.getUserTextAnswer() != null ? q.getUserTextAnswer() : "No answer given";
            String targetAns = q.getCorrectTextAnswer() != null ? q.getCorrectTextAnswer() : "N/A";

            holder.tvUserResponse.setText("Student Response: " + userAns);
            holder.tvTargetResponse.setText("Model Answer: " + targetAns);

            boolean isMatch = !userAns.equalsIgnoreCase("No answer given") && userAns.trim().equalsIgnoreCase(targetAns.trim());

            if (isMatch) {
                holder.tvStatus.setText("CORRECT");
                holder.tvStatus.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), R.drawable.bg_badge_pass));
                holder.tvStatus.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.pass_green));
            } else if (q.isWorkout()) {
                holder.tvStatus.setText("ESSAY / WORKOUT");
                holder.tvStatus.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), R.drawable.bg_badge_tag));
                holder.tvStatus.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.primary));
            } else {
                holder.tvStatus.setText("INCORRECT");
                holder.tvStatus.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), R.drawable.bg_badge_fail));
                holder.tvStatus.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.fail_red));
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
        TextView tvNum, tvTypeBadge, tvStatus, tvQuestionText;
        View layoutOptions, layoutTextAnswers, layoutExplanation;
        TextView tvOptA, tvOptB, tvOptC, tvOptD;
        TextView tvUserResponse, tvTargetResponse, tvExplanation;

        public ReviewViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNum = itemView.findViewById(R.id.tvRevNum);
            tvTypeBadge = itemView.findViewById(R.id.tvRevTypeBadge);
            tvStatus = itemView.findViewById(R.id.tvRevStatus);
            tvQuestionText = itemView.findViewById(R.id.tvRevQuestionText);
            layoutOptions = itemView.findViewById(R.id.layoutRevOptions);
            layoutTextAnswers = itemView.findViewById(R.id.layoutRevTextAnswers);
            layoutExplanation = itemView.findViewById(R.id.layoutExplanation);
            tvOptA = itemView.findViewById(R.id.tvRevOptA);
            tvOptB = itemView.findViewById(R.id.tvRevOptB);
            tvOptC = itemView.findViewById(R.id.tvRevOptC);
            tvOptD = itemView.findViewById(R.id.tvRevOptD);
            tvUserResponse = itemView.findViewById(R.id.tvRevUserResponse);
            tvTargetResponse = itemView.findViewById(R.id.tvRevTargetResponse);
            tvExplanation = itemView.findViewById(R.id.tvRevExplanation);
        }
    }
}

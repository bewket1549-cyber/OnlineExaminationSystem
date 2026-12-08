package com.example.onlineexaminationsystem.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.EditText;
import android.text.TextWatcher;
import android.text.Editable;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.onlineexaminationsystem.R;
import com.example.onlineexaminationsystem.model.Question;
import com.example.onlineexaminationsystem.utils.MatchingQuestionUtils;

import java.util.ArrayList;
import java.util.List;

public class QuestionReviewAdapter extends RecyclerView.Adapter<QuestionReviewAdapter.ReviewViewHolder> {

    private List<Question> questionList = new ArrayList<>();
    private boolean gradingEnabled;

    public void setGradingEnabled(boolean enabled) {
        gradingEnabled = enabled;
        notifyDataSetChanged();
    }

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
        if (q.isMatching()) {
            holder.tvNum.setText("Q" + (position + 1) + " (" +
                    MatchingQuestionUtils.formatPoints(q.getPoints()) + " each, " +
                    MatchingQuestionUtils.formatPoints(MatchingQuestionUtils.getTotalPoints(q)) + " Marks total)");
        } else {
            holder.tvNum.setText("Q" + (position + 1) + " (" +
                    MatchingQuestionUtils.formatPoints(q.getPoints()) + " Marks)");
        }
        holder.tvTypeBadge.setText(q.getTypeDisplayName());
        holder.tvQuestionText.setText(q.getQuestionText());
        holder.tvQuestionText.setVisibility(q.getQuestionText() == null || q.getQuestionText().trim().isEmpty()
                ? View.GONE : View.VISIBLE);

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

                holder.tvOptA.setText("True");
                holder.tvOptB.setText("False");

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

            String userAns = q.getUserTextAnswer() != null && !q.getUserTextAnswer().trim().isEmpty()
                    ? q.getUserTextAnswer()
                    : "No answer given";
            String targetAns = q.getCorrectTextAnswer() != null && !q.getCorrectTextAnswer().trim().isEmpty()
                    ? q.getCorrectTextAnswer() : (q.isWorkout() ? "Not provided; grade manually" : "N/A");
            boolean isMatch;
            if (q.isMatching()) {
                java.util.List<String> leftItems = MatchingQuestionUtils.parseItems(q.getOptionA());
                java.util.List<String> rightItems = MatchingQuestionUtils.parseItems(q.getOptionB());
                userAns = MatchingQuestionUtils.formatPairs(userAns, leftItems, rightItems);
                targetAns = MatchingQuestionUtils.formatPairs(targetAns, leftItems, rightItems);
                isMatch = MatchingQuestionUtils.isAnswerCorrect(q.getUserTextAnswer(), q.getCorrectTextAnswer(), rightItems);
            } else {
                isMatch = !userAns.equals("No answer given") && userAns.trim().equalsIgnoreCase(targetAns.trim());
            }

            holder.tvUserResponse.setText("Student Response: " + userAns);
            holder.tvTargetResponse.setText("Model Answer: " + targetAns);
            if (q.getEarnedPoints() < 0) {
                q.setEarnedPoints(q.isMatching()
                        ? MatchingQuestionUtils.getCorrectPairCount(
                        q.getUserTextAnswer(), q.getCorrectTextAnswer(),
                        MatchingQuestionUtils.parseItems(q.getOptionB())) * q.getPoints()
                        : (isMatch ? q.getPoints() : 0));
            }
            if (q.isMatching()) {
                isMatch = q.getEarnedPoints() >= MatchingQuestionUtils.getTotalPoints(q);
            }
            boolean teacherGradesQuestion = q.isBlank() || q.isWorkout();
            holder.tilAwardedMarks.setVisibility(gradingEnabled && teacherGradesQuestion
                    ? View.VISIBLE : View.GONE);
            if (holder.marksWatcher != null) {
                holder.etAwardedMarks.removeTextChangedListener(holder.marksWatcher);
                holder.marksWatcher = null;
            }
            if (holder.tilAwardedMarks.getVisibility() == View.VISIBLE) {
                holder.tilAwardedMarks.setHint("Marks");
                holder.tilAwardedMarks.setSuffixText("/ " +
                        MatchingQuestionUtils.formatPoints(MatchingQuestionUtils.getTotalPoints(q)));
                holder.etAwardedMarks.setText(formatMarks(q.getEarnedPoints()));
                holder.marksWatcher = new TextWatcher() {
                    @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                    @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                        try {
                            double marks = Double.parseDouble(s.toString());
                            double maxPoints = MatchingQuestionUtils.getTotalPoints(q);
                            q.setEarnedPoints(marks >= 0 && marks <= maxPoints ? marks : -1);
                            holder.tilAwardedMarks.setError(marks >= 0 && marks <= maxPoints
                                    ? null : "Enter marks from 0 to " + MatchingQuestionUtils.formatPoints(maxPoints));
                        } catch (NumberFormatException e) {
                            q.setEarnedPoints(-1);
                            holder.tilAwardedMarks.setError(s.length() == 0 ? null : "Enter a valid mark");
                        }
                    }
                    @Override public void afterTextChanged(Editable s) {}
                };
                holder.etAwardedMarks.addTextChangedListener(holder.marksWatcher);
            } else {
                holder.tilAwardedMarks.setError(null);
            }

            if (gradingEnabled && teacherGradesQuestion) {
                holder.tvStatus.setText(formatMarks(q.getEarnedPoints()) + " / " +
                        MatchingQuestionUtils.formatPoints(MatchingQuestionUtils.getTotalPoints(q)) + " MARKS");
                holder.tvStatus.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), R.drawable.bg_badge_tag));
                holder.tvStatus.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.primary));
            } else if (q.isMatching() || q.isBlank() || q.isWorkout()) {
                holder.tvStatus.setText(formatMarks(q.getEarnedPoints()) + " / " +
                        MatchingQuestionUtils.formatPoints(MatchingQuestionUtils.getTotalPoints(q)) + " MARKS");
                holder.tvStatus.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(),
                        q.getEarnedPoints() >= MatchingQuestionUtils.getTotalPoints(q)
                                ? R.drawable.bg_badge_pass : R.drawable.bg_badge_fail));
                holder.tvStatus.setTextColor(ContextCompat.getColor(holder.itemView.getContext(),
                        q.getEarnedPoints() >= MatchingQuestionUtils.getTotalPoints(q)
                                ? R.color.pass_green : R.color.fail_red));
            } else if (isMatch) {
                holder.tvStatus.setText("CORRECT");
                holder.tvStatus.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), R.drawable.bg_badge_pass));
                holder.tvStatus.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.pass_green));
            } else {
                holder.tvStatus.setText("INCORRECT");
                holder.tvStatus.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), R.drawable.bg_badge_fail));
                holder.tvStatus.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.fail_red));
            }

            if (holder.commentWatcher != null) {
                holder.etTeacherComment.removeTextChangedListener(holder.commentWatcher);
                holder.commentWatcher = null;
            }
            holder.tilTeacherComment.setVisibility(gradingEnabled && teacherGradesQuestion ? View.VISIBLE : View.GONE);
            holder.etTeacherComment.setText(q.getTeacherComment() == null ? "" : q.getTeacherComment());
            holder.tvTeacherComment.setVisibility(!gradingEnabled && q.getTeacherComment() != null &&
                    !q.getTeacherComment().trim().isEmpty() ? View.VISIBLE : View.GONE);
            if (holder.tvTeacherComment.getVisibility() == View.VISIBLE) {
                holder.tvTeacherComment.setText("Teacher comment: " + q.getTeacherComment());
            }
            if (holder.tilTeacherComment.getVisibility() == View.VISIBLE) {
                holder.commentWatcher = new TextWatcher() {
                    @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                    @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                        q.setTeacherComment(s == null ? "" : s.toString());
                    }
                    @Override public void afterTextChanged(Editable s) {}
                };
                holder.etTeacherComment.addTextChangedListener(holder.commentWatcher);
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
        com.google.android.material.textfield.TextInputLayout tilAwardedMarks;
        com.google.android.material.textfield.TextInputLayout tilTeacherComment;
        EditText etAwardedMarks;
        EditText etTeacherComment;
        TextView tvTeacherComment;
        TextWatcher marksWatcher;
        TextWatcher commentWatcher;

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
            tilAwardedMarks = itemView.findViewById(R.id.tilAwardedMarks);
            etAwardedMarks = itemView.findViewById(R.id.etAwardedMarks);
            tilTeacherComment = itemView.findViewById(R.id.tilTeacherComment);
            etTeacherComment = itemView.findViewById(R.id.etTeacherComment);
            tvTeacherComment = itemView.findViewById(R.id.tvTeacherComment);
        }
    }

    private String formatMarks(double marks) {
        return marks == Math.rint(marks) ? String.valueOf((int) marks) : String.valueOf(marks);
    }
}

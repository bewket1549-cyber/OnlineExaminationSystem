package com.example.onlineexaminationsystem.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.onlineexaminationsystem.R;
import com.example.onlineexaminationsystem.model.ExamResult;
import com.example.onlineexaminationsystem.utils.MatchingQuestionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ExamResultAdapter extends RecyclerView.Adapter<ExamResultAdapter.ResultViewHolder> {

    public interface OnResultClickListener {
        void onResultClick(ExamResult result);
    }

    private List<ExamResult> resultList = new ArrayList<>();
    private List<ExamResult> allResults = new ArrayList<>();
    private final boolean showStudentName;
    private final OnResultClickListener listener;

    public ExamResultAdapter(boolean showStudentName) {
        this.showStudentName = showStudentName;
        this.listener = null;
    }

    public ExamResultAdapter(boolean showStudentName, OnResultClickListener listener) {
        this.showStudentName = showStudentName;
        this.listener = listener;
    }

    public void setResults(List<ExamResult> results) {
        this.allResults = new ArrayList<>(results);
        this.resultList = new ArrayList<>(results);
        notifyDataSetChanged();
    }

    public void filter(String query) {
        String normalized = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        resultList = new ArrayList<>();
        for (ExamResult result : allResults) {
            String searchable = ((result.getExamTitle() == null ? "" : result.getExamTitle()) + " " +
                    (result.getUserName() == null ? "" : result.getUserName()) + " " +
                    (result.getCourseName() == null ? "" : result.getCourseName()) + " " +
                    (result.getStudentCode() == null ? "" : result.getStudentCode()) + " " +
                    (result.getTimestamp() == null ? "" : result.getTimestamp()) + " " +
                    String.format(Locale.ROOT, "%.0f", result.getScore())).toLowerCase(Locale.ROOT);
            if (normalized.isEmpty() || searchable.contains(normalized)) resultList.add(result);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ResultViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_result, parent, false);
        return new ResultViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ResultViewHolder holder, int position) {
        ExamResult res = resultList.get(position);
        holder.tvTitle.setText(res.getExamTitle());

        if (showStudentName) {
            holder.tvUser.setVisibility(View.VISIBLE);
            holder.tvUser.setText(holder.itemView.getContext().getString(
                    R.string.submission_student_identity,
                    res.getUserName() == null || res.getUserName().trim().isEmpty()
                            ? holder.itemView.getContext().getString(R.string.not_available)
                            : res.getUserName(),
                    res.getStudentCode() == null || res.getStudentCode().trim().isEmpty()
                            ? holder.itemView.getContext().getString(R.string.not_available)
                            : res.getStudentCode()));
        } else {
            holder.tvUser.setVisibility(View.GONE);
        }
        if (res.getCourseName() != null && !res.getCourseName().trim().isEmpty()) {
            holder.tvCourse.setText("Course: " + res.getCourseName());
            holder.tvCourse.setVisibility(View.VISIBLE);
        } else {
            holder.tvCourse.setVisibility(View.GONE);
        }

        int mins = res.getTimeTakenSeconds() / 60;
        int secs = res.getTimeTakenSeconds() % 60;
        String durationStr = String.format(Locale.getDefault(), "%dm %ds", mins, secs);

        holder.tvDetails.setText(String.format(Locale.getDefault(), "Correct marks: %s/%s | Duration: %s",
                MatchingQuestionUtils.formatPoints(res.getCorrectCount()),
                MatchingQuestionUtils.formatPoints(res.getCorrectCount() + res.getWrongCount()),
                durationStr));

        holder.tvDate.setText("Submitted at: " + (res.getTimestamp() != null ? res.getTimestamp() : "N/A"));
        holder.tvScore.setText(String.format(Locale.getDefault(), "%.0f%%", res.getScore()));

        if (res.getPassMarkPercent() <= 0) {
            holder.tvBadge.setText("N/A");
            holder.tvBadge.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), R.drawable.bg_badge_tag));
            holder.tvBadge.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.text_secondary));
        } else if (res.isPassed()) {
            holder.tvBadge.setText("PASSED");
            holder.tvBadge.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), R.drawable.bg_badge_pass));
            holder.tvBadge.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.pass_green));
        } else {
            holder.tvBadge.setText("FAILED");
            holder.tvBadge.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), R.drawable.bg_badge_fail));
            holder.tvBadge.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.fail_red));
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onResultClick(res);
        });
    }

    @Override
    public int getItemCount() {
        return resultList.size();
    }

    static class ResultViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvUser, tvCourse, tvDetails, tvDate, tvScore, tvBadge;

        public ResultViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvResultExamTitle);
            tvUser = itemView.findViewById(R.id.tvResultUser);
            tvCourse = itemView.findViewById(R.id.tvResultCourse);
            tvDetails = itemView.findViewById(R.id.tvResultDetails);
            tvDate = itemView.findViewById(R.id.tvResultDate);
            tvScore = itemView.findViewById(R.id.tvResultScore);
            tvBadge = itemView.findViewById(R.id.tvResultBadge);
        }
    }
}

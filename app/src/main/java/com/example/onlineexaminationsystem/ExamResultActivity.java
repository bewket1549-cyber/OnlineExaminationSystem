package com.example.onlineexaminationsystem;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.onlineexaminationsystem.databinding.ActivityExamResultBinding;
import com.example.onlineexaminationsystem.model.ExamResult;
import com.example.onlineexaminationsystem.model.Question;
import com.example.onlineexaminationsystem.utils.ExamDataHolder;
import com.example.onlineexaminationsystem.utils.MatchingQuestionUtils;

import java.util.List;
import java.util.Locale;

public class ExamResultActivity extends AppCompatActivity {

    private ActivityExamResultBinding binding;
    private ExamResult result;

    @Override
    protected void onResume() {
        super.onResume();
        if (binding != null && result != null) displayResults();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityExamResultBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        result = ExamDataHolder.getInstance().getCurrentResult();

        if (result == null) {
            finish();
            return;
        }

        displayResults();

        binding.btnReviewAnswers.setOnClickListener(v -> {
            startActivity(new Intent(ExamResultActivity.this, QuestionReviewActivity.class));
        });

        binding.btnBackDashboard.setOnClickListener(v -> {
            finish();
        });
    }

    private void displayResults() {
        binding.tvResExamTitle.setText(result.getExamTitle() != null ? result.getExamTitle() : "Exam Result");
        binding.tvResultScorePercent.setText(String.format(Locale.getDefault(), "%.0f%%", result.getScore()));
        displayMarks();

        if (result.getPassMarkPercent() <= 0) {
            binding.tvResultStatusTag.setText("NO PASS MARK");
            binding.tvResultStatusTag.setBackground(ContextCompat.getDrawable(this, R.drawable.bg_badge_tag));
            binding.tvResultStatusTag.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
        } else if (result.isPassed()) {
            binding.tvResultStatusTag.setText("EXAM PASSED");
            binding.tvResultStatusTag.setBackground(ContextCompat.getDrawable(this, R.drawable.bg_badge_pass));
            binding.tvResultStatusTag.setTextColor(ContextCompat.getColor(this, R.color.pass_green));
        } else {
            binding.tvResultStatusTag.setText("EXAM FAILED");
            binding.tvResultStatusTag.setBackground(ContextCompat.getDrawable(this, R.drawable.bg_badge_fail));
            binding.tvResultStatusTag.setTextColor(ContextCompat.getColor(this, R.color.fail_red));
        }

        double totalMarks = result.getCorrectCount() + result.getWrongCount();
        binding.tvResCorrect.setText(String.format(Locale.getDefault(), "%s / %s",
                MatchingQuestionUtils.formatPoints(result.getCorrectCount()),
                MatchingQuestionUtils.formatPoints(totalMarks)));
        binding.tvResWrong.setText(String.format(Locale.getDefault(), "%s / %s",
                MatchingQuestionUtils.formatPoints(result.getWrongCount()),
                MatchingQuestionUtils.formatPoints(totalMarks)));

        int mins = result.getTimeTakenSeconds() / 60;
        int secs = result.getTimeTakenSeconds() % 60;
        binding.tvResTimeTaken.setText(String.format(Locale.getDefault(), "%dm %ds", mins, secs));

        binding.tvResTotalQ.setText(String.valueOf(result.getTotalQuestions()));
    }

    private void displayMarks() {
        List<Question> questions = ExamDataHolder.getInstance().getQuestions();
        double possibleMarks = 0;
        for (Question question : questions) {
            possibleMarks += MatchingQuestionUtils.getTotalPoints(question);
        }

        if (possibleMarks <= 0) {
            binding.tvResMarks.setVisibility(android.view.View.GONE);
            return;
        }

        double earnedMarks = getEarnedMarks(questions, possibleMarks);
        binding.tvResMarks.setVisibility(android.view.View.VISIBLE);
        binding.tvResMarks.setText(String.format(Locale.getDefault(), "Marks: %s / %s",
                MatchingQuestionUtils.formatPoints(earnedMarks),
                MatchingQuestionUtils.formatPoints(possibleMarks)));
    }

    private double getEarnedMarks(List<Question> questions, double possibleMarks) {
        String storedMarks = result.getEarnedMarks();
        if (storedMarks != null && !storedMarks.trim().isEmpty()) {
            String[] marks = storedMarks.split(";", -1);
            if (marks.length == questions.size()) {
                double earned = 0;
                try {
                    for (String mark : marks) earned += Double.parseDouble(mark.trim());
                    return earned;
                } catch (NumberFormatException ignored) {
                    // Fall back to the stored percentage for results with invalid legacy mark data.
                }
            }
        }
        return possibleMarks * result.getScore() / 100.0;
    }
}

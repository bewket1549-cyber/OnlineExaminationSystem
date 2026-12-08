package com.example.onlineexaminationsystem;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.onlineexaminationsystem.databinding.ActivityExamResultBinding;
import com.example.onlineexaminationsystem.model.ExamResult;
import com.example.onlineexaminationsystem.utils.ExamDataHolder;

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

        binding.tvResCorrect.setText(result.getCorrectCount() + " / " + result.getTotalQuestions());
        binding.tvResWrong.setText(result.getWrongCount() + " / " + result.getTotalQuestions());

        int mins = result.getTimeTakenSeconds() / 60;
        int secs = result.getTimeTakenSeconds() % 60;
        binding.tvResTimeTaken.setText(String.format(Locale.getDefault(), "%dm %ds", mins, secs));

        binding.tvResTotalQ.setText(String.valueOf(result.getTotalQuestions()));
    }
}

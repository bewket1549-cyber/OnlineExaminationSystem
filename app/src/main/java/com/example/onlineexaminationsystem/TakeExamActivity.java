package com.example.onlineexaminationsystem;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.onlineexaminationsystem.database.DatabaseHelper;
import com.example.onlineexaminationsystem.databinding.ActivityTakeExamBinding;
import com.example.onlineexaminationsystem.model.Exam;
import com.example.onlineexaminationsystem.model.ExamResult;
import com.example.onlineexaminationsystem.model.Question;
import com.example.onlineexaminationsystem.model.User;
import com.example.onlineexaminationsystem.utils.ExamDataHolder;
import com.example.onlineexaminationsystem.utils.SessionManager;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TakeExamActivity extends AppCompatActivity {

    private ActivityTakeExamBinding binding;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private User currentUser;

    private Exam exam;
    private List<Question> questionList;
    private int currentQuestionIndex = 0;
    private CountDownTimer countDownTimer;
    private long totalDurationMillis;
    private long millisLeft;
    private boolean isSubmitted = false;

    private LinearLayout[] optionLayouts;
    private TextView[] optionTextViews;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityTakeExamBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);
        currentUser = sessionManager.getUserDetails();

        int examId = getIntent().getIntExtra("EXAM_ID", -1);
        if (examId == -1) {
            Toast.makeText(this, "Invalid Exam", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        exam = dbHelper.getExamById(examId);
        questionList = dbHelper.getQuestionsForExam(examId);

        if (exam == null || questionList.isEmpty()) {
            Toast.makeText(this, "No questions found for this exam.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        binding.tvExamHeaderTitle.setText(exam.getTitle());

        optionLayouts = new LinearLayout[]{binding.layoutOptA, binding.layoutOptB, binding.layoutOptC, binding.layoutOptD};
        optionTextViews = new TextView[]{binding.tvOptAText, binding.tvOptBText, binding.tvOptCText, binding.tvOptDText};

        setupOptionClickListeners();

        binding.btnExitExam.setOnClickListener(v -> confirmExit());
        binding.btnPrevQuestion.setOnClickListener(v -> navigateQuestion(currentQuestionIndex - 1));
        binding.btnNextQuestion.setOnClickListener(v -> navigateQuestion(currentQuestionIndex + 1));
        binding.btnSubmitExam.setOnClickListener(v -> confirmSubmit());

        startTimer(exam.getDurationMinutes() * 60 * 1000L);
        displayQuestion(0);
    }

    private void setupOptionClickListeners() {
        for (int i = 0; i < 4; i++) {
            final int optionIndex = i;
            optionLayouts[i].setOnClickListener(v -> selectOption(optionIndex));
        }
    }

    private void selectOption(int optionIndex) {
        Question currentQuestion = questionList.get(currentQuestionIndex);
        currentQuestion.setSelectedOption(optionIndex);
        updateOptionStyles(optionIndex);
    }

    private void updateOptionStyles(int selectedIndex) {
        for (int i = 0; i < 4; i++) {
            if (i == selectedIndex) {
                optionLayouts[i].setBackground(ContextCompat.getDrawable(this, R.drawable.bg_option_selected));
                optionTextViews[i].setTextColor(ContextCompat.getColor(this, R.color.primary));
            } else {
                optionLayouts[i].setBackground(ContextCompat.getDrawable(this, R.drawable.bg_option_default));
                optionTextViews[i].setTextColor(ContextCompat.getColor(this, R.color.text_primary));
            }
        }
    }

    private void displayQuestion(int index) {
        currentQuestionIndex = index;
        Question q = questionList.get(index);

        binding.tvQuestionProgress.setText("Question " + (index + 1) + " of " + questionList.size());
        int progressPercent = (int) (((index + 1) / (float) questionList.size()) * 100);
        binding.progressIndicator.setProgress(progressPercent);

        binding.tvTakeQuestionText.setText(q.getQuestionText());

        String[] prefixes = {"A) ", "B) ", "C) ", "D) "};
        binding.tvOptAText.setText(prefixes[0] + q.getOptionA());
        binding.tvOptBText.setText(prefixes[1] + q.getOptionB());
        binding.tvOptCText.setText(prefixes[2] + q.getOptionC());
        binding.tvOptDText.setText(prefixes[3] + q.getOptionD());

        updateOptionStyles(q.getSelectedOption());

        binding.btnPrevQuestion.setEnabled(index > 0);

        if (index == questionList.size() - 1) {
            binding.btnNextQuestion.setVisibility(View.GONE);
            binding.btnSubmitExam.setVisibility(View.VISIBLE);
        } else {
            binding.btnNextQuestion.setVisibility(View.VISIBLE);
            binding.btnSubmitExam.setVisibility(View.GONE);
        }
    }

    private void navigateQuestion(int targetIndex) {
        if (targetIndex >= 0 && targetIndex < questionList.size()) {
            displayQuestion(targetIndex);
        }
    }

    private void startTimer(long durationMillis) {
        totalDurationMillis = durationMillis;
        countDownTimer = new CountDownTimer(durationMillis, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                millisLeft = millisUntilFinished;
                long mins = millisUntilFinished / 1000 / 60;
                long secs = (millisUntilFinished / 1000) % 60;

                binding.tvTimerText.setText(String.format(Locale.getDefault(), "⏱️ %02d:%02d", mins, secs));

                if (millisUntilFinished < 60000) { // less than 1 min
                    binding.tvTimerText.setTextColor(ContextCompat.getColor(TakeExamActivity.this, R.color.fail_red));
                }
            }

            @Override
            public void onFinish() {
                binding.tvTimerText.setText("⏱️ 00:00");
                Toast.makeText(TakeExamActivity.this, "Time is up! Submitting exam...", Toast.LENGTH_LONG).show();
                submitExam();
            }
        }.start();
    }

    private void confirmSubmit() {
        int unanswered = 0;
        for (Question q : questionList) {
            if (q.getSelectedOption() == -1) unanswered++;
        }

        String msg = unanswered > 0 ?
                "You have " + unanswered + " unanswered question(s). Are you sure you want to submit?" :
                "Are you sure you want to finish and submit your exam?";

        new AlertDialog.Builder(this)
                .setTitle("Submit Exam")
                .setMessage(msg)
                .setPositiveButton("Submit Now", (dialog, which) -> submitExam())
                .setNegativeButton("Keep Reviewing", null)
                .show();
    }

    private void confirmExit() {
        new AlertDialog.Builder(this)
                .setTitle("Exit Exam")
                .setMessage("Are you sure you want to exit? Your progress will be lost.")
                .setPositiveButton("Exit", (dialog, which) -> finish())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void submitExam() {
        if (isSubmitted) return;
        isSubmitted = true;

        if (countDownTimer != null) {
            countDownTimer.cancel();
        }

        int correctCount = 0;
        int wrongCount = 0;
        for (Question q : questionList) {
            if (q.getSelectedOption() == q.getCorrectOption()) {
                correctCount++;
            } else if (q.getSelectedOption() != -1) {
                wrongCount++;
            }
        }

        int totalQuestions = questionList.size();
        double scorePercent = (correctCount / (double) totalQuestions) * 100.0;
        boolean isPassed = scorePercent >= exam.getPassMarkPercent();
        int timeTakenSeconds = (int) ((totalDurationMillis - millisLeft) / 1000);

        String timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(new Date());

        ExamResult result = new ExamResult(
                0,
                currentUser != null ? currentUser.getId() : -1,
                exam.getId(),
                scorePercent,
                totalQuestions,
                correctCount,
                wrongCount,
                timeTakenSeconds,
                timeStamp,
                isPassed
        );
        result.setExamTitle(exam.getTitle());
        result.setUserName(currentUser != null ? currentUser.getName() : "");

        long resultId = dbHelper.saveExamResult(result);
        result.setId((int) resultId);

        ExamDataHolder.getInstance().setCurrentResult(result);
        ExamDataHolder.getInstance().setQuestions(questionList);

        Intent intent = new Intent(this, ExamResultActivity.class);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }
}

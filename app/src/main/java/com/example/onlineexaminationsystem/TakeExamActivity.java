package com.example.onlineexaminationsystem;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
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
import com.example.onlineexaminationsystem.utils.MatchingQuestionUtils;
import com.example.onlineexaminationsystem.utils.SessionManager;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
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
    private String examStartedAt;
    private boolean warningDialogVisible;

    // SafeExam Browser Anti-Cheating
    private int warningCount = 0;

    private LinearLayout[] optionLayouts;
    private TextView[] optionTextViews;
    private final List<EditText> matchingAnswerInputs = new ArrayList<>();
    private boolean refreshingMatchingAnswers;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // SafeExam Mode 1: Block screenshots and screen capture
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE);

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
        examStartedAt = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(new Date());

        if (exam == null || questionList.isEmpty()) {
            Toast.makeText(this, "No questions found for this exam.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        binding.tvExamHeaderTitle.setText(exam.getTitle());

        optionLayouts = new LinearLayout[]{binding.layoutOptA, binding.layoutOptB, binding.layoutOptC, binding.layoutOptD, binding.layoutOptE};
        optionTextViews = new TextView[]{binding.tvOptAText, binding.tvOptBText, binding.tvOptCText, binding.tvOptDText, binding.tvOptEText};

        setupOptionClickListeners();
        setupTextAnswerListener();

        binding.btnPrevQuestion.setOnClickListener(v -> navigateQuestion(currentQuestionIndex - 1));
        binding.btnNextQuestion.setOnClickListener(v -> navigateQuestion(currentQuestionIndex + 1));
        binding.btnSubmitExam.setOnClickListener(v -> confirmSubmit());

        getOnBackPressedDispatcher().addCallback(this, new androidx.activity.OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                confirmExit();
            }
        });

        startTimer(exam.getDurationMinutes() * 60 * 1000L);
        displayQuestion(0);
    }

    // SafeExam Mode 2: Detect App Switching & Window Focus Loss
    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (!hasFocus && !isSubmitted && !warningDialogVisible) {
            handleCheatingViolation();
        }
    }

    private void handleCheatingViolation() {
        warningCount++;
        warningDialogVisible = true;
        new AlertDialog.Builder(this)
                .setTitle("Anti-Cheating Warning (" + warningCount + ")")
                .setMessage("Leaving or switching away from the exam environment has been recorded. Your exam remains active; repeated violations are recorded and shown to your teacher.")
                .setCancelable(false)
                .setPositiveButton("Return to Exam", null)
                .setOnDismissListener(dialog -> warningDialogVisible = false)
                .show();
    }

    private void setupOptionClickListeners() {
        for (int i = 0; i < 5; i++) {
            final int optionIndex = i;
            optionLayouts[i].setOnClickListener(v -> selectOption(optionIndex));
        }
    }

    private void setupTextAnswerListener() {
        binding.etUserTextAnswer.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (currentQuestionIndex >= 0 && currentQuestionIndex < questionList.size()) {
                    questionList.get(currentQuestionIndex).setUserTextAnswer(s.toString());
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void selectOption(int optionIndex) {
        Question currentQuestion = questionList.get(currentQuestionIndex);
        currentQuestion.setSelectedOption(optionIndex);
        updateOptionStyles(optionIndex);
    }

    private void updateOptionStyles(int selectedIndex) {
        for (int i = 0; i < 5; i++) {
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

        binding.tvQuestionTypeTag.setText(q.getTypeDisplayName());
        binding.tvQuestionPointsTag.setText(q.getPoints() + " Mark" + (q.getPoints() > 1 ? "s" : ""));
        binding.tvTakeQuestionText.setText(q.getQuestionText());

        binding.tvQuestionInstruction.setText(q.getInstructionText());

        if (q.isMatching()) {
            binding.tvTakeQuestionText.setVisibility(View.GONE);
            binding.tvQuestionInstruction.setVisibility(View.GONE);
            binding.layoutMatchingDisplay.setVisibility(View.VISIBLE);
            List<String> leftItems = MatchingQuestionUtils.parseItems(q.getOptionA());
            List<String> rightItems = MatchingQuestionUtils.parseItems(q.getOptionB());
            binding.tvMatchingColBText.setText(formatLetteredItems(rightItems));
            buildMatchingAnswerInputs(q, leftItems, rightItems);
        } else {
            binding.tvTakeQuestionText.setVisibility(View.VISIBLE);
            binding.tvQuestionInstruction.setVisibility(View.VISIBLE);
            binding.layoutMatchingDisplay.setVisibility(View.GONE);
        }

        if (q.isMCQ()) {
            binding.layoutOptionsContainer.setVisibility(View.VISIBLE);
            binding.tilUserTextAnswer.setVisibility(View.GONE);

            binding.layoutOptA.setVisibility(View.VISIBLE);
            binding.layoutOptB.setVisibility(View.VISIBLE);
            binding.layoutOptC.setVisibility(View.VISIBLE);
            binding.layoutOptD.setVisibility(View.VISIBLE);

            binding.tvOptAText.setText("A) " + q.getOptionA());
            binding.tvOptBText.setText("B) " + q.getOptionB());
            binding.tvOptCText.setText("C) " + q.getOptionC());
            binding.tvOptDText.setText("D) " + q.getOptionD());

            if (q.hasOptionE()) {
                binding.layoutOptE.setVisibility(View.VISIBLE);
                binding.tvOptEText.setText("E) " + q.getOptionE());
            } else {
                binding.layoutOptE.setVisibility(View.GONE);
            }

            updateOptionStyles(q.getSelectedOption());

        } else if (q.isTrueFalse()) {
            binding.layoutOptionsContainer.setVisibility(View.VISIBLE);
            binding.tilUserTextAnswer.setVisibility(View.GONE);

            binding.layoutOptA.setVisibility(View.VISIBLE);
            binding.layoutOptB.setVisibility(View.VISIBLE);
            binding.layoutOptC.setVisibility(View.GONE);
            binding.layoutOptD.setVisibility(View.GONE);
            binding.layoutOptE.setVisibility(View.GONE);

            binding.tvOptAText.setText("True");
            binding.tvOptBText.setText("False");

            updateOptionStyles(q.getSelectedOption());

        } else {
            // Text based answers (Blank, Matching, Workout)
            binding.layoutOptionsContainer.setVisibility(View.GONE);
            binding.tilUserTextAnswer.setVisibility(q.isMatching() ? View.GONE : View.VISIBLE);

            if (!q.isMatching()) {
                binding.etUserTextAnswer.setText(q.getUserTextAnswer() != null ? q.getUserTextAnswer() : "");
                if (binding.etUserTextAnswer.getText() != null) {
                    binding.etUserTextAnswer.setSelection(binding.etUserTextAnswer.getText().length());
                }
            }
        }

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

                binding.tvTimerText.setText(String.format(Locale.getDefault(), "%02d:%02d", mins, secs));

                if (millisUntilFinished < 60000) { // less than 1 min
                    binding.tvTimerText.setTextColor(ContextCompat.getColor(TakeExamActivity.this, R.color.fail_red));
                }
            }

            @Override
            public void onFinish() {
                binding.tvTimerText.setText("00:00");
                Toast.makeText(TakeExamActivity.this, "Time is up! Submitting exam...", Toast.LENGTH_LONG).show();
                submitExam();
            }
        }.start();
    }

    private void confirmSubmit() {
        int unanswered = 0;
        for (Question q : questionList) {
            if (q.isMCQ() || q.isTrueFalse()) {
                if (q.getSelectedOption() == -1) unanswered++;
            } else {
                if (q.getUserTextAnswer() == null || q.getUserTextAnswer().trim().isEmpty()) unanswered++;
            }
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
                .setTitle("Exit Exam Environment")
                .setMessage("Are you sure you want to exit? Exiting will auto-submit your current exam progress.")
                .setPositiveButton("Submit & Exit", (dialog, which) -> submitExam())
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
        double totalEarnedPoints = 0;
        int maxPossiblePoints = 0;

        StringBuilder answersBuilder = new StringBuilder();
        StringBuilder earnedMarksBuilder = new StringBuilder();

        for (int i = 0; i < questionList.size(); i++) {
            Question q = questionList.get(i);
            maxPossiblePoints += q.getPoints();

            boolean isCorrect = false;
            double questionEarnedPoints = 0;
            if (q.isMCQ() || q.isTrueFalse()) {
                if (q.getSelectedOption() == q.getCorrectOption()) {
                    isCorrect = true;
                    questionEarnedPoints = q.getPoints();
                }
                answersBuilder.append(q.getSelectedOption());
            } else if (q.isMatching()) {
                List<String> rightItems = MatchingQuestionUtils.parseItems(q.getOptionB());
                int pairCount = MatchingQuestionUtils.parseItems(q.getOptionA()).size();
                int correctPairs = MatchingQuestionUtils.getCorrectPairCount(
                        q.getUserTextAnswer(), q.getCorrectTextAnswer(), rightItems);
                isCorrect = pairCount > 0 && correctPairs == pairCount;
                if (pairCount > 0) questionEarnedPoints = q.getPoints() * ((double) correctPairs / pairCount);
                answersBuilder.append(q.getUserTextAnswer() != null
                        ? q.getUserTextAnswer().replace(",", ";")
                        : "");
            } else {
                String userAns = q.getUserTextAnswer() != null ? q.getUserTextAnswer().trim() : "";
                String targetAns = q.getCorrectTextAnswer() != null ? q.getCorrectTextAnswer().trim() : "";

                if (!userAns.isEmpty() && targetAns.equalsIgnoreCase(userAns)) {
                    isCorrect = true;
                    questionEarnedPoints = q.getPoints();
                }
                answersBuilder.append(userAns.replace(",", ";"));
            }

            if (isCorrect) {
                correctCount++;
            } else {
                wrongCount++;
            }
            if (!q.isMatching() && isCorrect) questionEarnedPoints = q.getPoints();
            q.setEarnedPoints(questionEarnedPoints);
            totalEarnedPoints += questionEarnedPoints;
            if (i > 0) earnedMarksBuilder.append(';');
            earnedMarksBuilder.append(questionEarnedPoints);

            if (i < questionList.size() - 1) {
                answersBuilder.append(",");
            }
        }

        int totalQuestions = questionList.size();
        double scorePercent = maxPossiblePoints > 0 ? ((double) totalEarnedPoints / maxPossiblePoints) * 100.0 : 0.0;
        boolean isPassed = exam.getPassMarkPercent() > 0 &&
                scorePercent >= exam.getPassMarkPercent();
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
                isPassed,
                answersBuilder.toString(),
                warningCount
        );
        result.setPassMarkPercent(exam.getPassMarkPercent());
        result.setEarnedMarks(earnedMarksBuilder.toString());
        result.setStartedAt(examStartedAt);
        result.setExamTitle(exam.getTitle());
        result.setUserName(currentUser != null ? currentUser.getName() : "");

        long resultId = dbHelper.saveExamResult(result);
        result.setId((int) resultId);

        ExamDataHolder.getInstance().setCurrentResult(result);
        ExamDataHolder.getInstance().setQuestions(questionList);

        // Check immediate result permission (Requirement 2)
        if (exam.isPractice() || exam.isShowResultImmediately()) {
            Intent intent = new Intent(this, ExamResultActivity.class);
            startActivity(intent);
            finish();
        } else {
            showPendingTeacherReleaseDialog();
        }
    }

    private void buildMatchingAnswerInputs(Question question, List<String> leftItems, List<String> rightItems) {
        LinearLayout container = binding.layoutStudentMatchingAnswers;
        container.removeAllViews();
        matchingAnswerInputs.clear();
        refreshingMatchingAnswers = true;

        LinearLayout columns = binding.layoutMatchingDisplay;
        boolean horizontal = getResources().getConfiguration().screenWidthDp >= 600;
        columns.setOrientation(horizontal ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
        columns.removeAllViews();
        LinearLayout.LayoutParams columnParams = new LinearLayout.LayoutParams(
                horizontal ? 0 : LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT, horizontal ? 1f : 0f);
        binding.layoutStudentColumnA.setLayoutParams(new LinearLayout.LayoutParams(columnParams));
        binding.layoutStudentColumnB.setLayoutParams(new LinearLayout.LayoutParams(columnParams));
        binding.layoutStudentColumnA.setPadding(0, horizontal ? 0 : dp(12), horizontal ? dp(8) : 0, 0);
        binding.layoutStudentColumnB.setPadding(horizontal ? dp(8) : 0, 0, 0, 0);
        columns.addView(binding.layoutStudentColumnA);
        columns.addView(binding.layoutStudentColumnB);

        List<String> selectedChoiceLabels = MatchingQuestionUtils.getSelectedChoiceLabels(
                question.getUserTextAnswer(), rightItems, leftItems.size());
        for (int i = 0; i < leftItems.size(); i++) {
            LinearLayout row = new LinearLayout(this);
            row.setGravity(android.view.Gravity.CENTER_VERTICAL);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setPadding(0, dp(4), 0, dp(4));

            com.google.android.material.textfield.TextInputLayout answerLayout =
                    new com.google.android.material.textfield.TextInputLayout(this);
            answerLayout.setBoxBackgroundMode(com.google.android.material.textfield.TextInputLayout.BOX_BACKGROUND_OUTLINE);
            EditText answer = new EditText(this);
            answer.setSingleLine(true);
            answer.setInputType(android.text.InputType.TYPE_CLASS_TEXT |
                    android.text.InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS);
            answer.setText(i < selectedChoiceLabels.size() ? selectedChoiceLabels.get(i) : "");
            answer.addTextChangedListener(new android.text.TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                    if (!refreshingMatchingAnswers) saveMatchingAnswer(question);
                }
                @Override public void afterTextChanged(android.text.Editable s) {}
            });
            answerLayout.addView(answer, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
            matchingAnswerInputs.add(answer);
            row.addView(answerLayout, new LinearLayout.LayoutParams(dp(88), LinearLayout.LayoutParams.WRAP_CONTENT));

            TextView item = new TextView(this);
            item.setText((i + 1) + ". " + leftItems.get(i));
            item.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
            item.setTextSize(14);
            LinearLayout.LayoutParams itemParams = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            itemParams.setMarginStart(dp(8));
            row.addView(item, itemParams);
            container.addView(row);
        }
        refreshingMatchingAnswers = false;
        saveMatchingAnswer(question);
    }

    private void saveMatchingAnswer(Question question) {
        StringBuilder answer = new StringBuilder();
        List<String> choices = MatchingQuestionUtils.parseItems(question.getOptionB());
        for (int i = 0; i < matchingAnswerInputs.size(); i++) {
            String letters = matchingAnswerInputs.get(i).getText() == null
                    ? "" : matchingAnswerInputs.get(i).getText().toString();
            List<Integer> choiceIndices = MatchingQuestionUtils.parseChoiceIndices(letters, choices);
            if (choiceIndices.isEmpty()) continue;
            if (answer.length() > 0) answer.append(';');
            answer.append(i + 1).append('=');
            for (int j = 0; j < choiceIndices.size(); j++) {
                if (j > 0) answer.append('+');
                answer.append(choiceIndices.get(j));
            }
        }
        question.setUserTextAnswer(answer.toString());
    }

    private String formatLetteredItems(List<String> items) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < items.size(); i++) {
            if (result.length() > 0) result.append('\n');
            result.append((char) ('A' + i)).append(". ").append(items.get(i));
        }
        return result.toString();
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private void showPendingTeacherReleaseDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Exam Submitted Successfully")
                .setMessage("Your official exam has been submitted! Your teacher will release results after reviewing responses.")
                .setCancelable(false)
                .setPositiveButton("Back to Dashboard", (dialog, which) -> finish())
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }
}

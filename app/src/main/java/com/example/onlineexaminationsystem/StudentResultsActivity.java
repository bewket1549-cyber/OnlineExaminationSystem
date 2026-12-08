package com.example.onlineexaminationsystem;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.card.MaterialCardView;
import com.example.onlineexaminationsystem.adapter.ExamResultAdapter;
import com.example.onlineexaminationsystem.adapter.StudentTrackerAdapter;
import com.example.onlineexaminationsystem.database.DatabaseHelper;
import com.example.onlineexaminationsystem.databinding.ActivityStudentResultsBinding;
import com.example.onlineexaminationsystem.model.ExamResult;
import com.example.onlineexaminationsystem.model.Exam;
import com.example.onlineexaminationsystem.model.Question;
import com.example.onlineexaminationsystem.model.User;
import com.example.onlineexaminationsystem.utils.ExamDataHolder;
import com.example.onlineexaminationsystem.utils.SessionManager;
import com.google.android.material.tabs.TabLayout;

import java.util.List;
import java.util.ArrayList;

public class StudentResultsActivity extends AppCompatActivity {

    private ActivityStudentResultsBinding binding;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private User currentUser;
    private ExamResultAdapter resultAdapter;
    private StudentTrackerAdapter trackerAdapter;

    @Override
    protected void onResume() {
        super.onResume();
        User refreshedUser = sessionManager == null ? null : sessionManager.getUserDetails(dbHelper);
        if (refreshedUser == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }
        if (refreshedUser.isStudent()) {
            startActivity(new Intent(this, StudentDashboardActivity.class));
            finish();
            return;
        }
        currentUser = refreshedUser;
        if (resultAdapter != null && trackerAdapter != null && binding != null) {
            trackerAdapter.setCurrentUser(currentUser);
            if (currentUser.isAdmin()) {
                trackerAdapter.setOnStudentClickListener(this::showStudentExamDetails);
            } else {
                trackerAdapter.setOnStudentClickListener(null);
            }
            if (binding.tabResults.getSelectedTabPosition() == 0) loadResults();
            else loadTracker();
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityStudentResultsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);
        currentUser = sessionManager.getUserDetails();

        binding.toolbarStudentResults.setNavigationIcon(android.R.drawable.ic_menu_revert);
        binding.toolbarStudentResults.setNavigationOnClickListener(v -> finish());

        setupRecyclerViews();
        setupTabs();
        binding.etResultsSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                resultAdapter.filter(s == null ? "" : s.toString());
                trackerAdapter.filter(s == null ? "" : s.toString());
                boolean trackerVisible = binding.tabResults.getSelectedTabPosition() == 1;
                binding.tvEmptyAllResults.setVisibility(!trackerVisible && resultAdapter.getItemCount() == 0 ? View.VISIBLE : View.GONE);
                binding.tvEmptyTracker.setVisibility(trackerVisible && trackerAdapter.getItemCount() == 0 ? View.VISIBLE : View.GONE);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
        loadResults();
    }

    private void setupRecyclerViews() {
        resultAdapter = new ExamResultAdapter(true, result -> openStudentQuestionReview(result));
        binding.rvAllStudentResults.setLayoutManager(new LinearLayoutManager(this));
        binding.rvAllStudentResults.setAdapter(resultAdapter);

        trackerAdapter = new StudentTrackerAdapter(dbHelper, currentUser);
        if (currentUser != null && currentUser.isAdmin()) {
            trackerAdapter.setOnStudentClickListener(this::showStudentExamDetails);
        }
        binding.rvStudentTracker.setLayoutManager(new LinearLayoutManager(this));
        binding.rvStudentTracker.setAdapter(trackerAdapter);
    }

    private void setupTabs() {
        binding.tabResults.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                if (tab.getPosition() == 0) {
                    binding.layoutSubmissions.setVisibility(View.VISIBLE);
                    binding.layoutTracker.setVisibility(View.GONE);
                    binding.tilResultsSearch.setHint(R.string.search_submissions);
                    binding.tvEmptyAllResults.setVisibility(resultAdapter.getItemCount() == 0 ? View.VISIBLE : View.GONE);
                    loadResults();
                } else {
                    binding.layoutSubmissions.setVisibility(View.GONE);
                    binding.layoutTracker.setVisibility(View.VISIBLE);
                    binding.tilResultsSearch.setHint(R.string.search_tracker_students);
                    loadTracker();
                }
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void loadResults() {
        List<ExamResult> results;
        if (currentUser != null && currentUser.isAdmin()) {
            results = dbHelper.getAllResults();
        } else if (currentUser != null && currentUser.isTeacher()) {
            // Requirement 11: Teachers only see submissions for their own assigned courses!
            results = dbHelper.getResultsForTeacherStrict(currentUser);
        } else {
            results = dbHelper.getAllResults();
        }
        resultAdapter.setResults(results);
        resultAdapter.filter(binding.etResultsSearch.getText() == null ? "" : binding.etResultsSearch.getText().toString());
        binding.tvEmptyAllResults.setVisibility(resultAdapter.getItemCount() == 0 ? View.VISIBLE : View.GONE);
    }

    private void loadTracker() {
        List<User> students;
        if (currentUser != null && currentUser.isAdmin()) {
            students = dbHelper.getUsersByRole(User.ROLE_STUDENT);
        } else if (currentUser != null && currentUser.isTeacher()) {
            // Requirement 7: Teachers only see students enrolled in their assigned courses!
            students = dbHelper.getStudentsForTeacherStrict(currentUser);
        } else {
            students = dbHelper.getUsersByRole(User.ROLE_STUDENT);
        }
        trackerAdapter.setStudents(students);
        trackerAdapter.filter(binding.etResultsSearch.getText() == null ? "" : binding.etResultsSearch.getText().toString());
        binding.tvEmptyTracker.setVisibility(trackerAdapter.getItemCount() == 0 ? View.VISIBLE : View.GONE);
    }

    private void openStudentQuestionReview(ExamResult result) {
        List<Question> questions = dbHelper.getQuestionsForExam(result.getExamId());
        if (questions.isEmpty()) {
            Toast.makeText(this, "Questions for this test no longer exist.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Parse student selected answers
        if (result.getUserAnswers() != null && !result.getUserAnswers().isEmpty()) {
            String[] answers = result.getUserAnswers().split(",");
            for (int i = 0; i < questions.size() && i < answers.length; i++) {
                if (questions.get(i).isMCQ() || questions.get(i).isTrueFalse()) {
                    try {
                        questions.get(i).setSelectedOption(Integer.parseInt(answers[i].trim()));
                    } catch (NumberFormatException ignored) {
                        questions.get(i).setSelectedOption(-1);
                    }
                } else {
                    questions.get(i).setUserTextAnswer(answers[i].trim());
                }
            }
        }

        ExamDataHolder.getInstance().setCurrentResult(result);
        ExamDataHolder.getInstance().setQuestions(questions);

        startActivity(new Intent(this, QuestionReviewActivity.class));
    }

    private void showStudentExamDetails(User student) {
        List<Exam> eligibleExams = new ArrayList<>();
        for (Exam exam : dbHelper.getAllExams()) {
            if (exam.isPublished() && dbHelper.isExamForStudent(exam, student)) eligibleExams.add(exam);
        }

        List<ExamResult> results = dbHelper.getUserResults(student.getId());
        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(16), dp(12), dp(16), dp(16));
        scrollView.addView(content);

        TextView studentInfo = createDetailText("ID: " +
                (student.getUserCodeId() == null ? "N/A" : student.getUserCodeId()) +
                "   |   Year " + student.getAcademicYear() +
                "\nDepartment: " + (student.getDepartment() == null ? "N/A" : student.getDepartment()),
                14, false, R.color.text_secondary);
        studentInfo.setPadding(dp(4), dp(2), dp(4), dp(12));
        content.addView(studentInfo);

        if (eligibleExams.isEmpty()) {
            TextView empty = createDetailText(
                    "No published exams are assigned to this student's department, year, and courses.",
                    14, false, R.color.text_secondary);
            content.addView(empty);
        }

        for (Exam exam : eligibleExams) {
            List<ExamResult> attempts = new ArrayList<>();
            for (ExamResult result : results) {
                if (result.getExamId() == exam.getId()) attempts.add(result);
            }

            MaterialCardView examCard = new MaterialCardView(this);
            examCard.setCardBackgroundColor(ContextCompat.getColor(this, R.color.surface_white));
            examCard.setStrokeColor(ContextCompat.getColor(this, R.color.divider));
            examCard.setStrokeWidth(dp(1));
            examCard.setRadius(dp(14));
            examCard.setCardElevation(dp(2));
            LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            cardParams.bottomMargin = dp(12);
            examCard.setLayoutParams(cardParams);

            LinearLayout examContent = new LinearLayout(this);
            examContent.setOrientation(LinearLayout.VERTICAL);
            examContent.setPadding(dp(16), dp(14), dp(16), dp(14));
            examCard.addView(examContent);

            examContent.addView(createDetailText(exam.getTitle(), 17, true, R.color.text_primary));
            examContent.addView(createDetailText("Course: " +
                    (exam.getCourse() == null ? "N/A" : exam.getCourse()), 13, false,
                    R.color.text_secondary));
            examContent.addView(createDetailText(
                    attempts.isEmpty() ? "Status: Not submitted" : "Status: Submitted",
                    14, true, attempts.isEmpty() ? R.color.fail_red : R.color.pass_green));
            examContent.addView(createDetailText("Attempts: " + attempts.size(), 13, false,
                    R.color.text_secondary));

            for (int i = 0; i < attempts.size(); i++) {
                ExamResult attempt = attempts.get(i);
                View divider = new View(this);
                divider.setBackgroundColor(ContextCompat.getColor(this, R.color.divider));
                LinearLayout.LayoutParams dividerParams = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, dp(1));
                dividerParams.topMargin = dp(10);
                dividerParams.bottomMargin = dp(10);
                examContent.addView(divider, dividerParams);

                String attemptDetails = "Attempt " + (attempts.size() - i) +
                        "\nStarted: " + valueOr(attempt.getStartedAt(), "Not recorded") +
                        "\nSubmitted: " + valueOr(attempt.getTimestamp(), "Not recorded") +
                        "\nDuration: " + formatDuration(attempt.getTimeTakenSeconds()) +
                        "\nCheating warnings: " + attempt.getCheatingWarnings() +
                        "\nScore: " + attempt.getScore() + "%";
                examContent.addView(createDetailText(attemptDetails, 13, false,
                        R.color.text_primary));
            }
            content.addView(examCard);
        }

        new android.app.AlertDialog.Builder(this)
                .setTitle(student.getName() + " - Exam status")
                .setView(scrollView)
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }

    private TextView createDetailText(String text, int textSizeSp, boolean bold, int textColor) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(textSizeSp);
        view.setTextColor(ContextCompat.getColor(this, textColor));
        if (bold) view.setTypeface(null, android.graphics.Typeface.BOLD);
        view.setLineSpacing(dp(2), 1f);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = dp(5);
        view.setLayoutParams(params);
        return view;
    }

    private String valueOr(String value, String fallback) {
        return value == null || value.trim().isEmpty() ? fallback : value;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private String formatDuration(int seconds) {
        return String.format(java.util.Locale.getDefault(), "%d min %02d sec",
                Math.max(0, seconds) / 60, Math.max(0, seconds) % 60);
    }
}

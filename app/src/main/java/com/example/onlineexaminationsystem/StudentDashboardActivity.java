package com.example.onlineexaminationsystem;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.onlineexaminationsystem.adapter.ExamAdapter;
import com.example.onlineexaminationsystem.adapter.ExamResultAdapter;
import com.example.onlineexaminationsystem.database.DatabaseHelper;
import com.example.onlineexaminationsystem.databinding.ActivityStudentDashboardBinding;
import com.example.onlineexaminationsystem.model.Exam;
import com.example.onlineexaminationsystem.model.ExamResult;
import com.example.onlineexaminationsystem.model.Question;
import com.example.onlineexaminationsystem.model.User;
import com.example.onlineexaminationsystem.utils.ExamDataHolder;
import com.example.onlineexaminationsystem.utils.SessionManager;
import com.example.onlineexaminationsystem.utils.StudentExamFilterManager;
import com.google.android.material.tabs.TabLayout;

import java.util.List;
import java.util.Locale;

public class StudentDashboardActivity extends AppCompatActivity {

    private ActivityStudentDashboardBinding binding;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private User currentUser;
    private ExamAdapter examAdapter;
    private ExamResultAdapter historyAdapter;

    private int currentTabPosition = 0; // 0 = Practice, 1 = Official, 2 = History

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityStudentDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);
        currentUser = sessionManager.getUserDetails(dbHelper);

        if (currentUser == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        binding.tvWelcomeName.setText(getString(R.string.welcome_user, currentUser.getName()));

        binding.btnLogout.setOnClickListener(v -> confirmLogout());
        binding.btnSettings.setOnClickListener(v -> startActivity(new Intent(this, SettingsActivity.class)));

        setupRecyclerViews();
        setupTabs();
    }

    @Override
    protected void onResume() {
        super.onResume();
        User refreshedUser = sessionManager.getUserDetails(dbHelper);
        if (refreshedUser == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }
        if (!refreshedUser.isStudent()) {
            startActivity(new Intent(this, AdminDashboardActivity.class));
            finish();
            return;
        }
        currentUser = refreshedUser;
        binding.tvWelcomeName.setText(getString(R.string.welcome_user, currentUser.getName()));
        loadData();
    }

    private void setupRecyclerViews() {
        examAdapter = new ExamAdapter(new ExamAdapter.OnExamClickListener() {
            @Override
            public void onExamClick(Exam exam) {
                if (exam.getQuestionCount() == 0) {
                    Toast.makeText(StudentDashboardActivity.this, "This exam has no questions added yet.", Toast.LENGTH_SHORT).show();
                    return;
                }
                Intent intent = new Intent(StudentDashboardActivity.this, TakeExamActivity.class);
                intent.putExtra("EXAM_ID", exam.getId());
                startActivity(intent);
            }

            @Override
            public void onEditClick(Exam exam) {}

            @Override
            public void onDeleteClick(Exam exam) {}
        }, false, dbHelper, currentUser);

        binding.rvExams.setLayoutManager(new LinearLayoutManager(this));
        binding.rvExams.setAdapter(examAdapter);

        // History Adapter with click to review questions!
        historyAdapter = new ExamResultAdapter(false, new ExamResultAdapter.OnResultClickListener() {
            @Override
            public void onResultClick(ExamResult result) {
                openQuestionReview(result);
            }
        });
        binding.rvHistory.setLayoutManager(new LinearLayoutManager(this));
        binding.rvHistory.setAdapter(historyAdapter);
    }

    private void setupTabs() {
        binding.tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                currentTabPosition = tab.getPosition();
                loadDataForTab();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void loadData() {
        loadDataForTab();

        // Update overall stats strictly filtered by student's department and academic year
        List<ExamResult> results = StudentExamFilterManager.getFilteredHistoryForStudent(dbHelper, currentUser);
        int takenCount = results.size();
        double totalScore = 0;
        for (ExamResult r : results) {
            totalScore += r.getScore();
        }
        double avgScore = takenCount > 0 ? (totalScore / takenCount) : 0;

        binding.tvStatCompleted.setText(String.valueOf(takenCount));
        binding.tvStatAvgScore.setText(String.format(Locale.getDefault(), "%.0f%%", avgScore));
    }

    private void loadDataForTab() {
        if (currentTabPosition == 0) {
            // Practice Tests (Strictly filtered by Student's Department and Academic Year)
            binding.layoutAvailableExams.setVisibility(View.VISIBLE);
            binding.layoutHistory.setVisibility(View.GONE);

            List<Exam> practiceExams = StudentExamFilterManager.getFilteredExamsForStudent(dbHelper, currentUser, Exam.TYPE_PRACTICE);
            examAdapter.setExams(practiceExams);
            binding.tvEmptyExams.setVisibility(practiceExams.isEmpty() ? View.VISIBLE : View.GONE);

        } else if (currentTabPosition == 1) {
            // Official Exams (Strictly filtered by Student's Department and Academic Year)
            binding.layoutAvailableExams.setVisibility(View.VISIBLE);
            binding.layoutHistory.setVisibility(View.GONE);

            List<Exam> officialExams = StudentExamFilterManager.getFilteredExamsForStudent(dbHelper, currentUser, Exam.TYPE_OFFICIAL);
            examAdapter.setExams(officialExams);
            binding.tvEmptyExams.setVisibility(officialExams.isEmpty() ? View.VISIBLE : View.GONE);

        } else {
            // History (Strictly filtered by Student's Department and Academic Year)
            binding.layoutAvailableExams.setVisibility(View.GONE);
            binding.layoutHistory.setVisibility(View.VISIBLE);

            List<ExamResult> results = StudentExamFilterManager.getFilteredHistoryForStudent(dbHelper, currentUser);
            historyAdapter.setResults(results);
            binding.tvEmptyHistory.setVisibility(results.isEmpty() ? View.VISIBLE : View.GONE);
        }
    }

    private void openQuestionReview(ExamResult result) {
        List<Question> questions = dbHelper.getQuestionsForExam(result.getExamId());
        if (questions.isEmpty()) {
            Toast.makeText(this, "Questions for this test no longer exist.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Parse user saved answers if present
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

    private void confirmLogout() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to log out?")
                .setPositiveButton("Logout", (dialog, which) -> {
                    sessionManager.logoutUser();
                    startActivity(new Intent(StudentDashboardActivity.this, LoginActivity.class));
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}

package com.example.onlineexaminationsystem;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.onlineexaminationsystem.adapter.ExamResultAdapter;
import com.example.onlineexaminationsystem.adapter.StudentTrackerAdapter;
import com.example.onlineexaminationsystem.database.DatabaseHelper;
import com.example.onlineexaminationsystem.databinding.ActivityStudentResultsBinding;
import com.example.onlineexaminationsystem.model.ExamResult;
import com.example.onlineexaminationsystem.model.Question;
import com.example.onlineexaminationsystem.model.User;
import com.example.onlineexaminationsystem.utils.ExamDataHolder;
import com.example.onlineexaminationsystem.utils.SessionManager;
import com.google.android.material.tabs.TabLayout;

import java.util.List;

public class StudentResultsActivity extends AppCompatActivity {

    private ActivityStudentResultsBinding binding;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private User currentUser;
    private ExamResultAdapter resultAdapter;
    private StudentTrackerAdapter trackerAdapter;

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
        loadResults();
    }

    private void setupRecyclerViews() {
        resultAdapter = new ExamResultAdapter(true, result -> openStudentQuestionReview(result));
        binding.rvAllStudentResults.setLayoutManager(new LinearLayoutManager(this));
        binding.rvAllStudentResults.setAdapter(resultAdapter);

        trackerAdapter = new StudentTrackerAdapter(dbHelper, currentUser);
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
                    loadResults();
                } else {
                    binding.layoutSubmissions.setVisibility(View.GONE);
                    binding.layoutTracker.setVisibility(View.VISIBLE);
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
        binding.tvEmptyAllResults.setVisibility(results.isEmpty() ? View.VISIBLE : View.GONE);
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
        binding.tvEmptyTracker.setVisibility(students.isEmpty() ? View.VISIBLE : View.GONE);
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
                try {
                    questions.get(i).setSelectedOption(Integer.parseInt(answers[i].trim()));
                } catch (Exception ignored) {}
            }
        }

        ExamDataHolder.getInstance().setCurrentResult(result);
        ExamDataHolder.getInstance().setQuestions(questions);

        startActivity(new Intent(this, QuestionReviewActivity.class));
    }
}

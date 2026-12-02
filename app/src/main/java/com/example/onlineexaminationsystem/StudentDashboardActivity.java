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
import com.example.onlineexaminationsystem.model.User;
import com.example.onlineexaminationsystem.utils.SessionManager;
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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityStudentDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);
        currentUser = sessionManager.getUserDetails();

        if (currentUser == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        binding.tvWelcomeName.setText("Welcome, " + currentUser.getName() + "!");

        binding.btnLogout.setOnClickListener(v -> confirmLogout());

        setupRecyclerViews();
        setupTabs();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    private void setupRecyclerViews() {
        // Available Exams Adapter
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
            public void onDeleteClick(Exam exam) {
                // Not applicable for student
            }
        }, false);

        binding.rvExams.setLayoutManager(new LinearLayoutManager(this));
        binding.rvExams.setAdapter(examAdapter);

        // History Adapter
        historyAdapter = new ExamResultAdapter(false);
        binding.rvHistory.setLayoutManager(new LinearLayoutManager(this));
        binding.rvHistory.setAdapter(historyAdapter);
    }

    private void setupTabs() {
        binding.tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                if (tab.getPosition() == 0) {
                    binding.layoutAvailableExams.setVisibility(View.VISIBLE);
                    binding.layoutHistory.setVisibility(View.GONE);
                } else {
                    binding.layoutAvailableExams.setVisibility(View.GONE);
                    binding.layoutHistory.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void loadData() {
        // Load available exams
        List<Exam> exams = dbHelper.getAllExams();
        examAdapter.setExams(exams);
        binding.tvEmptyExams.setVisibility(exams.isEmpty() ? View.VISIBLE : View.GONE);

        // Load user results & statistics
        List<ExamResult> results = dbHelper.getUserResults(currentUser.getId());
        historyAdapter.setResults(results);
        binding.tvEmptyHistory.setVisibility(results.isEmpty() ? View.VISIBLE : View.GONE);

        // Update stats
        int takenCount = results.size();
        double totalScore = 0;
        for (ExamResult r : results) {
            totalScore += r.getScore();
        }
        double avgScore = takenCount > 0 ? (totalScore / takenCount) : 0;

        binding.tvStatCompleted.setText(String.valueOf(takenCount));
        binding.tvStatAvgScore.setText(String.format(Locale.getDefault(), "%.0f%%", avgScore));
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

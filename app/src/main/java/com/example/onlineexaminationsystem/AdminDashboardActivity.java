package com.example.onlineexaminationsystem;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.onlineexaminationsystem.adapter.ExamAdapter;
import com.example.onlineexaminationsystem.database.DatabaseHelper;
import com.example.onlineexaminationsystem.databinding.ActivityAdminDashboardBinding;
import com.example.onlineexaminationsystem.model.Exam;
import com.example.onlineexaminationsystem.model.User;
import com.example.onlineexaminationsystem.utils.SessionManager;

import java.util.List;

public class AdminDashboardActivity extends AppCompatActivity {

    private ActivityAdminDashboardBinding binding;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private User currentUser;
    private ExamAdapter examAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAdminDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);
        currentUser = sessionManager.getUserDetails();

        if (currentUser == null || !currentUser.isTeacher()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        binding.tvAdminWelcome.setText("Welcome, " + currentUser.getName() + "!");

        binding.btnAdminLogout.setOnClickListener(v -> confirmLogout());

        binding.cardCreateExam.setOnClickListener(v -> {
            startActivity(new Intent(AdminDashboardActivity.this, CreateExamActivity.class));
        });

        binding.cardStudentResults.setOnClickListener(v -> {
            startActivity(new Intent(AdminDashboardActivity.this, StudentResultsActivity.class));
        });

        setupRecyclerView();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadExams();
    }

    private void setupRecyclerView() {
        examAdapter = new ExamAdapter(new ExamAdapter.OnExamClickListener() {
            @Override
            public void onExamClick(Exam exam) {
                Intent intent = new Intent(AdminDashboardActivity.this, ManageQuestionsActivity.class);
                intent.putExtra("EXAM_ID", exam.getId());
                startActivity(intent);
            }

            @Override
            public void onDeleteClick(Exam exam) {
                confirmDeleteExam(exam);
            }
        }, true);

        binding.rvAdminExams.setLayoutManager(new LinearLayoutManager(this));
        binding.rvAdminExams.setAdapter(examAdapter);
    }

    private void loadExams() {
        List<Exam> exams = dbHelper.getAllExams();
        examAdapter.setExams(exams);
        binding.tvAdminEmptyExams.setVisibility(exams.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void confirmDeleteExam(Exam exam) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Exam")
                .setMessage("Are you sure you want to delete '" + exam.getTitle() + "' and all its questions and results?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    boolean success = dbHelper.deleteExam(exam.getId());
                    if (success) {
                        Toast.makeText(AdminDashboardActivity.this, "Exam deleted", Toast.LENGTH_SHORT).show();
                        loadExams();
                    } else {
                        Toast.makeText(AdminDashboardActivity.this, "Failed to delete exam", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void confirmLogout() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to log out?")
                .setPositiveButton("Logout", (dialog, which) -> {
                    sessionManager.logoutUser();
                    startActivity(new Intent(AdminDashboardActivity.this, LoginActivity.class));
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}

package com.example.onlineexaminationsystem;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.onlineexaminationsystem.database.DatabaseHelper;
import com.example.onlineexaminationsystem.databinding.ActivityCreateExamBinding;
import com.example.onlineexaminationsystem.model.Exam;
import com.example.onlineexaminationsystem.model.User;
import com.example.onlineexaminationsystem.utils.SessionManager;

public class CreateExamActivity extends AppCompatActivity {

    private ActivityCreateExamBinding binding;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private User currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCreateExamBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);
        currentUser = sessionManager.getUserDetails();

        binding.toolbarCreateExam.setNavigationIcon(android.R.drawable.ic_menu_revert);
        binding.toolbarCreateExam.setNavigationOnClickListener(v -> finish());

        binding.btnCreateExamSubmit.setOnClickListener(v -> saveExam());
    }

    private void saveExam() {
        String title = binding.etCreateExamTitle.getText() != null ? binding.etCreateExamTitle.getText().toString().trim() : "";
        String subject = binding.etCreateExamSubject.getText() != null ? binding.etCreateExamSubject.getText().toString().trim() : "";
        String durationStr = binding.etCreateExamDuration.getText() != null ? binding.etCreateExamDuration.getText().toString().trim() : "";
        String passMarkStr = binding.etCreateExamPassMark.getText() != null ? binding.etCreateExamPassMark.getText().toString().trim() : "";

        if (TextUtils.isEmpty(title)) {
            binding.tilExamTitle.setError("Title is required");
            return;
        } else {
            binding.tilExamTitle.setError(null);
        }

        if (TextUtils.isEmpty(subject)) {
            binding.tilExamSubject.setError("Subject is required");
            return;
        } else {
            binding.tilExamSubject.setError(null);
        }

        if (TextUtils.isEmpty(durationStr)) {
            binding.tilExamDuration.setError("Duration is required");
            return;
        } else {
            binding.tilExamDuration.setError(null);
        }

        if (TextUtils.isEmpty(passMarkStr)) {
            binding.tilExamPassMark.setError("Pass percentage is required");
            return;
        } else {
            binding.tilExamPassMark.setError(null);
        }

        int duration = Integer.parseInt(durationStr);
        int passMark = Integer.parseInt(passMarkStr);

        Exam exam = new Exam(title, subject, duration, passMark, currentUser != null ? currentUser.getId() : -1);
        long examId = dbHelper.addExam(exam);

        if (examId != -1) {
            Toast.makeText(this, "Exam created! Add questions now.", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, ManageQuestionsActivity.class);
            intent.putExtra("EXAM_ID", (int) examId);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Failed to create exam", Toast.LENGTH_SHORT).show();
        }
    }
}

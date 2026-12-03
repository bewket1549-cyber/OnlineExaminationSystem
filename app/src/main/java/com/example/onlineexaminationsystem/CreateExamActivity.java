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

    private int editExamId = -1;
    private Exam existingExam;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCreateExamBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);
        currentUser = sessionManager.getUserDetails();

        editExamId = getIntent().getIntExtra("EDIT_EXAM_ID", -1);

        binding.toolbarCreateExam.setNavigationIcon(android.R.drawable.ic_menu_revert);
        binding.toolbarCreateExam.setNavigationOnClickListener(v -> finish());

        // Default permission toggles based on radio choice
        binding.rgExamType.setOnCheckedChangeListener((group, checkedId) -> {
            if (editExamId == -1) { // Only auto-set permission default when creating new exam
                if (checkedId == R.id.rbPracticeType) {
                    binding.switchPublishPermission.setChecked(true);
                    binding.switchImmediateResult.setChecked(true);
                } else if (checkedId == R.id.rbOfficialType) {
                    binding.switchPublishPermission.setChecked(false);
                    binding.switchImmediateResult.setChecked(false);
                }
            }
        });

        if (editExamId != -1) {
            existingExam = dbHelper.getExamById(editExamId);
            if (existingExam != null) {
                populateFieldsForEdit();
            }
        }

        // Restrict exam duration editing to Admin only if students have taken exam (Requirement 5)
        if (editExamId != -1 && existingExam != null && dbHelper.hasAnyStudentTakenExam(editExamId) && currentUser != null && !currentUser.isAdmin()) {
            binding.etCreateExamDuration.setEnabled(false);
            binding.tilExamDuration.setHelperText("Students have started this exam. Duration extension requires System Admin.");
        }

        binding.btnCreateExamSubmit.setOnClickListener(v -> saveExam());
    }

    private void populateFieldsForEdit() {
        binding.toolbarCreateExam.setTitle("Edit Exam");
        binding.etCreateExamTitle.setText(existingExam.getTitle());
        binding.etCreateExamSubject.setText(existingExam.getSubject());
        binding.etCreateExamDuration.setText(String.valueOf(existingExam.getDurationMinutes()));
        binding.etCreateExamPassMark.setText(String.valueOf(existingExam.getPassMarkPercent()));

        if (existingExam.isPractice()) {
            binding.rbPracticeType.setChecked(true);
        } else {
            binding.rbOfficialType.setChecked(true);
        }

        binding.switchPublishPermission.setChecked(existingExam.isPublished());
        binding.switchImmediateResult.setChecked(existingExam.isShowResultImmediately());
        binding.btnCreateExamSubmit.setText("Update Exam Settings");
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
        String examType = binding.rbOfficialType.isChecked() ? Exam.TYPE_OFFICIAL : Exam.TYPE_PRACTICE;
        boolean isPublished = binding.switchPublishPermission.isChecked();
        boolean showResultImmediately = binding.switchImmediateResult.isChecked();

        String dept = currentUser != null ? currentUser.getDepartment() : "";
        String course = currentUser != null ? currentUser.getCourse() : "";

        if (editExamId != -1 && existingExam != null) {
            existingExam.setTitle(title);
            existingExam.setSubject(subject);
            existingExam.setDurationMinutes(duration);
            existingExam.setPassMarkPercent(passMark);
            existingExam.setExamType(examType);
            existingExam.setPublished(isPublished);
            existingExam.setShowResultImmediately(showResultImmediately);

            boolean success = dbHelper.updateExam(existingExam);
            if (success) {
                Toast.makeText(this, "Exam updated successfully!", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Failed to update exam", Toast.LENGTH_SHORT).show();
            }
        } else {
            Exam exam = new Exam(title, subject, dept, course, duration, passMark, currentUser != null ? currentUser.getId() : -1, examType, isPublished, showResultImmediately);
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
}

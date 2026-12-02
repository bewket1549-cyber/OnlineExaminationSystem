package com.example.onlineexaminationsystem;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.RadioButton;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.onlineexaminationsystem.adapter.ManageQuestionAdapter;
import com.example.onlineexaminationsystem.database.DatabaseHelper;
import com.example.onlineexaminationsystem.databinding.ActivityManageQuestionsBinding;
import com.example.onlineexaminationsystem.databinding.DialogAddQuestionBinding;
import com.example.onlineexaminationsystem.model.Exam;
import com.example.onlineexaminationsystem.model.Question;

import java.util.List;

public class ManageQuestionsActivity extends AppCompatActivity {

    private ActivityManageQuestionsBinding binding;
    private DatabaseHelper dbHelper;
    private Exam exam;
    private int examId;
    private ManageQuestionAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityManageQuestionsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dbHelper = new DatabaseHelper(this);

        examId = getIntent().getIntExtra("EXAM_ID", -1);
        if (examId == -1) {
            Toast.makeText(this, "Invalid Exam", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        exam = dbHelper.getExamById(examId);
        if (exam != null) {
            binding.tvExamTitleHeader.setText(exam.getTitle());
        }

        binding.toolbarManageQ.setNavigationIcon(android.R.drawable.ic_menu_revert);
        binding.toolbarManageQ.setNavigationOnClickListener(v -> finish());

        binding.btnAddQuestion.setOnClickListener(v -> showAddQuestionDialog());

        setupRecyclerView();
        loadQuestions();
    }

    private void setupRecyclerView() {
        adapter = new ManageQuestionAdapter(question -> confirmDeleteQuestion(question));
        binding.rvManageQuestions.setLayoutManager(new LinearLayoutManager(this));
        binding.rvManageQuestions.setAdapter(adapter);
    }

    private void loadQuestions() {
        List<Question> questions = dbHelper.getQuestionsForExam(examId);
        adapter.setQuestions(questions);
        binding.tvEmptyQuestions.setVisibility(questions.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void showAddQuestionDialog() {
        DialogAddQuestionBinding dialogBinding = DialogAddQuestionBinding.inflate(LayoutInflater.from(this));

        new AlertDialog.Builder(this)
                .setTitle("Create Multiple Choice Question")
                .setView(dialogBinding.getRoot())
                .setPositiveButton("Add Question", (dialog, which) -> {
                    String qText = dialogBinding.etAddQText.getText() != null ? dialogBinding.etAddQText.getText().toString().trim() : "";
                    String optA = dialogBinding.etOptA.getText() != null ? dialogBinding.etOptA.getText().toString().trim() : "";
                    String optB = dialogBinding.etOptB.getText() != null ? dialogBinding.etOptB.getText().toString().trim() : "";
                    String optC = dialogBinding.etOptC.getText() != null ? dialogBinding.etOptC.getText().toString().trim() : "";
                    String optD = dialogBinding.etOptD.getText() != null ? dialogBinding.etOptD.getText().toString().trim() : "";
                    String explanation = dialogBinding.etExplanation.getText() != null ? dialogBinding.etExplanation.getText().toString().trim() : "";

                    if (TextUtils.isEmpty(qText) || TextUtils.isEmpty(optA) || TextUtils.isEmpty(optB)
                            || TextUtils.isEmpty(optC) || TextUtils.isEmpty(optD)) {
                        Toast.makeText(ManageQuestionsActivity.this, "Please fill in all question fields and options.", Toast.LENGTH_LONG).show();
                        return;
                    }

                    int selectedRbId = dialogBinding.rgCorrectOpt.getCheckedRadioButtonId();
                    int correctOption = 0;
                    if (selectedRbId == R.id.rbOptB) correctOption = 1;
                    else if (selectedRbId == R.id.rbOptC) correctOption = 2;
                    else if (selectedRbId == R.id.rbOptD) correctOption = 3;

                    Question q = new Question(examId, qText, optA, optB, optC, optD, correctOption, explanation);
                    long qId = dbHelper.addQuestion(q);

                    if (qId != -1) {
                        Toast.makeText(ManageQuestionsActivity.this, "Question added!", Toast.LENGTH_SHORT).show();
                        loadQuestions();
                    } else {
                        Toast.makeText(ManageQuestionsActivity.this, "Failed to add question", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void confirmDeleteQuestion(Question question) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Question")
                .setMessage("Are you sure you want to delete this question?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    boolean success = dbHelper.deleteQuestion(question.getId());
                    if (success) {
                        Toast.makeText(ManageQuestionsActivity.this, "Question deleted", Toast.LENGTH_SHORT).show();
                        loadQuestions();
                    } else {
                        Toast.makeText(ManageQuestionsActivity.this, "Failed to delete", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}

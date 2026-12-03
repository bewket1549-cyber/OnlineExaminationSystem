package com.example.onlineexaminationsystem;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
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

        binding.btnAddQuestion.setOnClickListener(v -> showQuestionDialog(null));

        setupRecyclerView();
        loadQuestions();
    }

    private void setupRecyclerView() {
        adapter = new ManageQuestionAdapter(new ManageQuestionAdapter.OnQuestionClickListener() {
            @Override
            public void onEdit(Question question) {
                showQuestionDialog(question);
            }

            @Override
            public void onDelete(Question question) {
                confirmDeleteQuestion(question);
            }
        });

        binding.rvManageQuestions.setLayoutManager(new LinearLayoutManager(this));
        binding.rvManageQuestions.setAdapter(adapter);
    }

    private void loadQuestions() {
        List<Question> questions = dbHelper.getQuestionsForExam(examId);
        adapter.setQuestions(questions);
        binding.tvEmptyQuestions.setVisibility(questions.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void showQuestionDialog(Question questionToEdit) {
        DialogAddQuestionBinding dialogBinding = DialogAddQuestionBinding.inflate(LayoutInflater.from(this));
        boolean isEditMode = (questionToEdit != null);

        // Dynamic view toggles
        dialogBinding.rgQuestionType.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbTypeMCQ) {
                dialogBinding.tilAddQText.setVisibility(View.VISIBLE);
                dialogBinding.layoutMcqOptions.setVisibility(View.VISIBLE);
                dialogBinding.layoutTrueFalse.setVisibility(View.GONE);
                dialogBinding.layoutMatching.setVisibility(View.GONE);
                dialogBinding.layoutTextAnswers.setVisibility(View.GONE);
            } else if (checkedId == R.id.rbTypeTrueFalse) {
                dialogBinding.tilAddQText.setVisibility(View.VISIBLE);
                dialogBinding.layoutMcqOptions.setVisibility(View.GONE);
                dialogBinding.layoutTrueFalse.setVisibility(View.VISIBLE);
                dialogBinding.layoutMatching.setVisibility(View.GONE);
                dialogBinding.layoutTextAnswers.setVisibility(View.GONE);
            } else if (checkedId == R.id.rbTypeMatching) {
                // For Matching format, statement prompt is not required (Requirement 4)
                dialogBinding.tilAddQText.setVisibility(View.GONE);
                dialogBinding.layoutMcqOptions.setVisibility(View.GONE);
                dialogBinding.layoutTrueFalse.setVisibility(View.GONE);
                dialogBinding.layoutMatching.setVisibility(View.VISIBLE);
                dialogBinding.layoutTextAnswers.setVisibility(View.GONE);
            } else {
                dialogBinding.tilAddQText.setVisibility(View.VISIBLE);
                dialogBinding.layoutMcqOptions.setVisibility(View.GONE);
                dialogBinding.layoutTrueFalse.setVisibility(View.GONE);
                dialogBinding.layoutMatching.setVisibility(View.GONE);
                dialogBinding.layoutTextAnswers.setVisibility(View.VISIBLE);
            }
        });

        // Prefill for edit mode
        if (isEditMode) {
            dialogBinding.etAddQText.setText(questionToEdit.getQuestionText());
            dialogBinding.etPoints.setText(String.valueOf(questionToEdit.getPoints()));
            dialogBinding.etExplanation.setText(questionToEdit.getExplanation());

            if (questionToEdit.isMCQ()) {
                dialogBinding.rbTypeMCQ.setChecked(true);
                dialogBinding.etOptA.setText(questionToEdit.getOptionA());
                dialogBinding.etOptB.setText(questionToEdit.getOptionB());
                dialogBinding.etOptC.setText(questionToEdit.getOptionC());
                dialogBinding.etOptD.setText(questionToEdit.getOptionD());
                dialogBinding.etOptE.setText(questionToEdit.getOptionE());

                int correct = questionToEdit.getCorrectOption();
                if (correct == 1) dialogBinding.rbOptB.setChecked(true);
                else if (correct == 2) dialogBinding.rbOptC.setChecked(true);
                else if (correct == 3) dialogBinding.rbOptD.setChecked(true);
                else if (correct == 4) dialogBinding.rbOptE.setChecked(true);
                else dialogBinding.rbOptA.setChecked(true);

            } else if (questionToEdit.isTrueFalse()) {
                dialogBinding.rbTypeTrueFalse.setChecked(true);
                if (questionToEdit.getCorrectOption() == 0) dialogBinding.rbTrue.setChecked(true);
                else dialogBinding.rbFalse.setChecked(true);

            } else if (questionToEdit.isMatching()) {
                dialogBinding.rbTypeMatching.setChecked(true);
                dialogBinding.etMatchingColA.setText(questionToEdit.getOptionA());
                dialogBinding.etMatchingColB.setText(questionToEdit.getOptionB());
                dialogBinding.etMatchingKey.setText(questionToEdit.getCorrectTextAnswer());

            } else {
                if (questionToEdit.isBlank()) dialogBinding.rbTypeBlank.setChecked(true);
                else dialogBinding.rbTypeWorkout.setChecked(true);
                dialogBinding.etCorrectTextAnswer.setText(questionToEdit.getCorrectTextAnswer());
            }
        }

        new AlertDialog.Builder(this)
                .setTitle(isEditMode ? "Edit Question" : "Create Question")
                .setView(dialogBinding.getRoot())
                .setPositiveButton(isEditMode ? "Update Question" : "Add Question", (dialog, which) -> {
                    String qText = dialogBinding.etAddQText.getText() != null ? dialogBinding.etAddQText.getText().toString().trim() : "";
                    String pointsStr = dialogBinding.etPoints.getText() != null ? dialogBinding.etPoints.getText().toString().trim() : "2";
                    int points = TextUtils.isEmpty(pointsStr) ? 2 : Integer.parseInt(pointsStr);
                    String explanation = dialogBinding.etExplanation.getText() != null ? dialogBinding.etExplanation.getText().toString().trim() : "";

                    int selectedTypeId = dialogBinding.rgQuestionType.getCheckedRadioButtonId();
                    String qType = Question.TYPE_MCQ;
                    String optA = "", optB = "", optC = "", optD = "", optE = "";
                    int correctOpt = 0;
                    String correctTextAns = "";

                    if (selectedTypeId == R.id.rbTypeMCQ) {
                        qType = Question.TYPE_MCQ;
                        optA = dialogBinding.etOptA.getText() != null ? dialogBinding.etOptA.getText().toString().trim() : "";
                        optB = dialogBinding.etOptB.getText() != null ? dialogBinding.etOptB.getText().toString().trim() : "";
                        optC = dialogBinding.etOptC.getText() != null ? dialogBinding.etOptC.getText().toString().trim() : "";
                        optD = dialogBinding.etOptD.getText() != null ? dialogBinding.etOptD.getText().toString().trim() : "";
                        optE = dialogBinding.etOptE.getText() != null ? dialogBinding.etOptE.getText().toString().trim() : "";

                        if (TextUtils.isEmpty(qText) || TextUtils.isEmpty(optA) || TextUtils.isEmpty(optB) || TextUtils.isEmpty(optC) || TextUtils.isEmpty(optD)) {
                            Toast.makeText(ManageQuestionsActivity.this, "Please fill in prompt and options A through D.", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        int selectedRbId = dialogBinding.rgCorrectOpt.getCheckedRadioButtonId();
                        if (selectedRbId == R.id.rbOptB) correctOpt = 1;
                        else if (selectedRbId == R.id.rbOptC) correctOpt = 2;
                        else if (selectedRbId == R.id.rbOptD) correctOpt = 3;
                        else if (selectedRbId == R.id.rbOptE) correctOpt = 4;

                    } else if (selectedTypeId == R.id.rbTypeTrueFalse) {
                        qType = Question.TYPE_TRUE_FALSE;
                        optA = "True";
                        optB = "False";
                        if (TextUtils.isEmpty(qText)) {
                            Toast.makeText(ManageQuestionsActivity.this, "Question prompt is required.", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        correctOpt = (dialogBinding.rgTrueFalse.getCheckedRadioButtonId() == R.id.rbTrue) ? 0 : 1;

                    } else if (selectedTypeId == R.id.rbTypeMatching) {
                        qType = Question.TYPE_MATCHING;
                        qText = "Match Column A items with Column B items:";
                        optA = dialogBinding.etMatchingColA.getText() != null ? dialogBinding.etMatchingColA.getText().toString().trim() : "";
                        optB = dialogBinding.etMatchingColB.getText() != null ? dialogBinding.etMatchingColB.getText().toString().trim() : "";
                        correctTextAns = dialogBinding.etMatchingKey.getText() != null ? dialogBinding.etMatchingKey.getText().toString().trim() : "";

                        if (TextUtils.isEmpty(optA) || TextUtils.isEmpty(optB) || TextUtils.isEmpty(correctTextAns)) {
                            Toast.makeText(ManageQuestionsActivity.this, "Please fill in Column A, Column B, and Matching Answer Key.", Toast.LENGTH_SHORT).show();
                            return;
                        }

                    } else if (selectedTypeId == R.id.rbTypeBlank) {
                        qType = Question.TYPE_BLANK;
                        if (TextUtils.isEmpty(qText)) {
                            Toast.makeText(ManageQuestionsActivity.this, "Question prompt is required.", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        correctTextAns = dialogBinding.etCorrectTextAnswer.getText() != null ? dialogBinding.etCorrectTextAnswer.getText().toString().trim() : "";

                    } else if (selectedTypeId == R.id.rbTypeWorkout) {
                        qType = Question.TYPE_WORKOUT;
                        if (TextUtils.isEmpty(qText)) {
                            Toast.makeText(ManageQuestionsActivity.this, "Question prompt is required.", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        correctTextAns = dialogBinding.etCorrectTextAnswer.getText() != null ? dialogBinding.etCorrectTextAnswer.getText().toString().trim() : "";
                    }

                    if (isEditMode) {
                        questionToEdit.setQuestionType(qType);
                        questionToEdit.setQuestionText(qText);
                        questionToEdit.setOptionA(optA);
                        questionToEdit.setOptionB(optB);
                        questionToEdit.setOptionC(optC);
                        questionToEdit.setOptionD(optD);
                        questionToEdit.setOptionE(optE);
                        questionToEdit.setCorrectOption(correctOpt);
                        questionToEdit.setCorrectTextAnswer(correctTextAns);
                        questionToEdit.setPoints(points);
                        questionToEdit.setExplanation(explanation);

                        boolean success = dbHelper.updateQuestion(questionToEdit);
                        if (success) {
                            Toast.makeText(ManageQuestionsActivity.this, "Question updated!", Toast.LENGTH_SHORT).show();
                            loadQuestions();
                        } else {
                            Toast.makeText(ManageQuestionsActivity.this, "Failed to update question.", Toast.LENGTH_SHORT).show();
                        }

                    } else {
                        Question q = new Question(examId, qType, qText, optA, optB, optC, optD, optE, correctOpt, correctTextAns, points, explanation);
                        long qId = dbHelper.addQuestion(q);

                        if (qId != -1) {
                            Toast.makeText(ManageQuestionsActivity.this, "Question added successfully!", Toast.LENGTH_SHORT).show();
                            loadQuestions();
                        } else {
                            Toast.makeText(ManageQuestionsActivity.this, "Failed to add question.", Toast.LENGTH_SHORT).show();
                        }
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

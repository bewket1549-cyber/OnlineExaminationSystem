package com.example.onlineexaminationsystem;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.card.MaterialCardView;
import com.example.onlineexaminationsystem.R;
import com.example.onlineexaminationsystem.adapter.ManageQuestionAdapter;
import com.example.onlineexaminationsystem.database.DatabaseHelper;
import com.example.onlineexaminationsystem.databinding.ActivityManageQuestionsBinding;
import com.example.onlineexaminationsystem.databinding.DialogAddQuestionBinding;
import com.example.onlineexaminationsystem.model.Exam;
import com.example.onlineexaminationsystem.model.Question;
import com.example.onlineexaminationsystem.utils.MatchingQuestionUtils;

import java.util.ArrayList;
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
        if (exam == null) {
            Toast.makeText(this, "This exam could not be found.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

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
        double totalPoints = 0;
        for (Question question : questions) {
            totalPoints += MatchingQuestionUtils.getTotalPoints(question);
        }
        binding.tvExamTotalMarks.setText("Total marks: " + MatchingQuestionUtils.formatPoints(totalPoints));
        binding.tvEmptyQuestions.setVisibility(questions.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void showQuestionDialog(Question questionToEdit) {
        DialogAddQuestionBinding dialogBinding = DialogAddQuestionBinding.inflate(LayoutInflater.from(this));
        boolean isEditMode = (questionToEdit != null);
        List<MatchingPairRow> matchingRows = new ArrayList<>();
        List<MatchingChoiceRow> matchingChoiceRows = new ArrayList<>();

        configureMatchingColumns(dialogBinding);
        setupMatchingBuilder(dialogBinding, matchingRows, matchingChoiceRows);

        // Dynamic view toggles
        dialogBinding.rgQuestionType.setOnCheckedChangeListener((group, checkedId) -> {
            dialogBinding.tilPoints.setHint(checkedId == R.id.rbTypeMatching
                    ? "Points per matching item" : "Points");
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
                dialogBinding.tilAddQText.setVisibility(View.GONE);
                dialogBinding.layoutMcqOptions.setVisibility(View.GONE);
                dialogBinding.layoutTrueFalse.setVisibility(View.GONE);
                dialogBinding.layoutMatching.setVisibility(View.VISIBLE);
                dialogBinding.layoutTextAnswers.setVisibility(View.GONE);
                if (!isEditMode && matchingRows.isEmpty()) {
                    addMatchingPairRow(dialogBinding, matchingRows, "", "");
                    addMatchingPairRow(dialogBinding, matchingRows, "", "");
                    addMatchingChoiceRow(dialogBinding, matchingChoiceRows, matchingRows, "");
                    addMatchingChoiceRow(dialogBinding, matchingChoiceRows, matchingRows, "");
                }
            } else {
                dialogBinding.tilAddQText.setVisibility(View.VISIBLE);
                dialogBinding.tilAddQText.setHint(R.string.question_hint);
                dialogBinding.layoutMcqOptions.setVisibility(View.GONE);
                dialogBinding.layoutTrueFalse.setVisibility(View.GONE);
                dialogBinding.layoutMatching.setVisibility(View.GONE);
                dialogBinding.layoutTextAnswers.setVisibility(View.VISIBLE);
                dialogBinding.tilTextAnswer.setHint(checkedId == R.id.rbTypeWorkout
                        ? "Model answer (optional)" : "Correct answer (required)");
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
                List<String> leftItems = MatchingQuestionUtils.parseItems(questionToEdit.getOptionA());
                List<String> rightItems = MatchingQuestionUtils.parseItems(questionToEdit.getOptionB());
                List<String> selectedLabels = MatchingQuestionUtils.getSelectedChoiceLabels(
                    questionToEdit.getCorrectTextAnswer(), rightItems, leftItems.size());
                for (String choice : rightItems) {
                    addMatchingChoiceRow(dialogBinding, matchingChoiceRows, matchingRows, choice);
                }
                for (int i = 0; i < leftItems.size(); i++) {
                String answer = i < selectedLabels.size() ? selectedLabels.get(i) : "";
                addMatchingPairRow(dialogBinding, matchingRows, leftItems.get(i), answer);
                }

            } else {
                if (questionToEdit.isBlank()) dialogBinding.rbTypeBlank.setChecked(true);
                else dialogBinding.rbTypeWorkout.setChecked(true);
                dialogBinding.etCorrectTextAnswer.setText(questionToEdit.getCorrectTextAnswer());
            }
        }

        AlertDialog questionDialog = new AlertDialog.Builder(this)
                .setTitle(isEditMode ? "Edit Question" : "Create Question")
                .setView(dialogBinding.getRoot())
                .setPositiveButton(isEditMode ? "Save question" : "Add question", null)
                .setNegativeButton("Cancel", null)
                .create();
        questionDialog.setOnShowListener(dialog -> questionDialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> {
                    if (saveQuestion(dialogBinding, matchingRows, matchingChoiceRows, questionToEdit, isEditMode)) {
                        questionDialog.dismiss();
                    }
                }));
        questionDialog.show();
    }

    private boolean saveQuestion(DialogAddQuestionBinding form, List<MatchingPairRow> matchingRows,
                                 List<MatchingChoiceRow> matchingChoiceRows,
                                 Question questionToEdit, boolean isEditMode) {
        String qText = form.etAddQText.getText() != null ? form.etAddQText.getText().toString().trim() : "";
        String pointsText = form.etPoints.getText() != null ? form.etPoints.getText().toString().trim() : "";
        double points;
        try {
            points = TextUtils.isEmpty(pointsText) ? 2 : Double.parseDouble(pointsText);
        } catch (NumberFormatException e) {
            form.tilPoints.setError("Enter a number greater than 0 and no more than 100");
            return false;
        }
        if (Double.isNaN(points) || Double.isInfinite(points) || points <= 0 || points > 100) {
            form.tilPoints.setError("Enter a number greater than 0 and no more than 100");
            return false;
        }

        form.tilPoints.setError(null);
        String explanation = form.etExplanation.getText() != null ? form.etExplanation.getText().toString().trim() : "";

        int selectedTypeId = form.rgQuestionType.getCheckedRadioButtonId();
        if (selectedTypeId == -1) {
            Toast.makeText(this, "Choose a question type.", Toast.LENGTH_SHORT).show();
            return false;
        }
        String qType = Question.TYPE_MCQ;
        String optA = "", optB = "", optC = "", optD = "", optE = "";
        int correctOpt = 0;
        String correctTextAns = "";

        if (selectedTypeId == R.id.rbTypeMCQ) {
            optA = form.etOptA.getText() != null ? form.etOptA.getText().toString().trim() : "";
            optB = form.etOptB.getText() != null ? form.etOptB.getText().toString().trim() : "";
            optC = form.etOptC.getText() != null ? form.etOptC.getText().toString().trim() : "";
            optD = form.etOptD.getText() != null ? form.etOptD.getText().toString().trim() : "";
            optE = form.etOptE.getText() != null ? form.etOptE.getText().toString().trim() : "";
            if (TextUtils.isEmpty(qText) || TextUtils.isEmpty(optA) || TextUtils.isEmpty(optB) ||
                    TextUtils.isEmpty(optC) || TextUtils.isEmpty(optD)) {
                Toast.makeText(this, "Add a question and fill in choices A-D.", Toast.LENGTH_SHORT).show();
                return false;
            }
            int selectedRbId = form.rgCorrectOpt.getCheckedRadioButtonId();
            if (selectedRbId == R.id.rbOptB) correctOpt = 1;
            else if (selectedRbId == R.id.rbOptC) correctOpt = 2;
            else if (selectedRbId == R.id.rbOptD) correctOpt = 3;
            else if (selectedRbId == R.id.rbOptE && !TextUtils.isEmpty(optE)) correctOpt = 4;
        } else if (selectedTypeId == R.id.rbTypeTrueFalse) {
            qType = Question.TYPE_TRUE_FALSE;
            optA = "True";
            optB = "False";
            if (TextUtils.isEmpty(qText)) {
                Toast.makeText(this, "Add a question statement.", Toast.LENGTH_SHORT).show();
                return false;
            }
            correctOpt = form.rgTrueFalse.getCheckedRadioButtonId() == R.id.rbTrue ? 0 : 1;
        } else if (selectedTypeId == R.id.rbTypeMatching) {
            qType = Question.TYPE_MATCHING;
            qText = "";
            List<String> leftItems = getMatchingLeftItems(matchingRows);
            List<String> rightItems = getMatchingChoiceItems(matchingChoiceRows);
            if (leftItems.size() < 2 || rightItems.size() < 2) {
                form.tilMatchingChoices.setError("Add at least two items and two choices.");
                return false;
            }
            if (new java.util.HashSet<>(rightItems).size() != rightItems.size()) {
                form.tilMatchingChoices.setError("Each choice must be unique.");
                return false;
            }
            form.tilMatchingChoices.setError(null);
            StringBuilder answerKey = new StringBuilder();
            for (int i = 0; i < matchingRows.size(); i++) {
                String labels = matchingRows.get(i).answerInput.getText() == null
                        ? "" : matchingRows.get(i).answerInput.getText().toString().trim();
                List<Integer> selectedChoices = MatchingQuestionUtils.parseChoiceIndices(labels, rightItems);
                if (selectedChoices.isEmpty()) {
                    matchingRows.get(i).answerLayout.setError("Enter one or more valid choice letters.");
                    return false;
                }
                matchingRows.get(i).answerLayout.setError(null);
                if (i > 0) answerKey.append(';');
                answerKey.append(i + 1).append('=');
                for (int choiceIndex = 0; choiceIndex < selectedChoices.size(); choiceIndex++) {
                    if (choiceIndex > 0) answerKey.append('+');
                    answerKey.append(selectedChoices.get(choiceIndex));
                }
            }
            optA = MatchingQuestionUtils.formatItems(leftItems);
            optB = MatchingQuestionUtils.formatItems(rightItems);
            correctTextAns = answerKey.toString();
        } else if (selectedTypeId == R.id.rbTypeBlank || selectedTypeId == R.id.rbTypeWorkout) {
            qType = selectedTypeId == R.id.rbTypeBlank ? Question.TYPE_BLANK : Question.TYPE_WORKOUT;
            if (TextUtils.isEmpty(qText)) {
                Toast.makeText(this, "Add a question statement.", Toast.LENGTH_SHORT).show();
                return false;
            }
            correctTextAns = form.etCorrectTextAnswer.getText() != null
                    ? form.etCorrectTextAnswer.getText().toString().trim() : "";
            if (Question.TYPE_BLANK.equals(qType) && TextUtils.isEmpty(correctTextAns)) {
                form.tilTextAnswer.setError("Add the correct answer or model solution.");
                return false;
            }
            form.tilTextAnswer.setError(null);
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
            if (!dbHelper.updateQuestion(questionToEdit)) {
                Toast.makeText(this, "Could not save this question. Please try again.", Toast.LENGTH_SHORT).show();
                return false;
            }
            Toast.makeText(this, "Question updated.", Toast.LENGTH_SHORT).show();
        } else {
            Question question = new Question(examId, qType, qText, optA, optB, optC, optD, optE,
                    correctOpt, correctTextAns, points, explanation);
            if (dbHelper.addQuestion(question) == -1) {
                Toast.makeText(this, "Could not add this question. Please try again.", Toast.LENGTH_SHORT).show();
                return false;
            }
            Toast.makeText(this, "Question added.", Toast.LENGTH_SHORT).show();
        }
        loadQuestions();
        return true;
    }

    private void setupMatchingBuilder(DialogAddQuestionBinding dialogBinding, List<MatchingPairRow> rows,
                                      List<MatchingChoiceRow> choiceRows) {
        dialogBinding.btnAddMatchingPair.setOnClickListener(v -> {
            if (rows.size() >= 10) {
                Toast.makeText(this, "A matching question can contain up to 10 numbered items.", Toast.LENGTH_SHORT).show();
                return;
            }
            addMatchingPairRow(dialogBinding, rows, "", "");
        });
        dialogBinding.btnAddMatchingChoice.setOnClickListener(v -> {
            if (choiceRows.size() >= 26) {
                Toast.makeText(this, "A matching question can contain up to 26 lettered choices.", Toast.LENGTH_SHORT).show();
                return;
            }
            addMatchingChoiceRow(dialogBinding, choiceRows, rows, "");
        });
    }

    private void configureMatchingColumns(DialogAddQuestionBinding dialogBinding) {
        boolean horizontal = getResources().getConfiguration().screenWidthDp >= 840;
        LinearLayout columns = dialogBinding.matchingColumnsContainer;
        columns.setOrientation(horizontal ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
        LinearLayout.LayoutParams columnParams = new LinearLayout.LayoutParams(
                horizontal ? 0 : ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, horizontal ? 1f : 0f);
        dialogBinding.matchingColumnB.setLayoutParams(new LinearLayout.LayoutParams(columnParams));
        dialogBinding.matchingColumnA.setLayoutParams(new LinearLayout.LayoutParams(columnParams));
        dialogBinding.matchingColumnB.setPadding(0, 0, horizontal ? dp(8) : 0, 0);
        dialogBinding.matchingColumnA.setPadding(horizontal ? dp(8) : 0, horizontal ? 0 : dp(14), 0, 0);
        columns.removeAllViews();
        if (horizontal) {
            columns.addView(dialogBinding.matchingColumnA);
            columns.addView(dialogBinding.matchingColumnB);
        } else {
            columns.addView(dialogBinding.matchingColumnB);
            columns.addView(dialogBinding.matchingColumnA);
        }
    }

    private void addMatchingPairRow(DialogAddQuestionBinding dialogBinding, List<MatchingPairRow> rows,
                                    String itemText, String correctLetters) {
        int rowNumber = rows.size() + 1;
        LinearLayout rowLayout = new LinearLayout(this);
        rowLayout.setGravity(android.view.Gravity.CENTER_VERTICAL);
        rowLayout.setOrientation(LinearLayout.HORIZONTAL);
        rowLayout.setPadding(dp(8), dp(4), dp(8), dp(4));

        TextView number = new TextView(this);
        number.setText(String.valueOf(rowNumber));
        number.setTextColor(ContextCompat.getColor(this, R.color.primary));
        number.setTextSize(15);
        number.setTypeface(null, android.graphics.Typeface.BOLD);
        LinearLayout.LayoutParams numberParams = new LinearLayout.LayoutParams(dp(28), ViewGroup.LayoutParams.WRAP_CONTENT);
        rowLayout.addView(number, numberParams);

        com.google.android.material.textfield.TextInputLayout inputLayout =
                new com.google.android.material.textfield.TextInputLayout(this);
        inputLayout.setBoxBackgroundMode(com.google.android.material.textfield.TextInputLayout.BOX_BACKGROUND_OUTLINE);
        inputLayout.setHint("Item to match");
        inputLayout.setBoxCornerRadii(dp(10), dp(10), dp(10), dp(10));
        EditText itemInput = new EditText(this);
        itemInput.setSingleLine(true);
        itemInput.setText(itemText);
        inputLayout.addView(itemInput, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams inputParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        inputParams.setMarginEnd(dp(8));
        rowLayout.addView(inputLayout, inputParams);

        com.google.android.material.textfield.TextInputLayout answerLayout =
                new com.google.android.material.textfield.TextInputLayout(this);
        answerLayout.setBoxBackgroundMode(com.google.android.material.textfield.TextInputLayout.BOX_BACKGROUND_OUTLINE);
        answerLayout.setHint(R.string.matching_correct_letters);
        answerLayout.setBoxCornerRadii(dp(10), dp(10), dp(10), dp(10));
        EditText answerInput = new EditText(this);
        answerInput.setSingleLine(true);
        answerInput.setInputType(android.text.InputType.TYPE_CLASS_TEXT |
                android.text.InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS);
        answerInput.setText(correctLetters);
        answerLayout.addView(answerInput, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        MatchingPairRow row = new MatchingPairRow(itemInput, answerInput, answerLayout, number);
        rows.add(row);
        LinearLayout.LayoutParams answerParams = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        answerParams.setMarginEnd(dp(6));
        rowLayout.addView(answerLayout, answerParams);
        com.google.android.material.button.MaterialButton removeButton =
                new com.google.android.material.button.MaterialButton(this);
        removeButton.setText(R.string.matching_remove);
        removeButton.setTextSize(11);
        removeButton.setTextColor(ContextCompat.getColor(this, R.color.fail_red));
        removeButton.setMinimumWidth(0);
        removeButton.setMinHeight(dp(34));
        removeButton.setInsetTop(0);
        removeButton.setInsetBottom(0);
        removeButton.setPadding(dp(6), 0, dp(6), 0);
        rowLayout.addView(removeButton, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(34)));
        MaterialCardView pairCard = new MaterialCardView(this);
        row.card = pairCard;
        pairCard.setRadius(dp(12));
        pairCard.setCardElevation(dp(1));
        pairCard.setStrokeWidth(dp(1));
        pairCard.setStrokeColor(ContextCompat.getColor(this, R.color.divider));
        pairCard.setCardBackgroundColor(ContextCompat.getColor(this, R.color.surface_white));
        pairCard.addView(rowLayout);
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardParams.setMargins(0, dp(3), 0, dp(3));
        dialogBinding.matchingPairsContainer.addView(pairCard, cardParams);
        removeButton.setOnClickListener(v -> {
            if (rows.size() <= 2) {
                Toast.makeText(this, "Keep at least two numbered items.", Toast.LENGTH_SHORT).show();
                return;
            }
            rows.remove(row);
            dialogBinding.matchingPairsContainer.removeView(row.card);
            for (int i = 0; i < rows.size(); i++) {
                rows.get(i).numberView.setText(String.valueOf(i + 1));
            }
        });
    }

    private List<String> getMatchingLeftItems(List<MatchingPairRow> rows) {
        List<String> items = new ArrayList<>();
        for (MatchingPairRow row : rows) {
            String item = row.itemInput.getText() != null ? row.itemInput.getText().toString().trim() : "";
            if (item.isEmpty()) return new ArrayList<>();
            items.add(item);
        }
        return items;
    }

    private void addMatchingChoiceRow(DialogAddQuestionBinding dialogBinding, List<MatchingChoiceRow> rows,
                                      List<MatchingPairRow> matchingRows, String choiceText) {
        int index = rows.size();
        LinearLayout row = new LinearLayout(this);
        row.setGravity(android.view.Gravity.CENTER_VERTICAL);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, dp(2), 0, dp(2));

        TextView letter = new TextView(this);
        letter.setText(String.valueOf((char) ('A' + index)));
        letter.setTextColor(ContextCompat.getColor(this, R.color.primary));
        letter.setTypeface(null, android.graphics.Typeface.BOLD);
        letter.setTextSize(15);
        row.addView(letter, new LinearLayout.LayoutParams(dp(32), ViewGroup.LayoutParams.WRAP_CONTENT));

        com.google.android.material.textfield.TextInputLayout inputLayout =
                new com.google.android.material.textfield.TextInputLayout(this);
        inputLayout.setBoxBackgroundMode(com.google.android.material.textfield.TextInputLayout.BOX_BACKGROUND_OUTLINE);
        inputLayout.setHint(getString(R.string.matching_choice_label, String.valueOf((char) ('A' + index))));
        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setText(choiceText);
        inputLayout.addView(input, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        row.addView(inputLayout, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        com.google.android.material.button.MaterialButton remove =
                new com.google.android.material.button.MaterialButton(this);
        remove.setText(R.string.matching_remove);
        remove.setTextSize(11);
        remove.setTextColor(ContextCompat.getColor(this, R.color.fail_red));
        remove.setMinimumWidth(0);
        remove.setMinHeight(dp(34));
        remove.setInsetTop(0);
        remove.setInsetBottom(0);
        remove.setPadding(dp(6), 0, dp(6), 0);
        row.addView(remove, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(34)));

        MatchingChoiceRow choiceRow = new MatchingChoiceRow(input, letter, inputLayout, row);
        rows.add(choiceRow);
        dialogBinding.matchingChoicesContainer.addView(row);
        remove.setOnClickListener(v -> {
            if (rows.size() <= 2) {
                Toast.makeText(this, "Keep at least two lettered choices.", Toast.LENGTH_SHORT).show();
                return;
            }
            List<String> previousChoices = new ArrayList<>();
            for (MatchingChoiceRow existing : rows) {
                previousChoices.add(existing.input.getText() == null
                        ? "" : existing.input.getText().toString().trim());
            }
            int removedIndex = rows.indexOf(choiceRow) + 1;
            List<List<Integer>> previousAnswers = new ArrayList<>();
            for (MatchingPairRow pair : matchingRows) {
                String answer = pair.answerInput.getText() == null
                        ? "" : pair.answerInput.getText().toString();
                previousAnswers.add(MatchingQuestionUtils.parseChoiceIndices(answer, previousChoices));
            }
            rows.remove(choiceRow);
            dialogBinding.matchingChoicesContainer.removeView(row);
            for (int i = 0; i < rows.size(); i++) {
                rows.get(i).letterView.setText(String.valueOf((char) ('A' + i)));
                rows.get(i).inputLayout.setHint(getString(
                        R.string.matching_choice_label, String.valueOf((char) ('A' + i))));
            }
            for (int i = 0; i < matchingRows.size(); i++) {
                List<String> remappedLabels = new ArrayList<>();
                for (int choiceIndex : previousAnswers.get(i)) {
                    if (choiceIndex == removedIndex) continue;
                    int remappedIndex = choiceIndex > removedIndex ? choiceIndex - 1 : choiceIndex;
                    remappedLabels.add(String.valueOf((char) ('A' + remappedIndex - 1)));
                }
                matchingRows.get(i).answerInput.setText(android.text.TextUtils.join(", ", remappedLabels));
            }
        });
    }

    private List<String> getMatchingChoiceItems(List<MatchingChoiceRow> rows) {
        List<String> choices = new ArrayList<>();
        for (MatchingChoiceRow row : rows) {
            String choice = row.input.getText() == null ? "" : row.input.getText().toString().trim();
            if (choice.isEmpty()) return new ArrayList<>();
            choices.add(choice);
        }
        return choices;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private static class MatchingPairRow {
        final EditText itemInput;
        final EditText answerInput;
        final com.google.android.material.textfield.TextInputLayout answerLayout;
        final TextView numberView;
        View card;

        MatchingPairRow(EditText itemInput, EditText answerInput,
                        com.google.android.material.textfield.TextInputLayout answerLayout, TextView numberView) {
            this.itemInput = itemInput;
            this.answerInput = answerInput;
            this.answerLayout = answerLayout;
            this.numberView = numberView;
        }
    }

    private static class MatchingChoiceRow {
        final EditText input;
        final TextView letterView;
        final com.google.android.material.textfield.TextInputLayout inputLayout;
        final View row;

        MatchingChoiceRow(EditText input, TextView letterView,
                          com.google.android.material.textfield.TextInputLayout inputLayout, View row) {
            this.input = input;
            this.letterView = letterView;
            this.inputLayout = inputLayout;
            this.row = row;
        }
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

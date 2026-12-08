package com.example.onlineexaminationsystem;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.onlineexaminationsystem.adapter.QuestionReviewAdapter;
import com.example.onlineexaminationsystem.database.DatabaseHelper;
import com.example.onlineexaminationsystem.databinding.ActivityQuestionReviewBinding;
import com.example.onlineexaminationsystem.model.ExamResult;
import com.example.onlineexaminationsystem.model.Question;
import com.example.onlineexaminationsystem.model.User;
import com.example.onlineexaminationsystem.utils.ExamDataHolder;
import com.example.onlineexaminationsystem.utils.SessionManager;
import com.example.onlineexaminationsystem.utils.MatchingQuestionUtils;

import java.util.List;

public class QuestionReviewActivity extends AppCompatActivity {

    private ActivityQuestionReviewBinding binding;
    private QuestionReviewAdapter adapter;
    private ExamResult result;
    private DatabaseHelper dbHelper;
    private boolean gradingEnabled;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityQuestionReviewBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.toolbarReview.setNavigationIcon(android.R.drawable.ic_menu_revert);
        binding.toolbarReview.setNavigationOnClickListener(v -> finish());

        adapter = new QuestionReviewAdapter();
        binding.rvQuestionReview.setLayoutManager(new LinearLayoutManager(this));
        binding.rvQuestionReview.setAdapter(adapter);

        List<Question> questionList = ExamDataHolder.getInstance().getQuestions();
        result = ExamDataHolder.getInstance().getCurrentResult();
        dbHelper = new DatabaseHelper(this);
        User reviewer = new SessionManager(this).getUserDetails(dbHelper);
        gradingEnabled = reviewer != null && (reviewer.isAdmin() || reviewer.isTeacher());
        adapter.setGradingEnabled(gradingEnabled);
        if (questionList != null) {
            initializeEarnedMarks(questionList);
            adapter.setQuestions(questionList);
        }
        binding.btnSaveMarks.setVisibility(gradingEnabled && result != null ? android.view.View.VISIBLE : android.view.View.GONE);
        binding.btnSaveMarks.setOnClickListener(v -> saveMarks(questionList));
    }

    private void initializeEarnedMarks(List<Question> questions) {
        String[] stored = result != null && result.getEarnedMarks() != null
                ? result.getEarnedMarks().split(";", -1) : new String[0];
        for (int i = 0; i < questions.size(); i++) {
            Question question = questions.get(i);
            if (i < stored.length) {
                try {
                    question.setEarnedPoints(Double.parseDouble(stored[i]));
                    continue;
                } catch (NumberFormatException ignored) {
                    question.setEarnedPoints(-1);
                }
            }
            if (question.isMCQ() || question.isTrueFalse()) {
                question.setEarnedPoints(question.getSelectedOption() == question.getCorrectOption()
                        ? question.getPoints() : 0);
            } else if (question.isMatching()) {
                List<String> choices = MatchingQuestionUtils.parseItems(question.getOptionB());
                int pairCount = MatchingQuestionUtils.parseItems(question.getOptionA()).size();
                int correct = MatchingQuestionUtils.getCorrectPairCount(
                        question.getUserTextAnswer(), question.getCorrectTextAnswer(), choices);
                question.setEarnedPoints(pairCount == 0 ? 0
                        : question.getPoints() * ((double) correct / pairCount));
            } else {
                String answer = question.getUserTextAnswer() == null ? "" : question.getUserTextAnswer().trim();
                String model = question.getCorrectTextAnswer() == null ? "" : question.getCorrectTextAnswer().trim();
                question.setEarnedPoints(!answer.isEmpty() && !model.isEmpty() && answer.equalsIgnoreCase(model)
                        ? question.getPoints() : 0);
            }
        }
    }

    private void saveMarks(List<Question> questions) {
        if (questions == null || result == null) return;
        double awarded = 0;
        int possible = 0;
        int correct = 0;
        StringBuilder marks = new StringBuilder();
        for (int i = 0; i < questions.size(); i++) {
            Question question = questions.get(i);
            double points = question.getEarnedPoints();
            if (points < 0 || points > question.getPoints()) {
                Toast.makeText(this, "Enter valid marks for every written response.", Toast.LENGTH_SHORT).show();
                return;
            }
            awarded += points;
            possible += question.getPoints();
            if (points >= question.getPoints()) correct++;
            if (i > 0) marks.append(';');
            marks.append(points);
        }
        double score = possible == 0 ? 0 : awarded * 100.0 / possible;
        result.setScore(score);
        result.setCorrectCount(correct);
        result.setWrongCount(questions.size() - correct);
        result.setPassed(result.getPassMarkPercent() > 0 && score >= result.getPassMarkPercent());
        result.setEarnedMarks(marks.toString());
        if (dbHelper.updateExamResultGrade(result)) {
            adapter.notifyDataSetChanged();
            Toast.makeText(this, "Marks saved and score updated.", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Could not save the updated marks.", Toast.LENGTH_LONG).show();
        }
    }
}

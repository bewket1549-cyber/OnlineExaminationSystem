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

import org.json.JSONArray;
import org.json.JSONException;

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
            refreshResultGrade(questionList);
            initializeTeacherComments(questionList);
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
            if (question.isMatching()) {
                List<String> choices = MatchingQuestionUtils.parseItems(question.getOptionB());
                int correct = MatchingQuestionUtils.getCorrectPairCount(
                        question.getUserTextAnswer(), question.getCorrectTextAnswer(), choices);
                question.setEarnedPoints(question.getPoints() * correct);
                continue;
            }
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
            } else {
                String answer = question.getUserTextAnswer() == null ? "" : question.getUserTextAnswer().trim();
                String model = question.getCorrectTextAnswer() == null ? "" : question.getCorrectTextAnswer().trim();
                question.setEarnedPoints(!answer.isEmpty() && !model.isEmpty() && answer.equalsIgnoreCase(model)
                        ? question.getPoints() : 0);
            }
        }
    }

    private void refreshResultGrade(List<Question> questions) {
        if (result == null || questions.isEmpty()) return;

        double awarded = 0;
        double possible = 0;
        StringBuilder marks = new StringBuilder();
        for (int i = 0; i < questions.size(); i++) {
            Question question = questions.get(i);
            double earned = question.getEarnedPoints();
            double questionTotal = MatchingQuestionUtils.getTotalPoints(question);
            if (earned < 0 || earned > questionTotal) return;
            awarded += earned;
            possible += questionTotal;
            if (i > 0) marks.append(';');
            marks.append(earned);
        }
        if (possible <= 0) return;

        double score = awarded * 100.0 / possible;
        boolean passed = result.getPassMarkPercent() > 0 && score >= result.getPassMarkPercent();
        String earnedMarks = marks.toString();
        boolean changed = Math.abs(result.getScore() - score) > 0.0001
                || Math.abs(result.getCorrectCount() - awarded) > 0.0001
                || Math.abs(result.getWrongCount() - (possible - awarded)) > 0.0001
                || !earnedMarks.equals(result.getEarnedMarks())
                || result.isPassed() != passed;
        if (!changed) return;

        result.setScore(score);
        result.setCorrectCount(awarded);
        result.setWrongCount(Math.max(0, possible - awarded));
        result.setPassed(passed);
        result.setEarnedMarks(earnedMarks);
        if (result.getId() > 0 && !dbHelper.updateExamResultGrade(result)) {
            Toast.makeText(this, "Corrected marks could not be saved.", Toast.LENGTH_LONG).show();
        }
    }

    private void initializeTeacherComments(List<Question> questions) {
        if (result == null || result.getTeacherComments() == null ||
                result.getTeacherComments().trim().isEmpty()) return;
        try {
            JSONArray comments = new JSONArray(result.getTeacherComments());
            for (int i = 0; i < questions.size() && i < comments.length(); i++) {
                questions.get(i).setTeacherComment(comments.optString(i, ""));
            }
        } catch (JSONException e) {
            Toast.makeText(this, "Saved teacher comments could not be loaded.", Toast.LENGTH_LONG).show();
        }
    }

    private void saveMarks(List<Question> questions) {
        if (questions == null || result == null) return;
        double awarded = 0;
        double possible = 0;
        StringBuilder marks = new StringBuilder();
        JSONArray comments = new JSONArray();
        for (int i = 0; i < questions.size(); i++) {
            Question question = questions.get(i);
            double points = question.getEarnedPoints();
            double questionTotal = MatchingQuestionUtils.getTotalPoints(question);
            if (points < 0 || points > questionTotal) {
                Toast.makeText(this, "Enter valid marks for every written response.", Toast.LENGTH_SHORT).show();
                return;
            }
            awarded += points;
            possible += questionTotal;
            if (i > 0) marks.append(';');
            marks.append(points);
            comments.put(question.getTeacherComment() == null ? "" : question.getTeacherComment());
        }
        double score = possible == 0 ? 0 : awarded * 100.0 / possible;
        result.setScore(score);
        result.setCorrectCount(awarded);
        result.setWrongCount(Math.max(0, possible - awarded));
        result.setPassed(result.getPassMarkPercent() > 0 && score >= result.getPassMarkPercent());
        result.setEarnedMarks(marks.toString());
        result.setTeacherComments(comments.toString());
        if (dbHelper.updateExamResultGrade(result)) {
            adapter.notifyDataSetChanged();
            Toast.makeText(this, "Marks saved and score updated.", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Could not save the updated marks.", Toast.LENGTH_LONG).show();
        }
    }
}

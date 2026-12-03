package com.example.onlineexaminationsystem;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.onlineexaminationsystem.adapter.ExamResultAdapter;
import com.example.onlineexaminationsystem.database.DatabaseHelper;
import com.example.onlineexaminationsystem.databinding.ActivityStudentResultsBinding;
import com.example.onlineexaminationsystem.model.ExamResult;
import com.example.onlineexaminationsystem.model.Question;
import com.example.onlineexaminationsystem.utils.ExamDataHolder;

import java.util.List;

public class StudentResultsActivity extends AppCompatActivity {

    private ActivityStudentResultsBinding binding;
    private DatabaseHelper dbHelper;
    private ExamResultAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityStudentResultsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dbHelper = new DatabaseHelper(this);

        binding.toolbarStudentResults.setNavigationIcon(android.R.drawable.ic_menu_revert);
        binding.toolbarStudentResults.setNavigationOnClickListener(v -> finish());

        adapter = new ExamResultAdapter(true, new ExamResultAdapter.OnResultClickListener() {
            @Override
            public void onResultClick(ExamResult result) {
                openStudentQuestionReview(result);
            }
        });

        binding.rvAllStudentResults.setLayoutManager(new LinearLayoutManager(this));
        binding.rvAllStudentResults.setAdapter(adapter);

        loadAllResults();
    }

    private void loadAllResults() {
        List<ExamResult> results = dbHelper.getAllResults();
        adapter.setResults(results);
        binding.tvEmptyAllResults.setVisibility(results.isEmpty() ? View.VISIBLE : View.GONE);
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

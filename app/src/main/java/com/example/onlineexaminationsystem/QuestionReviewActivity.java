package com.example.onlineexaminationsystem;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.onlineexaminationsystem.adapter.QuestionReviewAdapter;
import com.example.onlineexaminationsystem.databinding.ActivityQuestionReviewBinding;
import com.example.onlineexaminationsystem.model.Question;
import com.example.onlineexaminationsystem.utils.ExamDataHolder;

import java.util.List;

public class QuestionReviewActivity extends AppCompatActivity {

    private ActivityQuestionReviewBinding binding;
    private QuestionReviewAdapter adapter;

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
        if (questionList != null) {
            adapter.setQuestions(questionList);
        }
    }
}

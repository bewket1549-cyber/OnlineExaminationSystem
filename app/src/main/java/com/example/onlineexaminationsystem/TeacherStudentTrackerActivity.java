package com.example.onlineexaminationsystem;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.onlineexaminationsystem.adapter.ExamResultAdapter;
import com.example.onlineexaminationsystem.adapter.StudentTrackerAdapter;
import com.example.onlineexaminationsystem.database.DatabaseHelper;
import com.example.onlineexaminationsystem.databinding.ActivityTeacherStudentTrackerBinding;
import com.example.onlineexaminationsystem.model.ExamResult;
import com.example.onlineexaminationsystem.model.Question;
import com.example.onlineexaminationsystem.model.User;
import com.example.onlineexaminationsystem.utils.ExamDataHolder;
import com.example.onlineexaminationsystem.utils.SessionManager;
import com.google.android.material.tabs.TabLayout;

import java.util.List;

public class TeacherStudentTrackerActivity extends AppCompatActivity {

    private ActivityTeacherStudentTrackerBinding binding;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private User currentTeacher;
    private ExamResultAdapter resultAdapter;
    private StudentTrackerAdapter trackerAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityTeacherStudentTrackerBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);
        currentTeacher = sessionManager.getUserDetails(dbHelper);

        if (currentTeacher == null || !currentTeacher.isTeacher()) {
            Toast.makeText(this, "Access restricted to Teachers only.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        binding.toolbarTeacherTracker.setNavigationIcon(android.R.drawable.ic_menu_revert);
        binding.toolbarTeacherTracker.setNavigationOnClickListener(v -> finish());

        setupRecyclerViews();
        setupTabs();
        loadSubmissions();
    }

    private void setupRecyclerViews() {
        resultAdapter = new ExamResultAdapter(true, this::openStudentQuestionReview);
        binding.rvTeacherSubmissions.setLayoutManager(new LinearLayoutManager(this));
        binding.rvTeacherSubmissions.setAdapter(resultAdapter);

        trackerAdapter = new StudentTrackerAdapter(dbHelper, currentTeacher);
        binding.rvTeacherStudents.setLayoutManager(new LinearLayoutManager(this));
        binding.rvTeacherStudents.setAdapter(trackerAdapter);
    }

    private void setupTabs() {
        binding.tabTeacherTracker.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                if (tab.getPosition() == 0) {
                    binding.layoutTeacherSubmissions.setVisibility(View.VISIBLE);
                    binding.layoutTeacherStudents.setVisibility(View.GONE);
                    loadSubmissions();
                } else {
                    binding.layoutTeacherSubmissions.setVisibility(View.GONE);
                    binding.layoutTeacherStudents.setVisibility(View.VISIBLE);
                    loadEnrolledStudents();
                }
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void loadSubmissions() {
        // Strictly get submissions for teacher's courses/exams
        List<ExamResult> results = dbHelper.getResultsForTeacherStrict(currentTeacher);
        resultAdapter.setResults(results);
        binding.tvEmptyTeacherSubmissions.setVisibility(results.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void loadEnrolledStudents() {
        // Strictly get students taking teacher's courses
        List<User> students = dbHelper.getStudentsForTeacherStrict(currentTeacher);
        trackerAdapter.setStudents(students);
        binding.tvEmptyTeacherStudents.setVisibility(students.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void openStudentQuestionReview(ExamResult result) {
        List<Question> questions = dbHelper.getQuestionsForExam(result.getExamId());
        if (questions.isEmpty()) {
            Toast.makeText(this, "Questions for this test no longer exist.", Toast.LENGTH_SHORT).show();
            return;
        }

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

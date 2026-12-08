package com.example.onlineexaminationsystem;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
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
    protected void onResume() {
        super.onResume();
        User refreshedTeacher = sessionManager == null ? null : sessionManager.getUserDetails(dbHelper);
        if (refreshedTeacher == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }
        if (!refreshedTeacher.isTeacher()) {
            startActivity(new Intent(this, refreshedTeacher.isStudent()
                    ? StudentDashboardActivity.class : AdminDashboardActivity.class));
            finish();
            return;
        }
        currentTeacher = refreshedTeacher;
        if (trackerAdapter != null) trackerAdapter.setCurrentUser(currentTeacher);
        if (resultAdapter != null && trackerAdapter != null) {
            if (binding.tabTeacherTracker.getSelectedTabPosition() == 0) loadSubmissions();
            else loadEnrolledStudents();
        }
    }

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
        binding.tilTeacherStudentSearch.setVisibility(View.VISIBLE);
        binding.tilTeacherStudentSearch.setHint(R.string.search_submissions);
        binding.etTeacherStudentSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                trackerAdapter.filter(s == null ? "" : s.toString());
                resultAdapter.filter(s == null ? "" : s.toString());
                binding.tvEmptyTeacherStudents.setText(TextUtils.isEmpty(s)
                        ? getString(R.string.no_course_students)
                        : getString(R.string.no_students_match_search));
                boolean studentsTab = binding.tabTeacherTracker.getSelectedTabPosition() == 1;
                binding.tvEmptyTeacherStudents.setVisibility(studentsTab && trackerAdapter.getItemCount() == 0 ? View.VISIBLE : View.GONE);
                binding.tvEmptyTeacherSubmissions.setVisibility(!studentsTab && resultAdapter.getItemCount() == 0 ? View.VISIBLE : View.GONE);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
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
                    binding.tilTeacherStudentSearch.setVisibility(View.VISIBLE);
                    binding.tilTeacherStudentSearch.setHint(R.string.search_submissions);
                    loadSubmissions();
                } else {
                    binding.layoutTeacherSubmissions.setVisibility(View.GONE);
                    binding.layoutTeacherStudents.setVisibility(View.VISIBLE);
                    binding.tilTeacherStudentSearch.setVisibility(View.VISIBLE);
                    binding.tilTeacherStudentSearch.setHint(R.string.search_tracker_students);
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
        resultAdapter.filter(binding.etTeacherStudentSearch.getText() == null
                ? "" : binding.etTeacherStudentSearch.getText().toString());
        binding.tvEmptyTeacherSubmissions.setVisibility(resultAdapter.getItemCount() == 0 ? View.VISIBLE : View.GONE);
    }

    private void loadEnrolledStudents() {
        // Strictly get students taking teacher's courses
        List<User> students = dbHelper.getStudentsForTeacherStrict(currentTeacher);
        trackerAdapter.setStudents(students);
        trackerAdapter.filter(binding.etTeacherStudentSearch.getText() == null
                ? "" : binding.etTeacherStudentSearch.getText().toString());
        binding.tvEmptyTeacherStudents.setVisibility(trackerAdapter.getItemCount() == 0 ? View.VISIBLE : View.GONE);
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
                if (questions.get(i).isMCQ() || questions.get(i).isTrueFalse()) {
                    try {
                        questions.get(i).setSelectedOption(Integer.parseInt(answers[i].trim()));
                    } catch (NumberFormatException ignored) {
                        questions.get(i).setSelectedOption(-1);
                    }
                } else {
                    questions.get(i).setUserTextAnswer(answers[i].trim());
                }
            }
        }

        ExamDataHolder.getInstance().setCurrentResult(result);
        ExamDataHolder.getInstance().setQuestions(questions);

        startActivity(new Intent(this, QuestionReviewActivity.class));
    }
}

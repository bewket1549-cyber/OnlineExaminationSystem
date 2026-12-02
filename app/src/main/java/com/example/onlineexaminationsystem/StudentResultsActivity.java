package com.example.onlineexaminationsystem;

import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.onlineexaminationsystem.adapter.ExamResultAdapter;
import com.example.onlineexaminationsystem.database.DatabaseHelper;
import com.example.onlineexaminationsystem.databinding.ActivityStudentResultsBinding;
import com.example.onlineexaminationsystem.model.ExamResult;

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

        adapter = new ExamResultAdapter(true);
        binding.rvAllStudentResults.setLayoutManager(new LinearLayoutManager(this));
        binding.rvAllStudentResults.setAdapter(adapter);

        loadAllResults();
    }

    private void loadAllResults() {
        List<ExamResult> results = dbHelper.getAllResults();
        adapter.setResults(results);
        binding.tvEmptyAllResults.setVisibility(results.isEmpty() ? View.VISIBLE : View.GONE);
    }
}

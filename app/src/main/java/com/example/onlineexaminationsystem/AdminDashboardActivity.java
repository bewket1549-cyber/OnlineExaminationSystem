package com.example.onlineexaminationsystem;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.onlineexaminationsystem.adapter.ExamAdapter;
import com.example.onlineexaminationsystem.database.DatabaseHelper;
import com.example.onlineexaminationsystem.databinding.ActivityAdminDashboardBinding;
import com.example.onlineexaminationsystem.databinding.DialogManageCoursesBinding;
import com.example.onlineexaminationsystem.databinding.DialogManageDeptsBinding;
import com.example.onlineexaminationsystem.databinding.DialogRegisterUserBinding;
import com.example.onlineexaminationsystem.model.Course;
import com.example.onlineexaminationsystem.model.Department;
import com.example.onlineexaminationsystem.model.Exam;
import com.example.onlineexaminationsystem.model.User;
import com.example.onlineexaminationsystem.utils.SessionManager;

import java.util.List;

public class AdminDashboardActivity extends AppCompatActivity {

    private ActivityAdminDashboardBinding binding;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private User currentUser;
    private ExamAdapter examAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAdminDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);
        currentUser = sessionManager.getUserDetails();

        if (currentUser == null || currentUser.isStudent()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        binding.tvAdminWelcome.setText("Welcome, " + currentUser.getName() + " (" + currentUser.getRole() + ")");

        binding.btnAdminLogout.setOnClickListener(v -> confirmLogout());
        binding.btnAdminSettings.setOnClickListener(v -> startActivity(new Intent(this, SettingsActivity.class)));

        binding.cardStudentResults.setOnClickListener(v -> {
            startActivity(new Intent(AdminDashboardActivity.this, StudentResultsActivity.class));
        });

        if (currentUser.isAdmin()) {
            // Admin removes Create Exam card (Requirement 2)
            binding.cardCreateExam.setVisibility(View.GONE);

            binding.cardRegisterUser.setVisibility(View.VISIBLE);
            binding.cardManageDepts.setVisibility(View.VISIBLE);
            binding.cardManageCourses.setVisibility(View.VISIBLE);

            binding.cardRegisterUser.setOnClickListener(v -> showRegisterUserDialog());
            binding.cardManageDepts.setOnClickListener(v -> showManageDeptsDialog());
            binding.cardManageCourses.setOnClickListener(v -> showManageCoursesDialog());

        } else {
            // Teacher View
            binding.cardCreateExam.setVisibility(View.VISIBLE);
            binding.cardCreateExam.setOnClickListener(v -> {
                startActivity(new Intent(AdminDashboardActivity.this, CreateExamActivity.class));
            });

            binding.cardRegisterUser.setVisibility(View.GONE);
            binding.cardManageDepts.setVisibility(View.GONE);
            binding.cardManageCourses.setVisibility(View.GONE);
        }

        setupRecyclerView();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadExams();
    }

    private void setupRecyclerView() {
        examAdapter = new ExamAdapter(new ExamAdapter.OnExamClickListener() {
            @Override
            public void onExamClick(Exam exam) {
                Intent intent = new Intent(AdminDashboardActivity.this, ManageQuestionsActivity.class);
                intent.putExtra("EXAM_ID", exam.getId());
                startActivity(intent);
            }

            @Override
            public void onEditClick(Exam exam) {
                Intent intent = new Intent(AdminDashboardActivity.this, CreateExamActivity.class);
                intent.putExtra("EDIT_EXAM_ID", exam.getId());
                startActivity(intent);
            }

            @Override
            public void onDeleteClick(Exam exam) {
                confirmDeleteExam(exam);
            }
        }, true, dbHelper, currentUser);

        binding.rvAdminExams.setLayoutManager(new LinearLayoutManager(this));
        binding.rvAdminExams.setAdapter(examAdapter);
    }

    private void loadExams() {
        List<Exam> exams;
        if (currentUser != null && currentUser.isAdmin()) {
            exams = dbHelper.getAllExams();
        } else if (currentUser != null) {
            exams = dbHelper.getExamsForTeacher(currentUser.getId(), currentUser.getDepartment(), currentUser.getCourse());
        } else {
            exams = dbHelper.getAllExams();
        }
        examAdapter.setExams(exams);
        binding.tvAdminEmptyExams.setVisibility(exams.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void showRegisterUserDialog() {
        DialogRegisterUserBinding dialogBinding = DialogRegisterUserBinding.inflate(LayoutInflater.from(this));

        List<Department> depts = dbHelper.getAllDepartments();
        ArrayAdapter<Department> deptAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, depts);
        deptAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        dialogBinding.spinnerRegDept.setAdapter(deptAdapter);

        List<Course> courses = dbHelper.getAllCourses();
        ArrayAdapter<Course> courseAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, courses);
        courseAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        dialogBinding.spinnerRegCourse.setAdapter(courseAdapter);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Register User (Admin)")
                .setView(dialogBinding.getRoot())
                .setPositiveButton("Register", null)
                .setNegativeButton("Cancel", null)
                .create();

        dialog.show();

        Button regBtn = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        if (regBtn != null) {
            regBtn.setOnClickListener(v -> {
                String userCode = dialogBinding.etAdminRegCode.getText() != null ? dialogBinding.etAdminRegCode.getText().toString().trim() : "";
                String name = dialogBinding.etAdminRegName.getText() != null ? dialogBinding.etAdminRegName.getText().toString().trim() : "";
                String email = dialogBinding.etAdminRegEmail.getText() != null ? dialogBinding.etAdminRegEmail.getText().toString().trim() : "";

                if (TextUtils.isEmpty(userCode) || TextUtils.isEmpty(name) || TextUtils.isEmpty(email)) {
                    Toast.makeText(AdminDashboardActivity.this, "User ID, Name, and Email are required.", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (dbHelper.checkUserExists(email)) {
                    Toast.makeText(AdminDashboardActivity.this, "Email already exists in system.", Toast.LENGTH_LONG).show();
                    return;
                }

                if (dbHelper.checkUserCodeExists(userCode)) {
                    Toast.makeText(AdminDashboardActivity.this, "User ID already exists in system.", Toast.LENGTH_LONG).show();
                    return;
                }

                Department selectedDept = (Department) dialogBinding.spinnerRegDept.getSelectedItem();
                Course selectedCourse = (Course) dialogBinding.spinnerRegCourse.getSelectedItem();

                String deptStr = selectedDept != null ? selectedDept.getName() : "";
                String courseStr = selectedCourse != null ? selectedCourse.getTitle() : "";

                String role = dialogBinding.rbAdminRegTeacher.isChecked() ? User.ROLE_TEACHER : User.ROLE_STUDENT;

                User newUser = new User(userCode, name, email, "123456", role, deptStr, courseStr, "", "Male");

                boolean success = dbHelper.registerUser(newUser);
                if (success) {
                    Toast.makeText(AdminDashboardActivity.this, "User registered! Default password: 123456", Toast.LENGTH_LONG).show();
                    dialog.dismiss();
                } else {
                    Toast.makeText(AdminDashboardActivity.this, "Failed to register user.", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void showManageDeptsDialog() {
        DialogManageDeptsBinding deptBinding = DialogManageDeptsBinding.inflate(LayoutInflater.from(this));

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Add Department")
                .setView(deptBinding.getRoot())
                .setPositiveButton("Add Department", null)
                .setNegativeButton("Cancel", null)
                .create();

        dialog.show();

        Button addBtn = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        if (addBtn != null) {
            addBtn.setOnClickListener(v -> {
                String code = deptBinding.etDeptCode.getText() != null ? deptBinding.etDeptCode.getText().toString().trim() : "";
                String name = deptBinding.etDeptName.getText() != null ? deptBinding.etDeptName.getText().toString().trim() : "";

                if (TextUtils.isEmpty(code) || TextUtils.isEmpty(name)) {
                    Toast.makeText(AdminDashboardActivity.this, "Code and Name are required.", Toast.LENGTH_SHORT).show();
                    return;
                }

                Department d = new Department(code, name);
                boolean success = dbHelper.addDepartment(d);
                if (success) {
                    Toast.makeText(AdminDashboardActivity.this, "Department added!", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                } else {
                    Toast.makeText(AdminDashboardActivity.this, "Department code already exists.", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void showManageCoursesDialog() {
        DialogManageCoursesBinding courseBinding = DialogManageCoursesBinding.inflate(LayoutInflater.from(this));

        List<Department> depts = dbHelper.getAllDepartments();
        ArrayAdapter<Department> deptAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, depts);
        deptAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        courseBinding.spinnerCourseDept.setAdapter(deptAdapter);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Add Course")
                .setView(courseBinding.getRoot())
                .setPositiveButton("Add Course", null)
                .setNegativeButton("Cancel", null)
                .create();

        dialog.show();

        Button addBtn = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        if (addBtn != null) {
            addBtn.setOnClickListener(v -> {
                String code = courseBinding.etCourseCode.getText() != null ? courseBinding.etCourseCode.getText().toString().trim() : "";
                String title = courseBinding.etCourseTitle.getText() != null ? courseBinding.etCourseTitle.getText().toString().trim() : "";
                Department selectedDept = (Department) courseBinding.spinnerCourseDept.getSelectedItem();

                if (TextUtils.isEmpty(code) || TextUtils.isEmpty(title) || selectedDept == null) {
                    Toast.makeText(AdminDashboardActivity.this, "Please fill in all course fields.", Toast.LENGTH_SHORT).show();
                    return;
                }

                Course c = new Course(code, title, selectedDept.getCode());
                boolean success = dbHelper.addCourse(c);
                if (success) {
                    Toast.makeText(AdminDashboardActivity.this, "Course added!", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                } else {
                    Toast.makeText(AdminDashboardActivity.this, "Course code already exists.", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void confirmDeleteExam(Exam exam) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Exam")
                .setMessage("Are you sure you want to delete '" + exam.getTitle() + "' and all its questions and results?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    boolean success = dbHelper.deleteExam(exam.getId());
                    if (success) {
                        Toast.makeText(AdminDashboardActivity.this, "Exam deleted", Toast.LENGTH_SHORT).show();
                        loadExams();
                    } else {
                        Toast.makeText(AdminDashboardActivity.this, "Failed to delete exam", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void confirmLogout() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to log out?")
                .setPositiveButton("Logout", (dialog, which) -> {
                    sessionManager.logoutUser();
                    startActivity(new Intent(AdminDashboardActivity.this, LoginActivity.class));
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}

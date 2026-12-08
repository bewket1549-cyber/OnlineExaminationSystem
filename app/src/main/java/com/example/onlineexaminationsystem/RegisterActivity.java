package com.example.onlineexaminationsystem;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.onlineexaminationsystem.database.DatabaseHelper;
import com.example.onlineexaminationsystem.databinding.ActivityRegisterBinding;
import com.example.onlineexaminationsystem.model.Course;
import com.example.onlineexaminationsystem.model.Department;
import com.example.onlineexaminationsystem.model.User;
import com.example.onlineexaminationsystem.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;

public class RegisterActivity extends AppCompatActivity {

    private ActivityRegisterBinding binding;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        setupDepartmentAndYearSpinners();

        binding.rgRole.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbStudent) {
                binding.layoutSelfRegYear.setVisibility(View.VISIBLE);
            } else {
                binding.layoutSelfRegYear.setVisibility(View.GONE);
            }
        });

        binding.btnRegister.setOnClickListener(v -> performRegistration());
        binding.tvLoginLink.setOnClickListener(v -> finish());
    }

    private void setupDepartmentAndYearSpinners() {
        List<Department> depts = dbHelper.getAllDepartments();
        List<Course> courses = dbHelper.getAllCourses();

        // Requirement 1: Check if department and course exist before allowing registration!
        if (depts.isEmpty() || courses.isEmpty()) {
            binding.btnRegister.setEnabled(false);
            new AlertDialog.Builder(this)
                    .setTitle("Registration Unavailable")
                    .setMessage("Departments and Courses have not been created yet by the System Admin. Registration is currently disabled.")
                    .setPositiveButton("OK", null)
                    .show();
            return;
        }

        ArrayAdapter<Department> deptAdapter = new ArrayAdapter<>(this, R.layout.item_spinner, depts);
        deptAdapter.setDropDownViewResource(R.layout.item_spinner_dropdown);
        binding.spinnerSelfRegDept.setAdapter(deptAdapter);

        // Requirement 4: Academic Year Spinner limited to Selected Department's duration
        binding.spinnerSelfRegDept.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                Department selectedDept = (Department) parent.getItemAtPosition(position);
                if (selectedDept != null) {
                    List<String> yearsList = new ArrayList<>();
                    int duration = selectedDept.getYearsDuration() > 0 ? selectedDept.getYearsDuration() : 4;
                    for (int i = 1; i <= duration; i++) {
                        yearsList.add("Year " + i);
                    }
                    ArrayAdapter<String> yearAdapter = new ArrayAdapter<>(RegisterActivity.this, R.layout.item_spinner, yearsList);
                    yearAdapter.setDropDownViewResource(R.layout.item_spinner_dropdown);
                    binding.spinnerSelfRegYear.setAdapter(yearAdapter);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void performRegistration() {
        String name = binding.etRegName.getText() != null ? binding.etRegName.getText().toString().trim() : "";
        String email = binding.etRegEmail.getText() != null ? binding.etRegEmail.getText().toString().trim() : "";
        String password = binding.etRegPassword.getText() != null ? binding.etRegPassword.getText().toString().trim() : "";

        if (TextUtils.isEmpty(name)) {
            binding.tilRegName.setError("Full name is required");
            return;
        } else {
            binding.tilRegName.setError(null);
        }

        if (TextUtils.isEmpty(email)) {
            binding.tilRegEmail.setError("Email is required");
            return;
        } else {
            binding.tilRegEmail.setError(null);
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilRegEmail.setError("Enter a valid email address (example: name@example.com)");
            return;
        }

        if (TextUtils.isEmpty(password)) {
            binding.tilRegPassword.setError("Password is required");
            return;
        } else if (password.length() < 4 || password.length() > 6) {
            binding.tilRegPassword.setError("Password must be 4 to 6 characters");
            return;
        } else {
            binding.tilRegPassword.setError(null);
        }

        if (dbHelper.checkUserExists(email)) {
            binding.tilRegEmail.setError("An account with this email already exists");
            return;
        }

        Department selectedDept = (Department) binding.spinnerSelfRegDept.getSelectedItem();
        if (selectedDept == null) {
            Toast.makeText(this, "Department selection is required.", Toast.LENGTH_SHORT).show();
            return;
        }

        String role = binding.rbTeacher.isChecked() ? User.ROLE_TEACHER : User.ROLE_STUDENT;
        int academicYear = binding.spinnerSelfRegYear.getSelectedItemPosition() + 1;
        String userCode = (role.equals(User.ROLE_STUDENT) ? "STU" : "TCH") + (System.currentTimeMillis() % 10000);

        String deptStr = selectedDept.getCode();
        String courseStr = "";

        if (User.ROLE_STUDENT.equalsIgnoreCase(role)) {
            // Requirement 6: Automatically assign courses for student's department and academic year!
            List<Course> autoCourses = dbHelper.getCoursesByDeptAndYear(deptStr, academicYear);
            List<String> courseNames = new ArrayList<>();
            for (Course c : autoCourses) {
                courseNames.add(c.getTitle());
            }
            courseStr = TextUtils.join(", ", courseNames);
        } else {
            // Teacher self-registration assigns courses belonging to department
            List<Course> deptCourses = dbHelper.getCoursesByDepartment(deptStr);
            List<String> courseNames = new ArrayList<>();
            for (Course c : deptCourses) {
                courseNames.add(c.getTitle());
            }
            courseStr = TextUtils.join(", ", courseNames);
        }

        User user = new User(userCode, name, email, password, role, deptStr, courseStr, "", "Male", academicYear);

        boolean success = dbHelper.registerUser(user);
        if (success) {
            User authenticatedUser = dbHelper.authenticateUser(email, password, role);
            if (authenticatedUser != null) {
                sessionManager.createLoginSession(authenticatedUser);
                Toast.makeText(this, "Account created successfully!", Toast.LENGTH_SHORT).show();
                navigateToDashboard(authenticatedUser);
                finishAffinity();
            }
        } else {
            Toast.makeText(this, "Failed to create account. Please try again.", Toast.LENGTH_SHORT).show();
        }
    }

    private void navigateToDashboard(User user) {
        Intent intent;
        if (user.isTeacher()) {
            intent = new Intent(this, AdminDashboardActivity.class);
        } else {
            intent = new Intent(this, StudentDashboardActivity.class);
        }
        startActivity(intent);
    }
}

package com.example.onlineexaminationsystem;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.onlineexaminationsystem.database.DatabaseHelper;
import com.example.onlineexaminationsystem.databinding.ActivityRegisterBinding;
import com.example.onlineexaminationsystem.model.User;
import com.example.onlineexaminationsystem.utils.SessionManager;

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

        binding.btnRegister.setOnClickListener(v -> performRegistration());

        binding.tvLoginLink.setOnClickListener(v -> finish());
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

        if (TextUtils.isEmpty(password)) {
            binding.tilRegPassword.setError("Password is required");
            return;
        } else if (password.length() < 4) {
            binding.tilRegPassword.setError("Password must be at least 4 characters");
            return;
        } else {
            binding.tilRegPassword.setError(null);
        }

        if (dbHelper.checkUserExists(email)) {
            binding.tilRegEmail.setError("An account with this email already exists");
            return;
        }

        String role = binding.rbTeacher.isChecked() ? User.ROLE_TEACHER : User.ROLE_STUDENT;
        User user = new User("USR001", name, email, password, role, "General", "All", "", "Male");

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

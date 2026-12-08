package com.example.onlineexaminationsystem;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.LayoutInflater;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.onlineexaminationsystem.database.DatabaseHelper;
import com.example.onlineexaminationsystem.databinding.ActivityLoginBinding;
import com.example.onlineexaminationsystem.databinding.DialogForcePasswordChangeBinding;
import com.example.onlineexaminationsystem.databinding.DialogInitialAdminSetupBinding;
import com.example.onlineexaminationsystem.model.User;
import com.example.onlineexaminationsystem.utils.SessionManager;

public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);
        if (sessionManager.isLoggedIn()) {
            navigateToDashboard(sessionManager.getUserDetails());
            finish();
            return;
        }

        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dbHelper = new DatabaseHelper(this);

        // Check if System Admin exists on initial launch
        if (!dbHelper.hasAnyAdmin()) {
            showInitialAdminSetupDialog();
        }

        binding.btnLogin.setOnClickListener(v -> performLogin());
    }

    private void showInitialAdminSetupDialog() {
        DialogInitialAdminSetupBinding setupBinding = DialogInitialAdminSetupBinding.inflate(LayoutInflater.from(this));

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Initial System Setup")
                .setView(setupBinding.getRoot())
                .setPositiveButton("Create System Admin", null)
                .setCancelable(false)
                .create();

        dialog.show();

        Button createBtn = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        if (createBtn != null) {
            createBtn.setOnClickListener(v -> {
                String name = setupBinding.etSetupAdminName.getText() != null ? setupBinding.etSetupAdminName.getText().toString().trim() : "";
                String email = setupBinding.etSetupAdminEmail.getText() != null ? setupBinding.etSetupAdminEmail.getText().toString().trim() : "";
                String password = setupBinding.etSetupAdminPassword.getText() != null ? setupBinding.etSetupAdminPassword.getText().toString().trim() : "";

                if (TextUtils.isEmpty(name) || TextUtils.isEmpty(email) || TextUtils.isEmpty(password) ||
                        password.length() < 4 || password.length() > 6) {
                    Toast.makeText(LoginActivity.this, "All fields are required. Password must be 4 to 6 characters.", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    setupBinding.etSetupAdminEmail.setError("Enter a valid email address (example: name@example.com)");
                    return;
                }
                setupBinding.etSetupAdminEmail.setError(null);
                if (dbHelper.checkUserExists(email)) {
                    setupBinding.etSetupAdminEmail.setError("An account with this email already exists");
                    return;
                }

                User adminUser = new User("ADM001", name, email, password, User.ROLE_ADMIN, "ADMIN", "ADMIN", "", "Male", 1);
                adminUser.setFirstLogin(false); // Admin sets their own password

                boolean success = dbHelper.registerUser(adminUser);
                if (success) {
                    Toast.makeText(LoginActivity.this, "System Admin registered successfully!", Toast.LENGTH_LONG).show();
                    binding.etEmail.setText(email);
                    binding.etPassword.setText(password);
                    binding.rbLoginAdmin.setChecked(true);
                    dialog.dismiss();
                } else {
                    Toast.makeText(LoginActivity.this, "Failed to register Admin.", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void performLogin() {
        String email = binding.etEmail.getText() != null ? binding.etEmail.getText().toString().trim() : "";
        String password = binding.etPassword.getText() != null ? binding.etPassword.getText().toString().trim() : "";

        if (TextUtils.isEmpty(email)) {
            binding.tilEmail.setError("Email is required");
            return;
        } else {
            binding.tilEmail.setError(null);
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.setError("Enter a valid email address (example: name@example.com)");
            return;
        }

        if (TextUtils.isEmpty(password)) {
            binding.tilPassword.setError("Password is required");
            return;
        } else {
            binding.tilPassword.setError(null);
        }

        String selectedRole = User.ROLE_STUDENT;
        if (binding.rbLoginAdmin.isChecked()) {
            selectedRole = User.ROLE_ADMIN;
        } else if (binding.rbLoginTeacher.isChecked()) {
            selectedRole = User.ROLE_TEACHER;
        }

        if (dbHelper.isAccountBlocked(email, null)) {
            Toast.makeText(this, "This account is blocked. Contact the system administrator.", Toast.LENGTH_LONG).show();
            return;
        }
        if (password.length() < 4 || password.length() > 6) {
            binding.tilPassword.setError("Password must be 4 to 6 characters");
            return;
        }

        User user = dbHelper.authenticateUser(email, password, selectedRole);
        if (user != null) {
            if (user.isFirstLogin()) {
                showForcePasswordChangeDialog(user);
            } else {
                sessionManager.createLoginSession(user);
                Toast.makeText(this, "Welcome back, " + user.getName() + "!", Toast.LENGTH_SHORT).show();
                navigateToDashboard(user);
                finish();
            }
        } else {
            Toast.makeText(this, "Invalid credentials or incorrect role selected", Toast.LENGTH_LONG).show();
        }
    }

    private void showForcePasswordChangeDialog(User user) {
        DialogForcePasswordChangeBinding forceBinding = DialogForcePasswordChangeBinding.inflate(LayoutInflater.from(this));

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Change Default Password")
                .setView(forceBinding.getRoot())
                .setPositiveButton("Update Password", null)
                .setCancelable(false)
                .create();

        dialog.show();

        Button updateBtn = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        if (updateBtn != null) {
            updateBtn.setOnClickListener(v -> {
                String newPassword = forceBinding.etForceNewPassword.getText() != null ? forceBinding.etForceNewPassword.getText().toString().trim() : "";

                if (TextUtils.isEmpty(newPassword) || newPassword.length() < 4 || newPassword.length() > 6) {
                    Toast.makeText(LoginActivity.this, "New password must be 4 to 6 characters.", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (newPassword.equals(user.getPassword())) {
                    Toast.makeText(LoginActivity.this, "Choose a password different from your temporary password.", Toast.LENGTH_SHORT).show();
                    return;
                }

                boolean success = dbHelper.updatePassword(user.getId(), newPassword);
                if (success) {
                    user.setPassword(newPassword);
                    user.setFirstLogin(false);
                    sessionManager.createLoginSession(user);
                    Toast.makeText(LoginActivity.this, "Password updated successfully!", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                    navigateToDashboard(user);
                    finish();
                } else {
                    Toast.makeText(LoginActivity.this, "Failed to update password.", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void navigateToDashboard(User user) {
        Intent intent;
        if (user.isStudent()) {
            intent = new Intent(this, StudentDashboardActivity.class);
        } else {
            intent = new Intent(this, AdminDashboardActivity.class);
        }
        startActivity(intent);
    }
}

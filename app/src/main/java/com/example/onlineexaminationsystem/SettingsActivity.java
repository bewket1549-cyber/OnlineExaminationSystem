package com.example.onlineexaminationsystem;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.onlineexaminationsystem.database.DatabaseHelper;
import com.example.onlineexaminationsystem.databinding.ActivitySettingsBinding;
import com.example.onlineexaminationsystem.databinding.DialogChangePasswordBinding;
import com.example.onlineexaminationsystem.model.User;
import com.example.onlineexaminationsystem.utils.SessionManager;

public class SettingsActivity extends AppCompatActivity {

    private ActivitySettingsBinding binding;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private User currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySettingsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);
        currentUser = sessionManager.getUserDetails();

        if (currentUser == null) {
            finish();
            return;
        }

        binding.toolbarSettings.setNavigationIcon(android.R.drawable.ic_menu_revert);
        binding.toolbarSettings.setNavigationOnClickListener(v -> finish());

        displayProfileInfo();

        binding.btnChangePassword.setOnClickListener(v -> showChangePasswordDialog());
        binding.btnClearHistory.setOnClickListener(v -> confirmClearHistory());

        binding.btnLangAmharic.setOnClickListener(v -> {
            androidx.appcompat.app.AppCompatDelegate.setApplicationLocales(androidx.core.os.LocaleListCompat.forLanguageTags("am"));
            Toast.makeText(this, "ቋንቋ ወደ አማርኛ ተቀይሯል", Toast.LENGTH_SHORT).show();
        });

        binding.btnLangEnglish.setOnClickListener(v -> {
            androidx.appcompat.app.AppCompatDelegate.setApplicationLocales(androidx.core.os.LocaleListCompat.forLanguageTags("en"));
            Toast.makeText(this, "Language switched to English", Toast.LENGTH_SHORT).show();
        });
    }

    private void displayProfileInfo() {
        binding.tvSettingsUserName.setText(currentUser.getName());
        binding.tvSettingsUserEmail.setText(currentUser.getEmail());
        binding.tvSettingsUserRole.setText(currentUser.getRole());

        if (currentUser.getName() != null && !currentUser.getName().isEmpty()) {
            binding.tvSettingsAvatar.setText(String.valueOf(currentUser.getName().charAt(0)).toUpperCase());
        }
    }

    private void showChangePasswordDialog() {
        DialogChangePasswordBinding dialogBinding = DialogChangePasswordBinding.inflate(LayoutInflater.from(this));

        new AlertDialog.Builder(this)
                .setTitle("Change Password")
                .setView(dialogBinding.getRoot())
                .setPositiveButton("Update", (dialog, which) -> {
                    String oldPass = dialogBinding.etOldPassword.getText() != null ? dialogBinding.etOldPassword.getText().toString().trim() : "";
                    String newPass = dialogBinding.etNewPassword.getText() != null ? dialogBinding.etNewPassword.getText().toString().trim() : "";

                    if (TextUtils.isEmpty(oldPass) || TextUtils.isEmpty(newPass)) {
                        Toast.makeText(SettingsActivity.this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (newPass.length() < 4) {
                        Toast.makeText(SettingsActivity.this, "New password must be at least 4 characters", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    User verify = dbHelper.authenticateUser(currentUser.getEmail(), oldPass, currentUser.getRole());
                    if (verify == null) {
                        Toast.makeText(SettingsActivity.this, "Incorrect current password", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    boolean success = dbHelper.updatePassword(currentUser.getId(), newPass);
                    if (success) {
                        Toast.makeText(SettingsActivity.this, "Password updated successfully!", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(SettingsActivity.this, "Failed to update password", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void confirmClearHistory() {
        new AlertDialog.Builder(this)
                .setTitle("Clear History")
                .setMessage("Are you sure you want to delete all your past exam attempt history?")
                .setPositiveButton("Clear All", (dialog, which) -> {
                    boolean success = dbHelper.clearUserHistory(currentUser.getId());
                    if (success) {
                        Toast.makeText(SettingsActivity.this, "Exam history cleared!", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(SettingsActivity.this, "No history to clear or action failed", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}

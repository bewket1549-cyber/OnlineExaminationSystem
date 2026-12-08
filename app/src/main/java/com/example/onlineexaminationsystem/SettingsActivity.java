package com.example.onlineexaminationsystem;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.widget.Toast;
import android.widget.ArrayAdapter;
import android.content.SharedPreferences;
import android.content.Intent;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import androidx.core.os.LocaleListCompat;
import com.example.onlineexaminationsystem.database.DatabaseHelper;
import com.example.onlineexaminationsystem.databinding.ActivitySettingsBinding;
import com.example.onlineexaminationsystem.databinding.DialogChangePasswordBinding;
import com.example.onlineexaminationsystem.model.User;
import com.example.onlineexaminationsystem.utils.SessionManager;

import java.util.Arrays;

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
        currentUser = sessionManager.getUserDetails(dbHelper);

        if (currentUser == null) {
            finish();
            return;
        }

        binding.toolbarSettings.setNavigationIcon(android.R.drawable.ic_menu_revert);
        binding.toolbarSettings.setNavigationOnClickListener(v -> finish());

        displayProfileInfo();
        setupLanguageSelector();
        setupDarkMode();

        binding.btnChangePassword.setOnClickListener(v -> showChangePasswordDialog());
        binding.btnClearHistory.setOnClickListener(v -> confirmClearHistory());
        if (currentUser.isAdmin()) {
            binding.dividerSystemReset.setVisibility(android.view.View.VISIBLE);
            binding.btnResetSystem.setVisibility(android.view.View.VISIBLE);
            binding.btnResetSystem.setOnClickListener(v -> confirmSystemReset());
        }
    }

    private void setupDarkMode() {
        SharedPreferences preferences = getSharedPreferences("app_preferences", MODE_PRIVATE);
        binding.switchDarkMode.setChecked(preferences.getBoolean("dark_mode", true));
        binding.switchDarkMode.setOnCheckedChangeListener((button, enabled) -> {
            preferences.edit().putBoolean("dark_mode", enabled).apply();
            AppCompatDelegate.setDefaultNightMode(enabled
                    ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
        });
    }

    private void setupLanguageSelector() {
        String[] languageNames = {
                getString(R.string.language_english),
                getString(R.string.language_amharic)
        };
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, R.layout.item_spinner, Arrays.asList(languageNames));
        adapter.setDropDownViewResource(R.layout.item_spinner_dropdown);
        binding.spinnerLanguage.setAdapter(adapter);
        String currentLanguage = AppCompatDelegate.getApplicationLocales().toLanguageTags();
        binding.spinnerLanguage.setSelection(currentLanguage.startsWith("am") ? 1 : 0, false);
        binding.spinnerLanguage.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, android.view.View view, int position, long id) {
                String languageTag = position == 1 ? "am" : "en";
                if (!languageTag.equals(currentLanguage)) {
                    AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(languageTag));
                }
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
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

                    if (newPass.length() < 4 || newPass.length() > 6) {
                        Toast.makeText(SettingsActivity.this, "New password must be 4 to 6 characters", Toast.LENGTH_SHORT).show();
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

    private void confirmSystemReset() {
        new AlertDialog.Builder(this)
                .setTitle("Reset the entire system?")
                .setMessage("This permanently deletes every user account, department, course, exam, question, and result. The app will then require creation of a new administrator. This cannot be undone.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Continue", (dialog, which) -> {
                    new AlertDialog.Builder(this)
                            .setTitle("Confirm permanent reset")
                            .setMessage("All application records will be erased. Do you want to proceed?")
                            .setNegativeButton("Cancel", null)
                            .setPositiveButton("Erase all data", (confirmDialog, confirmWhich) -> {
                                dbHelper.resetSystemData();
                                sessionManager.logoutUser();
                                Intent intent = new Intent(SettingsActivity.this, LoginActivity.class);
                                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                startActivity(intent);
                                finish();
                            })
                            .show();
                })
                .show();
    }
}

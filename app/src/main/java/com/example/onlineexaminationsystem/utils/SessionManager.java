package com.example.onlineexaminationsystem.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.onlineexaminationsystem.database.DatabaseHelper;
import com.example.onlineexaminationsystem.model.User;

public class SessionManager {
    private static final String PREF_NAME = "OnlineExamPrefs";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";
    private static final String KEY_USER_ID = "userId";
    private static final String KEY_USER_NAME = "userName";
    private static final String KEY_USER_EMAIL = "userEmail";
    private static final String KEY_USER_ROLE = "userRole";
    private static final String KEY_USER_DEPARTMENT = "userDepartment";
    private static final String KEY_USER_COURSE = "userCourse";
    private static final String KEY_USER_ACADEMIC_YEAR = "userAcademicYear";

    private final SharedPreferences pref;
    private final SharedPreferences.Editor editor;

    public SessionManager(Context context) {
        pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = pref.edit();
    }

    public void createLoginSession(User user) {
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putInt(KEY_USER_ID, user.getId());
        editor.putString(KEY_USER_NAME, user.getName());
        editor.putString(KEY_USER_EMAIL, user.getEmail());
        editor.putString(KEY_USER_ROLE, user.getRole());
        editor.putString(KEY_USER_DEPARTMENT, user.getDepartment());
        editor.putString(KEY_USER_COURSE, user.getCourse());
        editor.putInt(KEY_USER_ACADEMIC_YEAR, user.getAcademicYear());
        editor.apply();
    }

    public boolean isLoggedIn() {
        return pref.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    public User getUserDetails() {
        if (!isLoggedIn()) {
            return null;
        }
        User user = new User();
        user.setId(pref.getInt(KEY_USER_ID, -1));
        user.setName(pref.getString(KEY_USER_NAME, ""));
        user.setEmail(pref.getString(KEY_USER_EMAIL, ""));
        user.setRole(pref.getString(KEY_USER_ROLE, "STUDENT"));
        user.setDepartment(pref.getString(KEY_USER_DEPARTMENT, ""));
        user.setCourse(pref.getString(KEY_USER_COURSE, ""));
        user.setAcademicYear(pref.getInt(KEY_USER_ACADEMIC_YEAR, 1));
        return user;
    }

    public User getUserDetails(DatabaseHelper databaseHelper) {
        User sessionUser = getUserDetails();
        if (sessionUser == null || databaseHelper == null || sessionUser.getId() < 0) {
            return sessionUser;
        }
        User storedUser = databaseHelper.getUserById(sessionUser.getId());
        if (storedUser == null || storedUser.isBlocked()) {
            logoutUser();
            return null;
        }
        return storedUser != null ? storedUser : sessionUser;
    }

    public void logoutUser() {
        editor.clear();
        editor.apply();
    }
}

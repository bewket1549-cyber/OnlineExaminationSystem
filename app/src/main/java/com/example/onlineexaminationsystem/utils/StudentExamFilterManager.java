package com.example.onlineexaminationsystem.utils;

import com.example.onlineexaminationsystem.database.DatabaseHelper;
import com.example.onlineexaminationsystem.model.Exam;
import com.example.onlineexaminationsystem.model.ExamResult;
import com.example.onlineexaminationsystem.model.User;

import java.util.ArrayList;
import java.util.List;

public class StudentExamFilterManager {

    /**
     * Checks whether an exam belongs strictly to the student's registered Department and Academic Year.
     */
    public static boolean isExamMatchingStudent(DatabaseHelper db, Exam exam, User student) {
        return db != null && db.isExamForStudent(exam, student);
    }

    /**
     * Filters available practice or official exams for a student based strictly on Department and Academic Year.
     */
    public static List<Exam> getFilteredExamsForStudent(DatabaseHelper db, User student, String examType) {
        if (db == null || student == null) return new ArrayList<>();

        return db.getExamsForStudentStrict(student, examType);
    }

    /**
     * Filters exam result history for a student so only tests belonging to student's Department and Academic Year are shown.
     */
    public static List<ExamResult> getFilteredHistoryForStudent(DatabaseHelper db, User student) {
        if (db == null || student == null) return new ArrayList<>();
        return db.getUserResultsForStudentStrict(student);
    }
}

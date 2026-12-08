package com.example.onlineexaminationsystem.model;

import java.util.Locale;

public class Exam {
    public static final String TYPE_PRACTICE = "PRACTICE";
    public static final String TYPE_OFFICIAL = "OFFICIAL";

    private int id;
    private String title;
    private String subject;
    private String department;
    private String course;
    private int durationMinutes;
    private int passMarkPercent;
    private int createdBy;
    private String examType; // "PRACTICE" or "OFFICIAL"
    private boolean isPublished; // 1 = visible to students, 0 = hidden until teacher approves
    private boolean showResultImmediately; // 1 = immediate score display after submission, 0 = pending teacher release

    private int questionCount;
    private String createdAt;

    public Exam() {
        this.examType = TYPE_PRACTICE;
        this.isPublished = true;
        this.showResultImmediately = true;
    }

    public Exam(int id, String title, String subject, String department, String course,
                int durationMinutes, int passMarkPercent, int createdBy, String examType,
                boolean isPublished, boolean showResultImmediately) {
        this.id = id;
        this.title = title;
        this.subject = subject;
        this.department = department;
        this.course = course;
        this.durationMinutes = durationMinutes;
        this.passMarkPercent = passMarkPercent;
        this.createdBy = createdBy;
        this.examType = examType != null ? examType : TYPE_PRACTICE;
        this.isPublished = isPublished;
        this.showResultImmediately = showResultImmediately;
    }

    public Exam(String title, String subject, String department, String course,
                int durationMinutes, int passMarkPercent, int createdBy, String examType,
                boolean isPublished, boolean showResultImmediately) {
        this.title = title;
        this.subject = subject;
        this.department = department;
        this.course = course;
        this.durationMinutes = durationMinutes;
        this.passMarkPercent = passMarkPercent;
        this.createdBy = createdBy;
        this.examType = examType != null ? examType : TYPE_PRACTICE;
        this.isPublished = isPublished;
        this.showResultImmediately = showResultImmediately;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getCourse() {
        return course;
    }

    public void setCourse(String course) {
        this.course = course;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public int getPassMarkPercent() {
        return passMarkPercent;
    }

    public void setPassMarkPercent(int passMarkPercent) {
        this.passMarkPercent = passMarkPercent;
    }

    public int getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(int createdBy) {
        this.createdBy = createdBy;
    }

    public String getExamType() {
        return examType;
    }

    public void setExamType(String examType) {
        this.examType = examType;
    }

    public boolean isPublished() {
        return isPublished;
    }

    public void setPublished(boolean published) {
        isPublished = published;
    }

    public boolean isShowResultImmediately() {
        return showResultImmediately;
    }

    public void setShowResultImmediately(boolean showResultImmediately) {
        this.showResultImmediately = showResultImmediately;
    }

    public int getQuestionCount() {
        return questionCount;
    }

    public void setQuestionCount(int questionCount) {
        this.questionCount = questionCount;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public boolean isPractice() {
        return TYPE_PRACTICE.equalsIgnoreCase(examType);
    }

    public String getFormattedDuration() {
        if (durationMinutes < 60) {
            return durationMinutes + " mins";
        } else {
            int hrs = durationMinutes / 60;
            int mins = durationMinutes % 60;
            if (mins == 0) {
                return hrs + (hrs == 1 ? " hour" : " hours");
            } else {
                return String.format(Locale.getDefault(), "%dh %dm", hrs, mins);
            }
        }
    }
}

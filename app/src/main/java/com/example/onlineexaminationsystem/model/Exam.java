package com.example.onlineexaminationsystem.model;

public class Exam {
    private int id;
    private String title;
    private String subject;
    private int durationMinutes;
    private int passMarkPercent;
    private int createdBy;
    private int questionCount;

    public Exam() {}

    public Exam(int id, String title, String subject, int durationMinutes, int passMarkPercent, int createdBy) {
        this.id = id;
        this.title = title;
        this.subject = subject;
        this.durationMinutes = durationMinutes;
        this.passMarkPercent = passMarkPercent;
        this.createdBy = createdBy;
    }

    public Exam(String title, String subject, int durationMinutes, int passMarkPercent, int createdBy) {
        this.title = title;
        this.subject = subject;
        this.durationMinutes = durationMinutes;
        this.passMarkPercent = passMarkPercent;
        this.createdBy = createdBy;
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

    public int getQuestionCount() {
        return questionCount;
    }

    public void setQuestionCount(int questionCount) {
        this.questionCount = questionCount;
    }
}

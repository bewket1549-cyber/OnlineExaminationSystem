package com.example.onlineexaminationsystem.model;

public class ExamResult {
    private int id;
    private int userId;
    private int examId;
    private double score;
    private int totalQuestions;
    private double correctCount;
    private double wrongCount;
    private int timeTakenSeconds;
    private String timestamp;
    private boolean isPassed;
    private int passMarkPercent;
    private String userAnswers; // Comma separated selected options e.g. "0,2,1,-1,3"
    private int cheatingWarnings = 0; // SafeExam browser warning count
    private String earnedMarks;
    private String teacherComments;
    private String startedAt;

    // Joined fields for display
    private String examTitle;
    private String userName;
    private String courseName;
    private String studentCode;

    public ExamResult() {}

    public ExamResult(int id, int userId, int examId, double score, int totalQuestions,
                      double correctCount, double wrongCount, int timeTakenSeconds, String timestamp,
                      boolean isPassed, String userAnswers, int cheatingWarnings) {
        this.id = id;
        this.userId = userId;
        this.examId = examId;
        this.score = score;
        this.totalQuestions = totalQuestions;
        this.correctCount = correctCount;
        this.wrongCount = wrongCount;
        this.timeTakenSeconds = timeTakenSeconds;
        this.timestamp = timestamp;
        this.isPassed = isPassed;
        this.userAnswers = userAnswers;
        this.cheatingWarnings = cheatingWarnings;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getExamId() {
        return examId;
    }

    public void setExamId(int examId) {
        this.examId = examId;
    }

    public double getScore() {
        return score;
    }

    public void setScore(double score) {
        this.score = score;
    }

    public int getTotalQuestions() {
        return totalQuestions;
    }

    public void setTotalQuestions(int totalQuestions) {
        this.totalQuestions = totalQuestions;
    }

    public double getCorrectCount() {
        return correctCount;
    }

    public void setCorrectCount(double correctCount) {
        this.correctCount = correctCount;
    }

    public double getWrongCount() {
        return wrongCount;
    }

    public void setWrongCount(double wrongCount) {
        this.wrongCount = wrongCount;
    }

    public int getTimeTakenSeconds() {
        return timeTakenSeconds;
    }

    public void setTimeTakenSeconds(int timeTakenSeconds) {
        this.timeTakenSeconds = timeTakenSeconds;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public boolean isPassed() {
        return isPassed;
    }

    public void setPassed(boolean passed) {
        isPassed = passed;
    }

    public int getPassMarkPercent() {
        return passMarkPercent;
    }

    public void setPassMarkPercent(int passMarkPercent) {
        this.passMarkPercent = passMarkPercent;
    }

    public String getUserAnswers() {
        return userAnswers;
    }

    public void setUserAnswers(String userAnswers) {
        this.userAnswers = userAnswers;
    }

    public int getCheatingWarnings() {
        return cheatingWarnings;
    }

    public void setCheatingWarnings(int cheatingWarnings) {
        this.cheatingWarnings = cheatingWarnings;
    }

    public String getEarnedMarks() {
        return earnedMarks;
    }

    public void setEarnedMarks(String earnedMarks) {
        this.earnedMarks = earnedMarks;
    }

    public String getTeacherComments() {
        return teacherComments;
    }

    public void setTeacherComments(String teacherComments) {
        this.teacherComments = teacherComments;
    }

    public String getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(String startedAt) {
        this.startedAt = startedAt;
    }

    public String getExamTitle() {
        return examTitle;
    }

    public void setExamTitle(String examTitle) {
        this.examTitle = examTitle;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public String getStudentCode() {
        return studentCode;
    }

    public void setStudentCode(String studentCode) {
        this.studentCode = studentCode;
    }
}

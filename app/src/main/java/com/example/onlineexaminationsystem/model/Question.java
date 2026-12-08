package com.example.onlineexaminationsystem.model;

public class Question {
    public static final String TYPE_MCQ = "MCQ";
    public static final String TYPE_TRUE_FALSE = "TRUE_FALSE";
    public static final String TYPE_BLANK = "BLANK";
    public static final String TYPE_MATCHING = "MATCHING";
    public static final String TYPE_WORKOUT = "WORKOUT";

    private int id;
    private int examId;
    private String questionType; // MCQ, TRUE_FALSE, BLANK, MATCHING, WORKOUT
    private String questionText;
    private String optionA;
    private String optionB;
    private String optionC;
    private String optionD;
    private String optionE; // Optional 5th choice for MCQ
    private int correctOption; // 0=A, 1=B, 2=C, 3=D, 4=E (or 0=True, 1=False)
    private String correctTextAnswer; // For Blank, Matching, Workout model answer
    private double points = 2; // Default 2 marks
    private String explanation;
    private String teacherComment;

    // Runtime state when taking or reviewing exam
    private int selectedOption = -1;
    private String userTextAnswer = "";
    private double earnedPoints = -1;

    public Question() {
        this.questionType = TYPE_MCQ;
    }

    public Question(int id, int examId, String questionType, String questionText, String optionA,
                    String optionB, String optionC, String optionD, String optionE, int correctOption,
                    String correctTextAnswer, double points, String explanation) {
        this.id = id;
        this.examId = examId;
        this.questionType = questionType != null ? questionType : TYPE_MCQ;
        this.questionText = questionText;
        this.optionA = optionA;
        this.optionB = optionB;
        this.optionC = optionC;
        this.optionD = optionD;
        this.optionE = optionE;
        this.correctOption = correctOption;
        this.correctTextAnswer = correctTextAnswer;
        this.points = points > 0 ? points : 2;
        this.explanation = explanation;
    }

    public Question(int examId, String questionType, String questionText, String optionA,
                    String optionB, String optionC, String optionD, String optionE, int correctOption,
                    String correctTextAnswer, double points, String explanation) {
        this.examId = examId;
        this.questionType = questionType != null ? questionType : TYPE_MCQ;
        this.questionText = questionText;
        this.optionA = optionA;
        this.optionB = optionB;
        this.optionC = optionC;
        this.optionD = optionD;
        this.optionE = optionE;
        this.correctOption = correctOption;
        this.correctTextAnswer = correctTextAnswer;
        this.points = points > 0 ? points : 2;
        this.explanation = explanation;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getExamId() {
        return examId;
    }

    public void setExamId(int examId) {
        this.examId = examId;
    }

    public String getQuestionType() {
        return questionType;
    }

    public void setQuestionType(String questionType) {
        this.questionType = questionType;
    }

    public String getQuestionText() {
        return questionText;
    }

    public void setQuestionText(String questionText) {
        this.questionText = questionText;
    }

    public String getOptionA() {
        return optionA;
    }

    public void setOptionA(String optionA) {
        this.optionA = optionA;
    }

    public String getOptionB() {
        return optionB;
    }

    public void setOptionB(String optionB) {
        this.optionB = optionB;
    }

    public String getOptionC() {
        return optionC;
    }

    public void setOptionC(String optionC) {
        this.optionC = optionC;
    }

    public String getOptionD() {
        return optionD;
    }

    public void setOptionD(String optionD) {
        this.optionD = optionD;
    }

    public String getOptionE() {
        return optionE;
    }

    public void setOptionE(String optionE) {
        this.optionE = optionE;
    }

    public boolean hasOptionE() {
        return optionE != null && !optionE.trim().isEmpty();
    }

    public int getCorrectOption() {
        return correctOption;
    }

    public void setCorrectOption(int correctOption) {
        this.correctOption = correctOption;
    }

    public String getCorrectTextAnswer() {
        return correctTextAnswer;
    }

    public void setCorrectTextAnswer(String correctTextAnswer) {
        this.correctTextAnswer = correctTextAnswer;
    }

    public double getPoints() {
        return points;
    }

    public void setPoints(double points) {
        this.points = points;
    }

    public String getTeacherComment() {
        return teacherComment;
    }

    public void setTeacherComment(String teacherComment) {
        this.teacherComment = teacherComment;
    }

    public String getExplanation() {
        return explanation;
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }

    public int getSelectedOption() {
        return selectedOption;
    }

    public void setSelectedOption(int selectedOption) {
        this.selectedOption = selectedOption;
    }

    public String getUserTextAnswer() {
        return userTextAnswer;
    }

    public void setUserTextAnswer(String userTextAnswer) {
        this.userTextAnswer = userTextAnswer;
    }

    public double getEarnedPoints() {
        return earnedPoints;
    }

    public void setEarnedPoints(double earnedPoints) {
        this.earnedPoints = earnedPoints;
    }

    public String getOptionText(int optionIndex) {
        switch (optionIndex) {
            case 0: return optionA;
            case 1: return optionB;
            case 2: return optionC;
            case 3: return optionD;
            case 4: return optionE;
            default: return "";
        }
    }

    public boolean isMCQ() {
        return TYPE_MCQ.equalsIgnoreCase(questionType);
    }

    public boolean isTrueFalse() {
        return TYPE_TRUE_FALSE.equalsIgnoreCase(questionType);
    }

    public boolean isBlank() {
        return TYPE_BLANK.equalsIgnoreCase(questionType);
    }

    public boolean isMatching() {
        return TYPE_MATCHING.equalsIgnoreCase(questionType);
    }

    public boolean isWorkout() {
        return TYPE_WORKOUT.equalsIgnoreCase(questionType);
    }

    public String getTypeDisplayName() {
        switch (questionType != null ? questionType : TYPE_MCQ) {
            case TYPE_MCQ: return "Multiple Choice";
            case TYPE_TRUE_FALSE: return "True / False";
            case TYPE_BLANK: return "Fill in Blank";
            case TYPE_MATCHING: return "Matching Item";
            case TYPE_WORKOUT: return "Workout / Essay";
            default: return "Question";
        }
    }

    public String getInstructionText() {
        switch (questionType != null ? questionType : TYPE_MCQ) {
            case TYPE_MCQ: return "Select the correct option from choices below:";
            case TYPE_TRUE_FALSE: return "Indicate whether the statement is True or False:";
            case TYPE_BLANK: return "Type the correct word(s) or number to fill in the blank:";
            case TYPE_MATCHING: return "Choose one match for each item:";
            case TYPE_WORKOUT: return "Provide your detailed step-by-step solution or answer in the box below:";
            default: return "Answer the question below:";
        }
    }
}

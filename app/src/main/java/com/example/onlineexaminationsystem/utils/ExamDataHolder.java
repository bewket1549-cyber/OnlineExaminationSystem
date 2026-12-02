package com.example.onlineexaminationsystem.utils;

import com.example.onlineexaminationsystem.model.ExamResult;
import com.example.onlineexaminationsystem.model.Question;

import java.util.ArrayList;
import java.util.List;

public class ExamDataHolder {
    private static ExamDataHolder instance;
    private List<Question> questions = new ArrayList<>();
    private ExamResult currentResult;

    private ExamDataHolder() {}

    public static synchronized ExamDataHolder getInstance() {
        if (instance == null) {
            instance = new ExamDataHolder();
        }
        return instance;
    }

    public List<Question> getQuestions() {
        return questions;
    }

    public void setQuestions(List<Question> questions) {
        this.questions = questions;
    }

    public ExamResult getCurrentResult() {
        return currentResult;
    }

    public void setCurrentResult(ExamResult currentResult) {
        this.currentResult = currentResult;
    }
}

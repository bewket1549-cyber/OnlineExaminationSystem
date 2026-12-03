package com.example.onlineexaminationsystem.model;

public class Course {
    private int id;
    private String code;
    private String title;
    private String departmentCode;

    public Course() {}

    public Course(int id, String code, String title, String departmentCode) {
        this.id = id;
        this.code = code;
        this.title = title;
        this.departmentCode = departmentCode;
    }

    public Course(String code, String title, String departmentCode) {
        this.code = code;
        this.title = title;
        this.departmentCode = departmentCode;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDepartmentCode() {
        return departmentCode;
    }

    public void setDepartmentCode(String departmentCode) {
        this.departmentCode = departmentCode;
    }

    @Override
    public String toString() {
        return title + " (" + code + ")";
    }
}

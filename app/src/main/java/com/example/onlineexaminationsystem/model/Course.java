package com.example.onlineexaminationsystem.model;

public class Course {
    private int id;
    private String code;
    private String title;
    private String departmentCode;
    private int academicYear = 1; // Year 1, 2, 3, 4, 5, 6, 7

    public Course() {}

    public Course(int id, String code, String title, String departmentCode, int academicYear) {
        this.id = id;
        this.code = code;
        this.title = title;
        this.departmentCode = departmentCode;
        this.academicYear = academicYear > 0 ? academicYear : 1;
    }

    public Course(String code, String title, String departmentCode, int academicYear) {
        this.code = code;
        this.title = title;
        this.departmentCode = departmentCode;
        this.academicYear = academicYear > 0 ? academicYear : 1;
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

    public int getAcademicYear() {
        return academicYear;
    }

    public void setAcademicYear(int academicYear) {
        this.academicYear = academicYear;
    }

    @Override
    public String toString() {
        return title + " (" + code + " - Yr " + academicYear + ")";
    }
}

package com.example.onlineexaminationsystem.model;

public class Department {
    private int id;
    private String code;
    private String name;
    private int yearsDuration = 4; // 4, 5, 6, or 7 years

    public Department() {}

    public Department(int id, String code, String name, int yearsDuration) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.yearsDuration = yearsDuration > 0 ? yearsDuration : 4;
    }

    public Department(String code, String name, int yearsDuration) {
        this.code = code;
        this.name = name;
        this.yearsDuration = yearsDuration > 0 ? yearsDuration : 4;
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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getYearsDuration() {
        return yearsDuration;
    }

    public void setYearsDuration(int yearsDuration) {
        this.yearsDuration = yearsDuration;
    }

    @Override
    public String toString() {
        return name + " (" + code + " - " + yearsDuration + " Yrs)";
    }
}

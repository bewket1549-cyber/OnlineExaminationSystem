package com.example.onlineexaminationsystem.model;

public class User {
    public static final String ROLE_STUDENT = "STUDENT";
    public static final String ROLE_TEACHER = "TEACHER";
    public static final String ROLE_ADMIN = "ADMIN";

    private int id;
    private String userCodeId; // e.g. STU001 or TCH001
    private String name;
    private String email;
    private String password;
    private String role; // "STUDENT", "TEACHER", or "ADMIN"
    private String department;
    private String course;
    private String phone;
    private String gender;
    private boolean isFirstLogin = false;

    public User() {
        this.role = ROLE_STUDENT;
    }

    public User(int id, String userCodeId, String name, String email, String password,
                String role, String department, String course, String phone, String gender, boolean isFirstLogin) {
        this.id = id;
        this.userCodeId = userCodeId;
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role != null ? role : ROLE_STUDENT;
        this.department = department;
        this.course = course;
        this.phone = phone;
        this.gender = gender;
        this.isFirstLogin = isFirstLogin;
    }

    public User(String userCodeId, String name, String email, String password,
                String role, String department, String course, String phone, String gender) {
        this.userCodeId = userCodeId;
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role != null ? role : ROLE_STUDENT;
        this.department = department;
        this.course = course;
        this.phone = phone;
        this.gender = gender;
        // If password is default "123456", mark first login as true
        this.isFirstLogin = "123456".equals(password);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUserCodeId() {
        return userCodeId;
    }

    public void setUserCodeId(String userCodeId) {
        this.userCodeId = userCodeId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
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

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public boolean isFirstLogin() {
        return isFirstLogin;
    }

    public void setFirstLogin(boolean firstLogin) {
        isFirstLogin = firstLogin;
    }

    public boolean isAdmin() {
        return ROLE_ADMIN.equalsIgnoreCase(role);
    }

    public boolean isTeacher() {
        return ROLE_TEACHER.equalsIgnoreCase(role);
    }

    public boolean isStudent() {
        return ROLE_STUDENT.equalsIgnoreCase(role);
    }
}

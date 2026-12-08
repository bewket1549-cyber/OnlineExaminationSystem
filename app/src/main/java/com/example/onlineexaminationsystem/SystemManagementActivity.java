package com.example.onlineexaminationsystem;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.onlineexaminationsystem.adapter.CourseAdapter;
import com.example.onlineexaminationsystem.adapter.DepartmentAdapter;
import com.example.onlineexaminationsystem.adapter.UserManagementAdapter;
import com.example.onlineexaminationsystem.database.DatabaseHelper;
import com.example.onlineexaminationsystem.databinding.ActivitySystemManagementBinding;
import com.example.onlineexaminationsystem.databinding.DialogManageCoursesBinding;
import com.example.onlineexaminationsystem.databinding.DialogManageDeptsBinding;
import com.example.onlineexaminationsystem.databinding.DialogRegisterUserBinding;
import com.example.onlineexaminationsystem.model.Course;
import com.example.onlineexaminationsystem.model.Department;
import com.example.onlineexaminationsystem.model.User;
import com.example.onlineexaminationsystem.utils.SessionManager;

import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.List;

public class SystemManagementActivity extends AppCompatActivity {

    private ActivitySystemManagementBinding binding;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private User currentUser;

    private DepartmentAdapter deptAdapter;
    private CourseAdapter courseAdapter;
    private UserManagementAdapter teacherAdapter;
    private UserManagementAdapter studentAdapter;

    private int currentTab = 0; // 0=Depts, 1=Courses, 2=Teachers, 3=Students

    private List<String> selectedTeacherDepts = new ArrayList<>();
    private List<String> selectedTeacherCourses = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySystemManagementBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);
        currentUser = sessionManager.getUserDetails();

        if (currentUser == null || !currentUser.isAdmin()) {
            Toast.makeText(this, "Admin access required.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        binding.toolbarSystemMgmt.setNavigationIcon(android.R.drawable.ic_menu_revert);
        binding.toolbarSystemMgmt.setNavigationOnClickListener(v -> finish());

        setupAdapters();
        setupTabs();

        binding.btnAddEntity.setOnClickListener(v -> onAddButtonClicked());

        loadCurrentTab();
    }

    private void setupAdapters() {
        deptAdapter = new DepartmentAdapter(new DepartmentAdapter.OnDeptClickListener() {
            @Override
            public void onEdit(Department dept) {
                showEditDeptDialog(dept);
            }

            @Override
            public void onDelete(Department dept) {
                confirmDeleteDept(dept);
            }
        });

        courseAdapter = new CourseAdapter(new CourseAdapter.OnCourseClickListener() {
            @Override
            public void onEdit(Course course) {
                showEditCourseDialog(course);
            }

            @Override
            public void onDelete(Course course) {
                confirmDeleteCourse(course);
            }
        });

        teacherAdapter = new UserManagementAdapter(new UserManagementAdapter.OnUserClickListener() {
            @Override
            public void onEdit(User user) {
                showEditUserDialog(user);
            }

            @Override
            public void onDelete(User user) {
                confirmDeleteUser(user);
            }
        });

        studentAdapter = new UserManagementAdapter(new UserManagementAdapter.OnUserClickListener() {
            @Override
            public void onEdit(User user) {
                showEditUserDialog(user);
            }

            @Override
            public void onDelete(User user) {
                confirmDeleteUser(user);
            }
        });

        binding.rvMgmtItems.setLayoutManager(new LinearLayoutManager(this));
    }

    private void setupTabs() {
        binding.tabSystemMgmt.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                currentTab = tab.getPosition();
                loadCurrentTab();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void loadCurrentTab() {
        if (currentTab == 0) {
            binding.tvTabHeaderTitle.setText("Registered Departments");
            binding.btnAddEntity.setText("➕ Add Department");
            binding.rvMgmtItems.setAdapter(deptAdapter);

            List<Department> depts = dbHelper.getAllDepartments();
            deptAdapter.setDepartments(depts);
            binding.tvMgmtEmpty.setVisibility(depts.isEmpty() ? View.VISIBLE : View.GONE);

        } else if (currentTab == 1) {
            binding.tvTabHeaderTitle.setText("Registered Courses");
            binding.btnAddEntity.setText("➕ Add Course");
            binding.rvMgmtItems.setAdapter(courseAdapter);

            List<Course> courses = dbHelper.getAllCourses();
            courseAdapter.setCourses(courses, dbHelper.getAllDepartments());
            binding.tvMgmtEmpty.setVisibility(courses.isEmpty() ? View.VISIBLE : View.GONE);

        } else if (currentTab == 2) {
            binding.tvTabHeaderTitle.setText("Registered Teachers");
            binding.btnAddEntity.setText("➕ Register Teacher");
            binding.rvMgmtItems.setAdapter(teacherAdapter);

            List<User> teachers = dbHelper.getUsersByRole(User.ROLE_TEACHER);
            teacherAdapter.setUsers(teachers);
            binding.tvMgmtEmpty.setVisibility(teachers.isEmpty() ? View.VISIBLE : View.GONE);

        } else {
            binding.tvTabHeaderTitle.setText("Registered Students");
            binding.btnAddEntity.setText("➕ Register Student");
            binding.rvMgmtItems.setAdapter(studentAdapter);

            List<User> students = dbHelper.getUsersByRole(User.ROLE_STUDENT);
            studentAdapter.setUsers(students);
            binding.tvMgmtEmpty.setVisibility(students.isEmpty() ? View.VISIBLE : View.GONE);
        }
    }

    private void onAddButtonClicked() {
        if (currentTab == 0) {
            showAddDeptDialog();
        } else if (currentTab == 1) {
            showAddCourseDialog();
        } else if (currentTab == 2) {
            showAddUserDialog(User.ROLE_TEACHER);
        } else {
            showAddUserDialog(User.ROLE_STUDENT);
        }
    }

    private void showAddDeptDialog() {
        DialogManageDeptsBinding deptBinding = DialogManageDeptsBinding.inflate(LayoutInflater.from(this));

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Add Department")
                .setView(deptBinding.getRoot())
                .setPositiveButton("Add Department", null)
                .setNegativeButton("Cancel", null)
                .create();

        dialog.show();

        Button addBtn = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        if (addBtn != null) {
            addBtn.setOnClickListener(v -> {
                String code = deptBinding.etDeptCode.getText() != null ? deptBinding.etDeptCode.getText().toString().trim() : "";
                String name = deptBinding.etDeptName.getText() != null ? deptBinding.etDeptName.getText().toString().trim() : "";

                int years = 4;
                int checkedId = deptBinding.rgDeptYears.getCheckedRadioButtonId();
                if (checkedId == R.id.rbYears5) years = 5;
                else if (checkedId == R.id.rbYears6) years = 6;
                else if (checkedId == R.id.rbYears7) years = 7;

                if (TextUtils.isEmpty(code) || TextUtils.isEmpty(name)) {
                    Toast.makeText(this, "Department code and name required.", Toast.LENGTH_SHORT).show();
                    return;
                }

                Department d = new Department(code, name, years);
                if (dbHelper.addDepartment(d)) {
                    Toast.makeText(this, "Department added!", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                    loadCurrentTab();
                } else {
                    Toast.makeText(this, "Department code already exists.", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void showEditDeptDialog(Department dept) {
        DialogManageDeptsBinding deptBinding = DialogManageDeptsBinding.inflate(LayoutInflater.from(this));
        deptBinding.etDeptCode.setText(dept.getCode());
        deptBinding.etDeptName.setText(dept.getName());

        if (dept.getYearsDuration() == 5) deptBinding.rbYears5.setChecked(true);
        else if (dept.getYearsDuration() == 6) deptBinding.rbYears6.setChecked(true);
        else if (dept.getYearsDuration() == 7) deptBinding.rbYears7.setChecked(true);
        else deptBinding.rbYears4.setChecked(true);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Edit Department")
                .setView(deptBinding.getRoot())
                .setPositiveButton("Update Department", null)
                .setNegativeButton("Cancel", null)
                .create();

        dialog.show();

        Button updateBtn = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        if (updateBtn != null) {
            updateBtn.setOnClickListener(v -> {
                String code = deptBinding.etDeptCode.getText() != null ? deptBinding.etDeptCode.getText().toString().trim() : "";
                String name = deptBinding.etDeptName.getText() != null ? deptBinding.etDeptName.getText().toString().trim() : "";

                int years = 4;
                int checkedId = deptBinding.rgDeptYears.getCheckedRadioButtonId();
                if (checkedId == R.id.rbYears5) years = 5;
                else if (checkedId == R.id.rbYears6) years = 6;
                else if (checkedId == R.id.rbYears7) years = 7;

                if (TextUtils.isEmpty(code) || TextUtils.isEmpty(name)) {
                    Toast.makeText(this, "Department code and name required.", Toast.LENGTH_SHORT).show();
                    return;
                }

                dept.setCode(code);
                dept.setName(name);
                dept.setYearsDuration(years);

                if (dbHelper.updateDepartment(dept)) {
                    Toast.makeText(this, "Department updated!", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                    loadCurrentTab();
                } else {
                    Toast.makeText(this, "Failed to update department.", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void confirmDeleteDept(Department dept) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Department")
                .setMessage("Are you sure you want to delete department '" + dept.getName() + "'?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    if (dbHelper.deleteDepartment(dept.getId())) {
                        Toast.makeText(this, "Department deleted", Toast.LENGTH_SHORT).show();
                        loadCurrentTab();
                    } else {
                        Toast.makeText(this, "Failed to delete department", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showAddCourseDialog() {
        List<Department> depts = dbHelper.getAllDepartments();
        if (depts.isEmpty()) {
            Toast.makeText(this, "Please create at least one Department first.", Toast.LENGTH_LONG).show();
            return;
        }

        DialogManageCoursesBinding courseBinding = DialogManageCoursesBinding.inflate(LayoutInflater.from(this));

        // Requirement A2: CheckBoxes for Department selection
        List<android.widget.CheckBox> deptCheckBoxes = new ArrayList<>();
        courseBinding.layoutCourseDeptsContainer.removeAllViews();
        for (Department d : depts) {
            android.widget.CheckBox cb = new android.widget.CheckBox(this);
            cb.setText(d.getName() + " (" + d.getCode() + ")");
            cb.setTag(d.getCode());
            courseBinding.layoutCourseDeptsContainer.addView(cb);
            deptCheckBoxes.add(cb);
        }

        List<String> yearsList = new ArrayList<>();
        for (int i = 1; i <= 7; i++) {
            yearsList.add("Year " + i);
        }
        ArrayAdapter<String> yearAdapter = new ArrayAdapter<>(SystemManagementActivity.this, R.layout.item_spinner, yearsList);
        yearAdapter.setDropDownViewResource(R.layout.item_spinner_dropdown);
        courseBinding.spinnerCourseYear.setAdapter(yearAdapter);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Add Course")
                .setView(courseBinding.getRoot())
                .setPositiveButton("Add Course", null)
                .setNegativeButton("Cancel", null)
                .create();

        dialog.show();

        Button addBtn = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        if (addBtn != null) {
            addBtn.setOnClickListener(v -> {
                String code = courseBinding.etCourseCode.getText() != null ? courseBinding.etCourseCode.getText().toString().trim() : "";
                String title = courseBinding.etCourseTitle.getText() != null ? courseBinding.etCourseTitle.getText().toString().trim() : "";
                int year = courseBinding.spinnerCourseYear.getSelectedItemPosition() + 1;

                List<String> selectedDepts = new ArrayList<>();
                for (android.widget.CheckBox cb : deptCheckBoxes) {
                    if (cb.isChecked()) {
                        selectedDepts.add((String) cb.getTag());
                    }
                }

                if (TextUtils.isEmpty(code) || TextUtils.isEmpty(title) || selectedDepts.isEmpty()) {
                    Toast.makeText(this, "Course code, title, and at least one department required.", Toast.LENGTH_SHORT).show();
                    return;
                }

                Course c = new Course(code, title, TextUtils.join(", ", selectedDepts), year);
                if (dbHelper.addCourse(c)) {
                    Toast.makeText(this, "Course added!", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                    loadCurrentTab();
                } else {
                    Toast.makeText(this, "Course code already exists.", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void showEditCourseDialog(Course course) {
        DialogManageCoursesBinding courseBinding = DialogManageCoursesBinding.inflate(LayoutInflater.from(this));
        courseBinding.etCourseCode.setText(course.getCode());
        courseBinding.etCourseTitle.setText(course.getTitle());

        List<Department> depts = dbHelper.getAllDepartments();

        // Requirement A2: CheckBoxes for Department selection during edit
        List<android.widget.CheckBox> deptCheckBoxes = new ArrayList<>();
        courseBinding.layoutCourseDeptsContainer.removeAllViews();
        String currentDeptStr = course.getDepartmentCode() != null ? course.getDepartmentCode() : "";

        for (Department d : depts) {
            android.widget.CheckBox cb = new android.widget.CheckBox(this);
            cb.setText(d.getName() + " (" + d.getCode() + ")");
            cb.setTag(d.getCode());
            if (currentDeptStr.contains(d.getCode()) || currentDeptStr.contains(d.getName())) {
                cb.setChecked(true);
            }
            courseBinding.layoutCourseDeptsContainer.addView(cb);
            deptCheckBoxes.add(cb);
        }

        List<String> yearsList = new ArrayList<>();
        for (int i = 1; i <= 7; i++) {
            yearsList.add("Year " + i);
        }
        ArrayAdapter<String> yearAdapter = new ArrayAdapter<>(SystemManagementActivity.this, R.layout.item_spinner, yearsList);
        yearAdapter.setDropDownViewResource(R.layout.item_spinner_dropdown);
        courseBinding.spinnerCourseYear.setAdapter(yearAdapter);
        if (course.getAcademicYear() >= 1 && course.getAcademicYear() <= 7) {
            courseBinding.spinnerCourseYear.setSelection(course.getAcademicYear() - 1);
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Edit Course")
                .setView(courseBinding.getRoot())
                .setPositiveButton("Update Course", null)
                .setNegativeButton("Cancel", null)
                .create();

        dialog.show();

        Button updateBtn = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        if (updateBtn != null) {
            updateBtn.setOnClickListener(v -> {
                String code = courseBinding.etCourseCode.getText() != null ? courseBinding.etCourseCode.getText().toString().trim() : "";
                String title = courseBinding.etCourseTitle.getText() != null ? courseBinding.etCourseTitle.getText().toString().trim() : "";
                int year = courseBinding.spinnerCourseYear.getSelectedItemPosition() + 1;

                List<String> selectedDepts = new ArrayList<>();
                for (android.widget.CheckBox cb : deptCheckBoxes) {
                    if (cb.isChecked()) {
                        selectedDepts.add((String) cb.getTag());
                    }
                }

                if (TextUtils.isEmpty(code) || TextUtils.isEmpty(title) || selectedDepts.isEmpty()) {
                    Toast.makeText(this, "Course fields required.", Toast.LENGTH_SHORT).show();
                    return;
                }

                course.setCode(code);
                course.setTitle(title);
                course.setDepartmentCode(TextUtils.join(", ", selectedDepts));
                course.setAcademicYear(year);

                if (dbHelper.updateCourse(course)) {
                    Toast.makeText(this, "Course updated!", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                    loadCurrentTab();
                } else {
                    Toast.makeText(this, "Failed to update course.", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void confirmDeleteCourse(Course course) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Course")
                .setMessage("Are you sure you want to delete course '" + course.getTitle() + "'?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    if (dbHelper.deleteCourse(course.getId())) {
                        Toast.makeText(this, "Course deleted", Toast.LENGTH_SHORT).show();
                        loadCurrentTab();
                    } else {
                        Toast.makeText(this, "Failed to delete course", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showAddUserDialog(String initialRole) {
        List<Department> depts = dbHelper.getAllDepartments();
        if (depts.isEmpty()) {
            Toast.makeText(this, "Please create at least one Department first.", Toast.LENGTH_LONG).show();
            return;
        }

        selectedTeacherDepts.clear();
        selectedTeacherCourses.clear();

        DialogRegisterUserBinding dialogBinding = DialogRegisterUserBinding.inflate(LayoutInflater.from(this));

        ArrayAdapter<Department> deptAdapter = new ArrayAdapter<>(this, R.layout.item_spinner, depts);
        deptAdapter.setDropDownViewResource(R.layout.item_spinner_dropdown);
        dialogBinding.spinnerRegDept.setAdapter(deptAdapter);

        dialogBinding.spinnerRegDept.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                Department selectedDept = (Department) parent.getItemAtPosition(position);
                if (selectedDept != null) {
                    List<String> yearsList = new ArrayList<>();
                    int duration = selectedDept.getYearsDuration() > 0 ? selectedDept.getYearsDuration() : 4;
                    for (int i = 1; i <= duration; i++) {
                        yearsList.add("Year " + i);
                    }
                    ArrayAdapter<String> yearAdapter = new ArrayAdapter<>(SystemManagementActivity.this, R.layout.item_spinner, yearsList);
                    yearAdapter.setDropDownViewResource(R.layout.item_spinner_dropdown);
                    dialogBinding.spinnerRegYear.setAdapter(yearAdapter);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // Multi-Department selection dialog for Teacher
        dialogBinding.btnTeacherSelectDepts.setOnClickListener(v -> {
            String[] deptNames = new String[depts.size()];
            boolean[] checkedDepts = new boolean[depts.size()];
            for (int i = 0; i < depts.size(); i++) {
                deptNames[i] = depts.get(i).getName();
            }

            new AlertDialog.Builder(this)
                    .setTitle("Select Department(s)")
                    .setMultiChoiceItems(deptNames, checkedDepts, (dialog, which, isChecked) -> {
                        if (isChecked) {
                            selectedTeacherDepts.add(deptNames[which]);
                        } else {
                            selectedTeacherDepts.remove(deptNames[which]);
                        }
                    })
                    .setPositiveButton("OK", (dialog, which) -> {
                        dialogBinding.btnTeacherSelectDepts.setText(selectedTeacherDepts.isEmpty() ? "Choose Department(s)..." : TextUtils.join(", ", selectedTeacherDepts));
                    })
                    .show();
        });

        // Multi-Course selection dialog for Teacher
        dialogBinding.btnTeacherSelectCourses.setOnClickListener(v -> {
            List<Course> allCourses = dbHelper.getAllCourses();
            if (allCourses.isEmpty()) {
                Toast.makeText(this, "Please create courses first.", Toast.LENGTH_SHORT).show();
                return;
            }
            String[] courseTitles = new String[allCourses.size()];
            boolean[] checkedCourses = new boolean[allCourses.size()];
            for (int i = 0; i < allCourses.size(); i++) {
                courseTitles[i] = allCourses.get(i).getTitle();
            }

            new AlertDialog.Builder(this)
                    .setTitle("Select Course(s)")
                    .setMultiChoiceItems(courseTitles, checkedCourses, (dialog, which, isChecked) -> {
                        if (isChecked) {
                            selectedTeacherCourses.add(courseTitles[which]);
                        } else {
                            selectedTeacherCourses.remove(courseTitles[which]);
                        }
                    })
                    .setPositiveButton("OK", (dialog, which) -> {
                        dialogBinding.btnTeacherSelectCourses.setText(selectedTeacherCourses.isEmpty() ? "Choose Course(s)..." : TextUtils.join(", ", selectedTeacherCourses));
                    })
                    .show();
        });

        if (User.ROLE_TEACHER.equalsIgnoreCase(initialRole)) {
            dialogBinding.rbAdminRegTeacher.setChecked(true);
            dialogBinding.layoutStudentRegFields.setVisibility(View.GONE);
            dialogBinding.layoutTeacherRegFields.setVisibility(View.VISIBLE);
        } else {
            dialogBinding.rbAdminRegStudent.setChecked(true);
            dialogBinding.layoutStudentRegFields.setVisibility(View.VISIBLE);
            dialogBinding.layoutTeacherRegFields.setVisibility(View.GONE);
        }

        dialogBinding.rgAdminRegRole.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbAdminRegStudent) {
                dialogBinding.layoutStudentRegFields.setVisibility(View.VISIBLE);
                dialogBinding.layoutTeacherRegFields.setVisibility(View.GONE);
            } else {
                dialogBinding.layoutStudentRegFields.setVisibility(View.GONE);
                dialogBinding.layoutTeacherRegFields.setVisibility(View.VISIBLE);
            }
        });

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Register New " + (User.ROLE_TEACHER.equalsIgnoreCase(initialRole) ? "Teacher" : "Student"))
                .setView(dialogBinding.getRoot())
                .setPositiveButton("Register", null)
                .setNegativeButton("Cancel", null)
                .create();

        dialog.show();

        Button regBtn = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        if (regBtn != null) {
            regBtn.setOnClickListener(v -> {
                String userCode = dialogBinding.etAdminRegCode.getText() != null ? dialogBinding.etAdminRegCode.getText().toString().trim() : "";
                String name = dialogBinding.etAdminRegName.getText() != null ? dialogBinding.etAdminRegName.getText().toString().trim() : "";
                String email = dialogBinding.etAdminRegEmail.getText() != null ? dialogBinding.etAdminRegEmail.getText().toString().trim() : "";

                if (TextUtils.isEmpty(userCode) || TextUtils.isEmpty(name) || TextUtils.isEmpty(email)) {
                    Toast.makeText(this, "User ID, Name, and Email required.", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (dbHelper.checkUserExists(email)) {
                    Toast.makeText(this, "Email already registered.", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (dbHelper.checkUserCodeExists(userCode)) {
                    Toast.makeText(this, "User ID already exists.", Toast.LENGTH_SHORT).show();
                    return;
                }

                String role = dialogBinding.rbAdminRegTeacher.isChecked() ? User.ROLE_TEACHER : User.ROLE_STUDENT;
                String deptStr = "";
                String courseStr = "";
                int selectedYear = 1;

                if (User.ROLE_TEACHER.equalsIgnoreCase(role)) {
                    deptStr = selectedTeacherDepts.isEmpty() ? "General" : TextUtils.join(", ", selectedTeacherDepts);
                    courseStr = selectedTeacherCourses.isEmpty() ? "All" : TextUtils.join(", ", selectedTeacherCourses);
                } else {
                    Department selectedDept = (Department) dialogBinding.spinnerRegDept.getSelectedItem();
                    deptStr = selectedDept != null ? selectedDept.getName() : "";
                    selectedYear = dialogBinding.spinnerRegYear.getSelectedItemPosition() + 1;
                    courseStr = "Department Courses";
                }

                User newUser = new User(userCode, name, email, "123456", role, deptStr, courseStr, "", "Male", selectedYear);

                if (dbHelper.registerUser(newUser)) {
                    Toast.makeText(this, "Registered successfully! Default password: 123456", Toast.LENGTH_LONG).show();
                    dialog.dismiss();
                    loadCurrentTab();
                } else {
                    Toast.makeText(this, "Failed to register user.", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void showEditUserDialog(User user) {
        DialogRegisterUserBinding dialogBinding = DialogRegisterUserBinding.inflate(LayoutInflater.from(this));

        dialogBinding.etAdminRegCode.setText(user.getUserCodeId());
        dialogBinding.etAdminRegName.setText(user.getName());
        dialogBinding.etAdminRegEmail.setText(user.getEmail());

        List<Department> depts = dbHelper.getAllDepartments();
        List<Course> allCourses = dbHelper.getAllCourses();

        final List<String> editTeacherDepts = new ArrayList<>(user.getDepartmentList());
        final List<String> editTeacherCourses = new ArrayList<>(user.getCourseList());

        ArrayAdapter<Department> deptAdapter = new ArrayAdapter<>(this, R.layout.item_spinner, depts);
        deptAdapter.setDropDownViewResource(R.layout.item_spinner_dropdown);
        dialogBinding.spinnerRegDept.setAdapter(deptAdapter);

        // Pre-select student department
        int selectedDeptPos = 0;
        if (user.getDepartment() != null) {
            for (int i = 0; i < depts.size(); i++) {
                if (depts.get(i).getCode().equalsIgnoreCase(user.getDepartment()) ||
                    depts.get(i).getName().equalsIgnoreCase(user.getDepartment())) {
                    selectedDeptPos = i;
                    break;
                }
            }
        }
        dialogBinding.spinnerRegDept.setSelection(selectedDeptPos);

        // Spinner listener to populate years
        dialogBinding.spinnerRegDept.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                Department selectedDept = (Department) parent.getItemAtPosition(position);
                if (selectedDept != null) {
                    List<String> yearsList = new ArrayList<>();
                    int duration = selectedDept.getYearsDuration() > 0 ? selectedDept.getYearsDuration() : 4;
                    for (int i = 1; i <= duration; i++) {
                        yearsList.add("Year " + i);
                    }
                    ArrayAdapter<String> yearAdapter = new ArrayAdapter<>(SystemManagementActivity.this, R.layout.item_spinner, yearsList);
                    yearAdapter.setDropDownViewResource(R.layout.item_spinner_dropdown);
                    dialogBinding.spinnerRegYear.setAdapter(yearAdapter);
                    if (user.getAcademicYear() <= duration && user.getAcademicYear() > 0) {
                        dialogBinding.spinnerRegYear.setSelection(user.getAcademicYear() - 1);
                    }
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        dialogBinding.rgAdminRegRole.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbAdminRegStudent) {
                dialogBinding.layoutStudentRegFields.setVisibility(View.VISIBLE);
                dialogBinding.layoutTeacherRegFields.setVisibility(View.GONE);
            } else {
                dialogBinding.layoutStudentRegFields.setVisibility(View.GONE);
                dialogBinding.layoutTeacherRegFields.setVisibility(View.VISIBLE);
            }
        });

        // Set initial text for teacher buttons
        if (editTeacherDepts.isEmpty()) {
            dialogBinding.btnTeacherSelectDepts.setText("Choose Department(s)...");
        } else {
            dialogBinding.btnTeacherSelectDepts.setText(TextUtils.join(", ", editTeacherDepts));
        }

        if (editTeacherCourses.isEmpty()) {
            dialogBinding.btnTeacherSelectCourses.setText("Choose Course(s)...");
        } else {
            dialogBinding.btnTeacherSelectCourses.setText(TextUtils.join(", ", editTeacherCourses));
        }

        // Multi-Department selection dialog for Teacher
        dialogBinding.btnTeacherSelectDepts.setOnClickListener(v -> {
            String[] deptNames = new String[depts.size()];
            boolean[] checkedDepts = new boolean[depts.size()];
            for (int i = 0; i < depts.size(); i++) {
                deptNames[i] = depts.get(i).getName() + " (" + depts.get(i).getCode() + ")";
                checkedDepts[i] = editTeacherDepts.contains(depts.get(i).getCode());
            }

            new AlertDialog.Builder(this)
                    .setTitle("Select Department(s)")
                    .setMultiChoiceItems(deptNames, checkedDepts, (dialog, which, isChecked) -> {
                        String code = depts.get(which).getCode();
                        if (isChecked) {
                            if (!editTeacherDepts.contains(code)) editTeacherDepts.add(code);
                        } else {
                            editTeacherDepts.remove(code);
                        }
                    })
                    .setPositiveButton("OK", (dialog, which) -> {
                        dialogBinding.btnTeacherSelectDepts.setText(editTeacherDepts.isEmpty() ? "Choose Department(s)..." : TextUtils.join(", ", editTeacherDepts));
                    })
                    .show();
        });

        // Multi-Course selection dialog for Teacher
        dialogBinding.btnTeacherSelectCourses.setOnClickListener(v -> {
            if (allCourses.isEmpty()) {
                Toast.makeText(this, "Please create courses first.", Toast.LENGTH_SHORT).show();
                return;
            }
            String[] courseTitles = new String[allCourses.size()];
            boolean[] checkedCourses = new boolean[allCourses.size()];
            for (int i = 0; i < allCourses.size(); i++) {
                courseTitles[i] = allCourses.get(i).getTitle();
                checkedCourses[i] = editTeacherCourses.contains(allCourses.get(i).getTitle());
            }

            new AlertDialog.Builder(this)
                    .setTitle("Select Course(s)")
                    .setMultiChoiceItems(courseTitles, checkedCourses, (dialog, which, isChecked) -> {
                        String title = allCourses.get(which).getTitle();
                        if (isChecked) {
                            if (!editTeacherCourses.contains(title)) editTeacherCourses.add(title);
                        } else {
                            editTeacherCourses.remove(title);
                        }
                    })
                    .setPositiveButton("OK", (dialog, which) -> {
                        dialogBinding.btnTeacherSelectCourses.setText(editTeacherCourses.isEmpty() ? "Choose Course(s)..." : TextUtils.join(", ", editTeacherCourses));
                    })
                    .show();
        });

        if (user.isTeacher()) {
            dialogBinding.rbAdminRegTeacher.setChecked(true);
            dialogBinding.layoutStudentRegFields.setVisibility(View.GONE);
            dialogBinding.layoutTeacherRegFields.setVisibility(View.VISIBLE);
        } else {
            dialogBinding.rbAdminRegStudent.setChecked(true);
            dialogBinding.layoutStudentRegFields.setVisibility(View.VISIBLE);
            dialogBinding.layoutTeacherRegFields.setVisibility(View.GONE);
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Edit User Details")
                .setView(dialogBinding.getRoot())
                .setPositiveButton("Update User", null)
                .setNegativeButton("Cancel", null)
                .create();

        dialog.show();

        Button updateBtn = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        if (updateBtn != null) {
            updateBtn.setOnClickListener(v -> {
                String userCode = dialogBinding.etAdminRegCode.getText() != null ? dialogBinding.etAdminRegCode.getText().toString().trim() : "";
                String name = dialogBinding.etAdminRegName.getText() != null ? dialogBinding.etAdminRegName.getText().toString().trim() : "";
                String email = dialogBinding.etAdminRegEmail.getText() != null ? dialogBinding.etAdminRegEmail.getText().toString().trim() : "";

                if (TextUtils.isEmpty(userCode) || TextUtils.isEmpty(name) || TextUtils.isEmpty(email)) {
                    Toast.makeText(this, "User ID, Name, and Email required.", Toast.LENGTH_SHORT).show();
                    return;
                }

                user.setUserCodeId(userCode);
                user.setName(name);
                user.setEmail(email);

                String newRole = dialogBinding.rbAdminRegTeacher.isChecked() ? User.ROLE_TEACHER : User.ROLE_STUDENT;
                user.setRole(newRole);

                if (User.ROLE_STUDENT.equalsIgnoreCase(newRole)) {
                    Department selectedDept = (Department) dialogBinding.spinnerRegDept.getSelectedItem();
                    if (selectedDept != null) {
                        user.setDepartment(selectedDept.getCode());
                        int selectedYear = dialogBinding.spinnerRegYear.getSelectedItemPosition() + 1;
                        user.setAcademicYear(selectedYear);

                        List<Course> autoCourses = dbHelper.getCoursesByDeptAndYear(selectedDept.getCode(), selectedYear);
                        List<String> courseNames = new ArrayList<>();
                        for (Course c : autoCourses) {
                            courseNames.add(c.getTitle());
                        }
                        user.setCourse(TextUtils.join(", ", courseNames));
                    }
                } else {
                    user.setDepartment(editTeacherDepts.isEmpty() ? "General" : TextUtils.join(", ", editTeacherDepts));
                    user.setCourse(editTeacherCourses.isEmpty() ? "All" : TextUtils.join(", ", editTeacherCourses));
                }

                if (dbHelper.updateUser(user)) {
                    Toast.makeText(this, "User updated successfully!", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                    loadCurrentTab();
                } else {
                    Toast.makeText(this, "Failed to update user.", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void confirmDeleteUser(User user) {
        new AlertDialog.Builder(this)
                .setTitle("Delete User")
                .setMessage("Are you sure you want to delete user '" + user.getName() + "'?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    if (dbHelper.deleteUser(user.getId())) {
                        Toast.makeText(this, "User deleted", Toast.LENGTH_SHORT).show();
                        loadCurrentTab();
                    } else {
                        Toast.makeText(this, "Failed to delete user", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}

package com.example.onlineexaminationsystem;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Patterns;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.onlineexaminationsystem.adapter.ExamAdapter;
import com.example.onlineexaminationsystem.database.DatabaseHelper;
import com.example.onlineexaminationsystem.databinding.ActivityAdminDashboardBinding;
import com.example.onlineexaminationsystem.databinding.DialogManageCoursesBinding;
import com.example.onlineexaminationsystem.databinding.DialogManageDeptsBinding;
import com.example.onlineexaminationsystem.databinding.DialogRegisterUserBinding;
import com.example.onlineexaminationsystem.model.Course;
import com.example.onlineexaminationsystem.model.Department;
import com.example.onlineexaminationsystem.model.Exam;
import com.example.onlineexaminationsystem.model.User;
import com.example.onlineexaminationsystem.utils.SessionManager;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;

public class AdminDashboardActivity extends AppCompatActivity {

    private ActivityAdminDashboardBinding binding;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private User currentUser;
    private ExamAdapter examAdapter;
    private boolean adminDashboard;

    private final List<String> selectedTeacherDeptList = new ArrayList<>();
    private final List<String> selectedTeacherCourseList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAdminDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);
        currentUser = sessionManager.getUserDetails(dbHelper);

        if (currentUser == null || currentUser.isStudent()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }
        adminDashboard = currentUser.isAdmin();

        binding.tvAdminWelcome.setText(getString(R.string.welcome_user, currentUser.getName()));
        if (currentUser.isAdmin()) {
            binding.tvAdminSubRole.setText(R.string.admin_dashboard_subtitle);
            binding.tvExamsSectionTitle.setText(R.string.all_exams);
        } else {
            binding.tvAdminSubRole.setText(R.string.teacher_dashboard_subtitle);
            binding.tvExamsSectionTitle.setText(R.string.teacher_exams);
        }

        binding.btnAdminLogout.setOnClickListener(v -> confirmLogout());
        binding.btnAdminSettings.setOnClickListener(v -> startActivity(new Intent(this, SettingsActivity.class)));

        binding.cardStudentResults.setOnClickListener(v -> {
            if (currentUser != null && currentUser.isTeacher()) {
                startActivity(new Intent(AdminDashboardActivity.this, TeacherStudentTrackerActivity.class));
            } else {
                startActivity(new Intent(AdminDashboardActivity.this, StudentResultsActivity.class));
            }
        });

        if (currentUser.isAdmin()) {
            // Admin hides Create Exam card (Requirement 2)
            binding.cardCreateExam.setVisibility(View.GONE);

            binding.cardRegisterUser.setVisibility(View.VISIBLE);
            binding.cardManageDepts.setVisibility(View.VISIBLE);
            binding.cardManageCourses.setVisibility(View.VISIBLE);
            binding.cardManageTeachers.setVisibility(View.VISIBLE);
            binding.cardManageStudents.setVisibility(View.VISIBLE);
            binding.layoutExamSection.setVisibility(View.GONE);
            binding.layoutAdminActionColumns.setVisibility(View.VISIBLE);
            binding.layoutTeacherActions.setVisibility(View.GONE);

            binding.cardRegisterUser.setOnClickListener(v -> openUserManagement(4));
            binding.cardManageDepts.setOnClickListener(v -> openUserManagement(0));
            binding.cardManageCourses.setOnClickListener(v -> openUserManagement(1));
            binding.cardManageTeachers.setOnClickListener(v -> openUserManagement(2));
            binding.cardManageStudents.setOnClickListener(v -> openUserManagement(3));

        } else {
            // Teacher View
            binding.layoutAdminActionColumns.setVisibility(View.GONE);
            binding.layoutTeacherActions.setVisibility(View.VISIBLE);
            android.view.ViewGroup academicActions =
                    (android.view.ViewGroup) binding.cardCreateExam.getParent();
            academicActions.removeView(binding.cardCreateExam);
            android.view.ViewGroup resultsActions =
                    (android.view.ViewGroup) binding.cardStudentResults.getParent();
            resultsActions.removeView(binding.cardStudentResults);
            LinearLayout.LayoutParams createActionParams = new LinearLayout.LayoutParams(
                    0, android.view.ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            int cardMargin = (int) (3 * getResources().getDisplayMetrics().density + 0.5f);
            createActionParams.setMargins(cardMargin, 0, cardMargin, 0);
            LinearLayout.LayoutParams resultsActionParams = new LinearLayout.LayoutParams(
                    0, android.view.ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            resultsActionParams.setMargins(cardMargin, 0, cardMargin, 0);
            binding.layoutTeacherActions.addView(binding.cardCreateExam, createActionParams);
            binding.layoutTeacherActions.addView(binding.cardStudentResults, resultsActionParams);
            binding.cardCreateExam.setVisibility(View.VISIBLE);
            binding.cardCreateExam.setOnClickListener(v -> showTeacherCoursePicker());

            binding.cardRegisterUser.setVisibility(View.GONE);
            binding.cardManageDepts.setVisibility(View.GONE);
            binding.cardManageCourses.setVisibility(View.GONE);
            binding.cardManageTeachers.setVisibility(View.GONE);
            binding.cardManageStudents.setVisibility(View.GONE);
            binding.layoutExamSection.setVisibility(View.GONE);
        }

        setupRecyclerView();
    }

    @Override
    protected void onResume() {
        super.onResume();
        User refreshedUser = sessionManager.getUserDetails(dbHelper);
        if (refreshedUser == null || refreshedUser.isStudent()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }
        if (refreshedUser.isAdmin() != adminDashboard) {
            recreate();
            return;
        }
        currentUser = refreshedUser;
        binding.tvAdminWelcome.setText(getString(R.string.welcome_user, currentUser.getName()));
        loadExams();
    }

    private void openUserManagement(int tab) {
        Intent intent = new Intent(this, SystemManagementActivity.class);
        intent.putExtra("initial_tab", tab);
        startActivity(intent);
    }

    private void setupRecyclerView() {
        examAdapter = new ExamAdapter(new ExamAdapter.OnExamClickListener() {
            @Override
            public void onExamClick(Exam exam) {
                Intent intent = new Intent(AdminDashboardActivity.this, ManageQuestionsActivity.class);
                intent.putExtra("EXAM_ID", exam.getId());
                startActivity(intent);
            }

            @Override
            public void onEditClick(Exam exam) {
                if (currentUser.isTeacher() && exam.getCourse() != null && exam.getCourse().contains(",")) {
                    showTeacherCoursePicker(exam);
                    return;
                }
                Intent intent = new Intent(AdminDashboardActivity.this, CreateExamActivity.class);
                intent.putExtra("EDIT_EXAM_ID", exam.getId());
                if (currentUser.isTeacher() && exam.getCourse() != null && !exam.getCourse().contains(",")) {
                    intent.putExtra(CreateExamActivity.EXTRA_SELECTED_COURSE, exam.getCourse());
                }
                startActivity(intent);
            }

            @Override
            public void onDeleteClick(Exam exam) {
                confirmDeleteExam(exam);
            }
        }, true, dbHelper, currentUser);

        binding.rvAdminExams.setLayoutManager(new LinearLayoutManager(this));
        binding.rvAdminExams.setAdapter(examAdapter);

        binding.etExamSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                examAdapter.filter(s != null ? s.toString() : "");
                binding.tvAdminEmptyExams.setText(s == null || s.length() == 0
                        ? getString(R.string.no_exams_available)
                        : getString(R.string.no_exams_search_match));
                binding.tvAdminEmptyExams.setVisibility(examAdapter.getItemCount() == 0 ? View.VISIBLE : View.GONE);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void showTeacherCoursePicker() {
        showTeacherCoursePicker(null);
    }

    private void showTeacherCoursePicker(Exam examToEdit) {
        List<String> assignedCourses = currentUser.getCourseList();
        List<Course> courses = new ArrayList<>();
        List<String> examCourses = new ArrayList<>();
        if (examToEdit != null && examToEdit.getCourse() != null) {
            for (String name : examToEdit.getCourse().split(",")) {
                examCourses.add(name.trim());
            }
        }
        for (String assignedCourse : assignedCourses) {
            Course course = dbHelper.getCourseByTitle(assignedCourse);
            if (course != null && dbHelper.isCourseAssignedToTeacher(currentUser, course) &&
                    (examToEdit == null || matchesCourse(course, examCourses))) {
                boolean alreadyAdded = false;
                for (Course existing : courses) {
                    if (existing.getId() == course.getId()) {
                        alreadyAdded = true;
                        break;
                    }
                }
                if (!alreadyAdded) courses.add(course);
            }
        }

        if (courses.isEmpty()) {
            Toast.makeText(this, "No valid assigned courses found. Contact the administrator.", Toast.LENGTH_LONG).show();
            return;
        }

        String[] courseLabels = new String[courses.size()];
        for (int i = 0; i < courses.size(); i++) {
            Course course = courses.get(i);
            courseLabels[i] = course.getTitle() + " | " + course.getCode() + " | Year " + course.getAcademicYear();
        }

        if (courses.size() == 1) {
            if (examToEdit == null) {
                startCreateExam(courses.get(0).getTitle());
            } else {
                startEditExam(examToEdit.getId(), courses.get(0).getTitle());
            }
            return;
        }

        new MaterialAlertDialogBuilder(this)
                .setTitle(examToEdit == null ? "Choose a course" : "Choose the exam course")
                .setItems(courseLabels, (dialog, which) -> {
                    String selectedCourse = courses.get(which).getTitle();
                    if (examToEdit == null) {
                        startCreateExam(selectedCourse);
                    } else {
                        startEditExam(examToEdit.getId(), selectedCourse);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void startCreateExam(String courseTitle) {
        Intent intent = new Intent(this, CreateExamActivity.class);
        intent.putExtra(CreateExamActivity.EXTRA_SELECTED_COURSE, courseTitle);
        startActivity(intent);
    }

    private void startEditExam(int examId, String courseTitle) {
        Intent intent = new Intent(this, CreateExamActivity.class);
        intent.putExtra("EDIT_EXAM_ID", examId);
        intent.putExtra(CreateExamActivity.EXTRA_SELECTED_COURSE, courseTitle);
        startActivity(intent);
    }

    private boolean matchesCourse(Course course, List<String> courseNames) {
        for (String courseName : courseNames) {
            Course examCourse = dbHelper.getCourseByTitle(courseName);
            if (examCourse != null && examCourse.getId() == course.getId()) return true;
        }
        return false;
    }

    private void loadExams() {
        List<Exam> exams;
        if (currentUser != null && currentUser.isAdmin()) {
            exams = dbHelper.getAllExams();
        } else if (currentUser != null) {
            exams = dbHelper.getExamsForTeacher(currentUser);
        } else {
            exams = dbHelper.getAllExams();
        }
        examAdapter.setExams(exams);
        boolean searching = binding.etExamSearch.getText() != null &&
                binding.etExamSearch.getText().length() > 0;
        binding.tvAdminEmptyExams.setText(searching
                ? "No exams match your search."
                : "No exams available.");
        binding.tvAdminEmptyExams.setVisibility(examAdapter.getItemCount() == 0 ? View.VISIBLE : View.GONE);
    }

    private void showRegisterUserDialog() {
        // Requirement 1: Check if department and course exist before allowing user/teacher registration!
        List<Department> depts = dbHelper.getAllDepartments();
        List<Course> allCourses = dbHelper.getAllCourses();

        if (depts.isEmpty() || allCourses.isEmpty()) {
            new AlertDialog.Builder(this)
                    .setTitle("Cannot Register Users")
                    .setMessage("Department and Course must be created first before registering Teachers or Students!")
                    .setPositiveButton("OK", null)
                    .show();
            return;
        }

        DialogRegisterUserBinding dialogBinding = DialogRegisterUserBinding.inflate(LayoutInflater.from(this));
        dialogBinding.tvSelectRoleLabel.setVisibility(View.GONE);
        selectedTeacherDeptList.clear();
        selectedTeacherCourseList.clear();

        // Populate Student Department Spinner
        ArrayAdapter<Department> deptAdapter = new ArrayAdapter<>(this, R.layout.item_spinner, depts);
        deptAdapter.setDropDownViewResource(R.layout.item_spinner_dropdown);
        dialogBinding.spinnerRegDept.setAdapter(deptAdapter);

        // Requirement 4: Academic Year Spinner limited to Selected Department's duration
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
                    ArrayAdapter<String> yearAdapter = new ArrayAdapter<>(AdminDashboardActivity.this, R.layout.item_spinner, yearsList);
                    yearAdapter.setDropDownViewResource(R.layout.item_spinner_dropdown);
                    dialogBinding.spinnerRegYear.setAdapter(yearAdapter);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // Toggle Student vs Teacher view
        dialogBinding.rgAdminRegRole.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbAdminRegStudent) {
                dialogBinding.layoutStudentRegFields.setVisibility(View.VISIBLE);
                dialogBinding.layoutTeacherRegFields.setVisibility(View.GONE);
            } else {
                dialogBinding.layoutStudentRegFields.setVisibility(View.GONE);
                dialogBinding.layoutTeacherRegFields.setVisibility(View.VISIBLE);
            }
        });

        // Multi-Department selection for Teacher (Requirement additional command)
        dialogBinding.btnTeacherSelectDepts.setOnClickListener(v -> {
            String[] deptNames = new String[depts.size()];
            boolean[] checkedItems = new boolean[depts.size()];
            for (int i = 0; i < depts.size(); i++) {
                deptNames[i] = depts.get(i).getName() + " (" + depts.get(i).getCode() + ")";
                checkedItems[i] = selectedTeacherDeptList.contains(depts.get(i).getCode());
            }

            new AlertDialog.Builder(AdminDashboardActivity.this)
                    .setTitle("Select Assigned Department(s)")
                    .setMultiChoiceItems(deptNames, checkedItems, (dialog, which, isChecked) -> {
                        String code = depts.get(which).getCode();
                        if (isChecked) {
                            if (!selectedTeacherDeptList.contains(code)) selectedTeacherDeptList.add(code);
                        } else {
                            selectedTeacherDeptList.remove(code);
                        }
                    })
                    .setPositiveButton("OK", (dialog, which) -> {
                        if (selectedTeacherDeptList.isEmpty()) {
                            dialogBinding.btnTeacherSelectDepts.setText("Choose Department(s)...");
                        } else {
                            dialogBinding.btnTeacherSelectDepts.setText(TextUtils.join(", ", selectedTeacherDeptList));
                        }
                    })
                    .show();
        });

        // Multi-Course selection for Teacher (Requirement additional command)
        dialogBinding.btnTeacherSelectCourses.setOnClickListener(v -> {
            List<Course> filteredCourses = new ArrayList<>();
            if (selectedTeacherDeptList.isEmpty()) {
                filteredCourses.addAll(allCourses);
            } else {
                for (Course c : allCourses) {
                    if (selectedTeacherDeptList.contains(c.getDepartmentCode())) {
                        filteredCourses.add(c);
                    }
                }
            }

            if (filteredCourses.isEmpty()) {
                Toast.makeText(AdminDashboardActivity.this, "No courses found for selected department(s).", Toast.LENGTH_SHORT).show();
                return;
            }

            String[] courseTitles = new String[filteredCourses.size()];
            boolean[] checkedItems = new boolean[filteredCourses.size()];
            for (int i = 0; i < filteredCourses.size(); i++) {
                courseTitles[i] = filteredCourses.get(i).getTitle() + " (" + filteredCourses.get(i).getCode() + ")";
                checkedItems[i] = selectedTeacherCourseList.contains(filteredCourses.get(i).getTitle());
            }

            new AlertDialog.Builder(AdminDashboardActivity.this)
                    .setTitle("Select Assigned Course(s)")
                    .setMultiChoiceItems(courseTitles, checkedItems, (dialog, which, isChecked) -> {
                        String title = filteredCourses.get(which).getTitle();
                        if (isChecked) {
                            if (!selectedTeacherCourseList.contains(title)) selectedTeacherCourseList.add(title);
                        } else {
                            selectedTeacherCourseList.remove(title);
                        }
                    })
                    .setPositiveButton("OK", (dialog, which) -> {
                        if (selectedTeacherCourseList.isEmpty()) {
                            dialogBinding.btnTeacherSelectCourses.setText("Choose Course(s)...");
                        } else {
                            dialogBinding.btnTeacherSelectCourses.setText(TextUtils.join(", ", selectedTeacherCourseList));
                        }
                    })
                    .show();
        });

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Register User (Admin)")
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
                    Toast.makeText(AdminDashboardActivity.this, "User ID, Name, and Email are required.", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    dialogBinding.etAdminRegEmail.setError("Enter a valid email address (example: name@example.com)");
                    return;
                }
                dialogBinding.etAdminRegEmail.setError(null);

                if (dbHelper.checkUserExists(email)) {
                    Toast.makeText(AdminDashboardActivity.this, "Email already exists in system.", Toast.LENGTH_LONG).show();
                    return;
                }

                if (dbHelper.checkUserCodeExists(userCode)) {
                    Toast.makeText(AdminDashboardActivity.this, "User ID already exists in system.", Toast.LENGTH_LONG).show();
                    return;
                }

                String role = dialogBinding.rbAdminRegTeacher.isChecked() ? User.ROLE_TEACHER : User.ROLE_STUDENT;
                String deptStr = "";
                String courseStr = "";
                int selectedYear = 1;

                if (User.ROLE_STUDENT.equalsIgnoreCase(role)) {
                    Department selectedDept = (Department) dialogBinding.spinnerRegDept.getSelectedItem();
                    if (selectedDept == null) {
                        Toast.makeText(AdminDashboardActivity.this, "Please select a department.", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    deptStr = selectedDept.getCode();
                    selectedYear = dialogBinding.spinnerRegYear.getSelectedItemPosition() + 1;

                    // Requirement 6: Automatically assign courses for student's department and academic year!
                    List<Course> autoCourses = dbHelper.getCoursesByDeptAndYear(deptStr, selectedYear);
                    List<String> courseNames = new ArrayList<>();
                    for (Course c : autoCourses) {
                        courseNames.add(c.getTitle());
                    }
                    courseStr = TextUtils.join(", ", courseNames);

                } else {
                    // Teacher
                    if (selectedTeacherDeptList.isEmpty() || selectedTeacherCourseList.isEmpty()) {
                        Toast.makeText(AdminDashboardActivity.this, "Please assign at least one department and course to the teacher.", Toast.LENGTH_LONG).show();
                        return;
                    }
                    deptStr = TextUtils.join(", ", selectedTeacherDeptList);
                    courseStr = TextUtils.join(", ", selectedTeacherCourseList);
                }

                User newUser = new User(userCode, name, email, "123456", role, deptStr, courseStr,
                        valueOf(dialogBinding.etAdminRegPhone), valueOrDefault(valueOf(dialogBinding.etAdminRegGender), "Not specified"), selectedYear);

                boolean success = dbHelper.registerUser(newUser);
                if (success) {
                    Toast.makeText(AdminDashboardActivity.this, "User registered! Default password: 123456", Toast.LENGTH_LONG).show();
                    dialog.dismiss();
                } else {
                    Toast.makeText(AdminDashboardActivity.this, "Failed to register user.", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    // --- DEPARTMENT MANAGEMENT (List, Edit, Delete, Add) ---
    private void showManageDeptsDialog() {
        List<Department> currentDepts = dbHelper.getAllDepartments();

        ScrollView scrollView = new ScrollView(this);
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(32, 24, 32, 24);
        scrollView.addView(container);

        Button btnAddNew = new Button(this);
        btnAddNew.setText("Add Department");
        btnAddNew.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.primary));
        btnAddNew.setTextColor(ContextCompat.getColor(this, R.color.white));
        container.addView(btnAddNew);

        TextView tvTitle = new TextView(this);
        tvTitle.setText("Existing Departments:");
        tvTitle.setTextSize(16);
        tvTitle.setTypeface(null, android.graphics.Typeface.BOLD);
        tvTitle.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
        tvTitle.setPadding(0, 16, 0, 8);
        container.addView(tvTitle);

        if (currentDepts.isEmpty()) {
            TextView tvEmpty = new TextView(this);
            tvEmpty.setText("No departments registered yet.");
            tvEmpty.setPadding(0, 8, 0, 8);
            tvEmpty.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
            container.addView(tvEmpty);
        } else {
            for (Department d : currentDepts) {
                LinearLayout row = new LinearLayout(this);
                row.setOrientation(LinearLayout.VERTICAL);
                row.setPadding(16, 16, 16, 16);
                row.setBackground(ContextCompat.getDrawable(this, R.drawable.bg_option_default));

                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                lp.setMargins(0, 8, 0, 8);
                row.setLayoutParams(lp);

                TextView tvDeptInfo = new TextView(this);
                tvDeptInfo.setText(d.getName() + " (" + d.getCode() + ") - " + d.getYearsDuration() + " years");
                tvDeptInfo.setTextSize(15);
                tvDeptInfo.setTypeface(null, android.graphics.Typeface.BOLD);
                tvDeptInfo.setTextColor(ContextCompat.getColor(this, R.color.text_primary));

                LinearLayout actionsRow = new LinearLayout(this);
                actionsRow.setOrientation(LinearLayout.HORIZONTAL);
                actionsRow.setPadding(0, 8, 0, 0);

                Button btnEdit = new Button(this, null, android.R.attr.borderlessButtonStyle);
                btnEdit.setText("Edit");
                btnEdit.setTextColor(ContextCompat.getColor(this, R.color.primary));
                btnEdit.setOnClickListener(v -> showEditDeptDialog(d));

                Button btnDelete = new Button(this, null, android.R.attr.borderlessButtonStyle);
                btnDelete.setText("Delete");
                btnDelete.setTextColor(ContextCompat.getColor(this, R.color.fail_red));
                btnDelete.setOnClickListener(v -> confirmDeleteDept(d));

                actionsRow.addView(btnEdit);
                actionsRow.addView(btnDelete);

                row.addView(tvDeptInfo);
                row.addView(actionsRow);
                container.addView(row);
            }
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Manage Departments")
                .setView(scrollView)
                .setNegativeButton("Close", null)
                .create();

        btnAddNew.setOnClickListener(v -> {
            dialog.dismiss();
            showAddDeptDialog();
        });

        dialog.show();
    }

    private void showAddDeptDialog() {
        DialogManageDeptsBinding deptBinding = DialogManageDeptsBinding.inflate(LayoutInflater.from(this));

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Add New Department")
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

                int yearsDuration = 4;
                int checkedRbId = deptBinding.rgDeptYears.getCheckedRadioButtonId();
                if (checkedRbId == R.id.rbYears5) yearsDuration = 5;
                else if (checkedRbId == R.id.rbYears6) yearsDuration = 6;
                else if (checkedRbId == R.id.rbYears7) yearsDuration = 7;

                if (TextUtils.isEmpty(code) || TextUtils.isEmpty(name)) {
                    Toast.makeText(AdminDashboardActivity.this, "Code and Name are required.", Toast.LENGTH_SHORT).show();
                    return;
                }

                Department d = new Department(code, name, yearsDuration);
                boolean success = dbHelper.addDepartment(d);
                if (success) {
                    Toast.makeText(AdminDashboardActivity.this, "Department added!", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                    showManageDeptsDialog();
                } else {
                    Toast.makeText(AdminDashboardActivity.this, "Department code already exists.", Toast.LENGTH_SHORT).show();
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
                .setPositiveButton("Update", null)
                .setNegativeButton("Cancel", null)
                .create();

        dialog.show();

        Button updateBtn = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        if (updateBtn != null) {
            updateBtn.setOnClickListener(v -> {
                String code = deptBinding.etDeptCode.getText() != null ? deptBinding.etDeptCode.getText().toString().trim() : "";
                String name = deptBinding.etDeptName.getText() != null ? deptBinding.etDeptName.getText().toString().trim() : "";

                int yearsDuration = 4;
                int checkedRbId = deptBinding.rgDeptYears.getCheckedRadioButtonId();
                if (checkedRbId == R.id.rbYears5) yearsDuration = 5;
                else if (checkedRbId == R.id.rbYears6) yearsDuration = 6;
                else if (checkedRbId == R.id.rbYears7) yearsDuration = 7;

                if (TextUtils.isEmpty(code) || TextUtils.isEmpty(name)) {
                    Toast.makeText(AdminDashboardActivity.this, "Code and Name are required.", Toast.LENGTH_SHORT).show();
                    return;
                }

                dept.setCode(code);
                dept.setName(name);
                dept.setYearsDuration(yearsDuration);

                boolean success = dbHelper.updateDepartment(dept);
                if (success) {
                    Toast.makeText(AdminDashboardActivity.this, "Department updated!", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                    showManageDeptsDialog();
                } else {
                    Toast.makeText(AdminDashboardActivity.this, "Failed to update department.", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void confirmDeleteDept(Department dept) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Department")
                .setMessage("Are you sure you want to delete department '" + dept.getName() + "'?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    boolean success = dbHelper.deleteDepartment(dept.getId());
                    if (success) {
                        Toast.makeText(AdminDashboardActivity.this, "Department deleted!", Toast.LENGTH_SHORT).show();
                        showManageDeptsDialog();
                    } else {
                        Toast.makeText(AdminDashboardActivity.this, "Failed to delete department.", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // --- COURSE MANAGEMENT (List, Edit, Delete, Add) ---
    private void showManageCoursesDialog() {
        List<Course> currentCourses = dbHelper.getAllCourses();

        ScrollView scrollView = new ScrollView(this);
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(32, 24, 32, 24);
        scrollView.addView(container);

        Button btnAddNew = new Button(this);
        btnAddNew.setText("Add Course");
        btnAddNew.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.primary));
        btnAddNew.setTextColor(ContextCompat.getColor(this, R.color.white));
        container.addView(btnAddNew);

        TextView tvTitle = new TextView(this);
        tvTitle.setText("Existing Courses:");
        tvTitle.setTextSize(16);
        tvTitle.setTypeface(null, android.graphics.Typeface.BOLD);
        tvTitle.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
        tvTitle.setPadding(0, 16, 0, 8);
        container.addView(tvTitle);

        if (currentCourses.isEmpty()) {
            TextView tvEmpty = new TextView(this);
            tvEmpty.setText("No courses registered yet.");
            tvEmpty.setPadding(0, 8, 0, 8);
            tvEmpty.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
            container.addView(tvEmpty);
        } else {
            for (Course c : currentCourses) {
                LinearLayout row = new LinearLayout(this);
                row.setOrientation(LinearLayout.VERTICAL);
                row.setPadding(16, 16, 16, 16);
                row.setBackground(ContextCompat.getDrawable(this, R.drawable.bg_option_default));

                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                lp.setMargins(0, 8, 0, 8);
                row.setLayoutParams(lp);

                TextView tvCourseInfo = new TextView(this);
                String deptNames = resolveDepartmentNames(c.getDepartmentCode(), dbHelper.getAllDepartments());
                tvCourseInfo.setText(c.getTitle() + " (" + c.getCode() + ")\nDepartment: " + deptNames + " | Year " + c.getAcademicYear());
                tvCourseInfo.setTextSize(15);
                tvCourseInfo.setTypeface(null, android.graphics.Typeface.BOLD);
                tvCourseInfo.setTextColor(ContextCompat.getColor(this, R.color.text_primary));

                LinearLayout actionsRow = new LinearLayout(this);
                actionsRow.setOrientation(LinearLayout.HORIZONTAL);
                actionsRow.setPadding(0, 8, 0, 0);

                Button btnEdit = new Button(this, null, android.R.attr.borderlessButtonStyle);
                btnEdit.setText("Edit");
                btnEdit.setTextColor(ContextCompat.getColor(this, R.color.primary));
                btnEdit.setOnClickListener(v -> showEditCourseDialog(c));

                Button btnDelete = new Button(this, null, android.R.attr.borderlessButtonStyle);
                btnDelete.setText("Delete");
                btnDelete.setTextColor(ContextCompat.getColor(this, R.color.fail_red));
                btnDelete.setOnClickListener(v -> confirmDeleteCourse(c));

                actionsRow.addView(btnEdit);
                actionsRow.addView(btnDelete);

                row.addView(tvCourseInfo);
                row.addView(actionsRow);
                container.addView(row);
            }
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Manage Courses")
                .setView(scrollView)
                .setNegativeButton("Close", null)
                .create();

        btnAddNew.setOnClickListener(v -> {
            dialog.dismiss();
            showAddCourseDialog();
        });

        dialog.show();
    }

    private void showAddCourseDialog() {
        List<Department> depts = dbHelper.getAllDepartments();
        if (depts.isEmpty()) {
            Toast.makeText(this, "Please add at least one Department before creating Courses.", Toast.LENGTH_LONG).show();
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

        // Academic Year Spinner (Years 1 to 7)
        List<String> yearsList = new ArrayList<>();
        for (int i = 1; i <= 7; i++) {
            yearsList.add("Year " + i);
        }
        ArrayAdapter<String> yearAdapter = new ArrayAdapter<>(AdminDashboardActivity.this, R.layout.item_spinner, yearsList);
        yearAdapter.setDropDownViewResource(R.layout.item_spinner_dropdown);
        courseBinding.spinnerCourseYear.setAdapter(yearAdapter);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Add New Course")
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
                int selectedYear = courseBinding.spinnerCourseYear.getSelectedItemPosition() + 1;

                List<String> selectedDepts = new ArrayList<>();
                for (android.widget.CheckBox cb : deptCheckBoxes) {
                    if (cb.isChecked()) {
                        selectedDepts.add((String) cb.getTag());
                    }
                }

                if (TextUtils.isEmpty(code) || TextUtils.isEmpty(title) || selectedDepts.isEmpty()) {
                    Toast.makeText(AdminDashboardActivity.this, "Please fill in course title, code, and select at least one department.", Toast.LENGTH_SHORT).show();
                    return;
                }

                String deptStr = TextUtils.join(", ", selectedDepts);
                Course c = new Course(code, title, deptStr, selectedYear);
                boolean success = dbHelper.addCourse(c);
                if (success) {
                    Toast.makeText(AdminDashboardActivity.this, "Course added!", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                    showManageCoursesDialog();
                } else {
                    Toast.makeText(AdminDashboardActivity.this, "Course code already exists.", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void showEditCourseDialog(Course course) {
        List<Department> depts = dbHelper.getAllDepartments();
        DialogManageCoursesBinding courseBinding = DialogManageCoursesBinding.inflate(LayoutInflater.from(this));
        courseBinding.etCourseCode.setText(course.getCode());
        courseBinding.etCourseTitle.setText(course.getTitle());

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

        // Academic Year Spinner (Years 1 to 7)
        List<String> yearsList = new ArrayList<>();
        for (int i = 1; i <= 7; i++) {
            yearsList.add("Year " + i);
        }
        ArrayAdapter<String> yearAdapter = new ArrayAdapter<>(AdminDashboardActivity.this, R.layout.item_spinner, yearsList);
        yearAdapter.setDropDownViewResource(R.layout.item_spinner_dropdown);
        courseBinding.spinnerCourseYear.setAdapter(yearAdapter);
        if (course.getAcademicYear() >= 1 && course.getAcademicYear() <= 7) {
            courseBinding.spinnerCourseYear.setSelection(course.getAcademicYear() - 1);
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Edit Course")
                .setView(courseBinding.getRoot())
                .setPositiveButton("Update", null)
                .setNegativeButton("Cancel", null)
                .create();

        dialog.show();

        Button updateBtn = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        if (updateBtn != null) {
            updateBtn.setOnClickListener(v -> {
                String code = courseBinding.etCourseCode.getText() != null ? courseBinding.etCourseCode.getText().toString().trim() : "";
                String title = courseBinding.etCourseTitle.getText() != null ? courseBinding.etCourseTitle.getText().toString().trim() : "";
                int selectedYear = courseBinding.spinnerCourseYear.getSelectedItemPosition() + 1;

                List<String> selectedDepts = new ArrayList<>();
                for (android.widget.CheckBox cb : deptCheckBoxes) {
                    if (cb.isChecked()) {
                        selectedDepts.add((String) cb.getTag());
                    }
                }

                if (TextUtils.isEmpty(code) || TextUtils.isEmpty(title) || selectedDepts.isEmpty()) {
                    Toast.makeText(AdminDashboardActivity.this, "Please fill in course title, code, and select at least one department.", Toast.LENGTH_SHORT).show();
                    return;
                }

                course.setCode(code);
                course.setTitle(title);
                course.setDepartmentCode(TextUtils.join(", ", selectedDepts));
                course.setAcademicYear(selectedYear);

                boolean success = dbHelper.updateCourse(course);
                if (success) {
                    Toast.makeText(AdminDashboardActivity.this, "Course updated!", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                    showManageCoursesDialog();
                } else {
                    Toast.makeText(AdminDashboardActivity.this, "Failed to update course.", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void confirmDeleteCourse(Course course) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Course")
                .setMessage("Are you sure you want to delete course '" + course.getTitle() + "'?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    boolean success = dbHelper.deleteCourse(course.getId());
                    if (success) {
                        Toast.makeText(AdminDashboardActivity.this, "Course deleted!", Toast.LENGTH_SHORT).show();
                        showManageCoursesDialog();
                    } else {
                        Toast.makeText(AdminDashboardActivity.this, "Failed to delete course.", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // Teacher Management & Status Tracker Dialog (Requirement 2, 3, 10 + EDIT/DELETE)
    private void showTeachersManagementDialog() {
        List<User> teachers = dbHelper.getUsersByRole(User.ROLE_TEACHER);

        ScrollView scrollView = new ScrollView(this);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(32, 24, 32, 24);
        scrollView.addView(layout);

        Button btnAddNew = new Button(this);
        btnAddNew.setText("Register Teacher");
        btnAddNew.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.primary));
        btnAddNew.setTextColor(ContextCompat.getColor(this, R.color.white));
        layout.addView(btnAddNew);

        if (teachers.isEmpty()) {
            TextView tvEmpty = new TextView(this);
            tvEmpty.setText("No teachers registered yet.");
            tvEmpty.setPadding(0, 16, 0, 16);
            tvEmpty.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
            layout.addView(tvEmpty);
        } else {
            for (User t : teachers) {
                LinearLayout row = new LinearLayout(this);
                row.setOrientation(LinearLayout.VERTICAL);
                row.setPadding(16, 16, 16, 16);
                row.setBackground(ContextCompat.getDrawable(this, R.drawable.bg_option_default));

                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                lp.setMargins(0, 8, 0, 8);
                row.setLayoutParams(lp);

                TextView tvName = new TextView(this);
                tvName.setText(t.getName() + " (ID: " + t.getUserCodeId() + ")");
                tvName.setTextSize(16);
                tvName.setTypeface(null, android.graphics.Typeface.BOLD);
                tvName.setTextColor(ContextCompat.getColor(this, R.color.text_primary));

                TextView tvDetails = new TextView(this);
                tvDetails.setText("Email: " + t.getEmail() + "\nDept(s): " + t.getDepartment() + "\nCourse(s): " + t.getCourse());
                tvDetails.setTextSize(13);
                tvDetails.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));

                // Teacher Status Tracker Badge (Requirement 3)
                TextView tvStatus = new TextView(this);
                boolean createdExam = dbHelper.hasTeacherCreatedAnyExam(t.getId());
                if (createdExam) {
                    tvStatus.setText("Exam(s) created");
                    tvStatus.setTextColor(ContextCompat.getColor(this, R.color.pass_green));
                } else {
                    tvStatus.setText("No exam created");
                    tvStatus.setTextColor(ContextCompat.getColor(this, R.color.fail_red));
                }
                tvStatus.setTextSize(12);

                LinearLayout actionsRow = new LinearLayout(this);
                actionsRow.setOrientation(LinearLayout.HORIZONTAL);
                actionsRow.setPadding(0, 8, 0, 0);

                Button btnEdit = new Button(this, null, android.R.attr.borderlessButtonStyle);
                btnEdit.setText("Edit Teacher");
                btnEdit.setTextColor(ContextCompat.getColor(this, R.color.primary));
                btnEdit.setOnClickListener(v -> showEditUserDialog(t));

                Button btnDelete = new Button(this, null, android.R.attr.borderlessButtonStyle);
                btnDelete.setText("Delete");
                btnDelete.setTextColor(ContextCompat.getColor(this, R.color.fail_red));
                btnDelete.setOnClickListener(v -> confirmDeleteUser(t));

                actionsRow.addView(btnEdit);
                actionsRow.addView(btnDelete);

                row.addView(tvName);
                row.addView(tvDetails);
                row.addView(tvStatus);
                row.addView(actionsRow);
                layout.addView(row);
            }
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Teacher Tracker & Management")
                .setView(scrollView)
                .setNegativeButton("Close", null)
                .create();

        btnAddNew.setOnClickListener(v -> {
            dialog.dismiss();
            showRegisterUserDialog();
        });

        dialog.show();
    }

    // Student Management & Status Tracker Dialog (Requirement 2, 10 + EDIT/DELETE)
    private void showStudentsManagementDialog() {
        List<User> students = dbHelper.getUsersByRole(User.ROLE_STUDENT);

        ScrollView scrollView = new ScrollView(this);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(32, 24, 32, 24);
        scrollView.addView(layout);

        Button btnAddNew = new Button(this);
        btnAddNew.setText("Register Student");
        btnAddNew.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.primary));
        btnAddNew.setTextColor(ContextCompat.getColor(this, R.color.white));
        layout.addView(btnAddNew);

        if (students.isEmpty()) {
            TextView tvEmpty = new TextView(this);
            tvEmpty.setText("No students registered yet.");
            tvEmpty.setPadding(0, 16, 0, 16);
            tvEmpty.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
            layout.addView(tvEmpty);
        } else {
            for (User s : students) {
                LinearLayout row = new LinearLayout(this);
                row.setOrientation(LinearLayout.VERTICAL);
                row.setPadding(16, 16, 16, 16);
                row.setBackground(ContextCompat.getDrawable(this, R.drawable.bg_option_default));

                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                lp.setMargins(0, 8, 0, 8);
                row.setLayoutParams(lp);

                TextView tvName = new TextView(this);
                tvName.setText(s.getName() + " (ID: " + s.getUserCodeId() + ")");
                tvName.setTextSize(16);
                tvName.setTypeface(null, android.graphics.Typeface.BOLD);
                tvName.setTextColor(ContextCompat.getColor(this, R.color.text_primary));

                TextView tvDetails = new TextView(this);
                tvDetails.setText("Email: " + s.getEmail() + " | Dept: " + s.getDepartment() + " | Year " + s.getAcademicYear() +
                        "\nAuto-Assigned Courses: " + (s.getCourse() != null && !s.getCourse().isEmpty() ? s.getCourse() : "None"));
                tvDetails.setTextSize(13);
                tvDetails.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));

                // Student Status Tracker Badge
                TextView tvStatus = new TextView(this);
                boolean hasSubmitted = !dbHelper.getUserResults(s.getId()).isEmpty();
                if (hasSubmitted) {
                    tvStatus.setText("Submitted test(s)");
                    tvStatus.setTextColor(ContextCompat.getColor(this, R.color.pass_green));
                } else {
                    tvStatus.setText("Not taken yet");
                    tvStatus.setTextColor(ContextCompat.getColor(this, R.color.fail_red));
                }
                tvStatus.setTextSize(12);

                LinearLayout actionsRow = new LinearLayout(this);
                actionsRow.setOrientation(LinearLayout.HORIZONTAL);
                actionsRow.setPadding(0, 8, 0, 0);

                Button btnEdit = new Button(this, null, android.R.attr.borderlessButtonStyle);
                btnEdit.setText("Edit Student");
                btnEdit.setTextColor(ContextCompat.getColor(this, R.color.primary));
                btnEdit.setOnClickListener(v -> showEditUserDialog(s));

                Button btnDelete = new Button(this, null, android.R.attr.borderlessButtonStyle);
                btnDelete.setText("Delete");
                btnDelete.setTextColor(ContextCompat.getColor(this, R.color.fail_red));
                btnDelete.setOnClickListener(v -> confirmDeleteUser(s));

                actionsRow.addView(btnEdit);
                actionsRow.addView(btnDelete);

                row.addView(tvName);
                row.addView(tvDetails);
                row.addView(tvStatus);
                row.addView(actionsRow);
                layout.addView(row);
            }
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Student Tracker & Management")
                .setView(scrollView)
                .setNegativeButton("Close", null)
                .create();

        btnAddNew.setOnClickListener(v -> {
            dialog.dismiss();
            showRegisterUserDialog();
        });

        dialog.show();
    }

    private void showEditUserDialog(User user) {
        DialogRegisterUserBinding dialogBinding = DialogRegisterUserBinding.inflate(LayoutInflater.from(this));
        dialogBinding.tvSelectRoleLabel.setVisibility(View.GONE);
        dialogBinding.etAdminRegCode.setText(user.getUserCodeId());
        dialogBinding.etAdminRegName.setText(user.getName());
        dialogBinding.etAdminRegEmail.setText(user.getEmail());
        dialogBinding.etAdminRegPhone.setText(user.getPhone());
        dialogBinding.etAdminRegGender.setText(user.getGender());

        List<Department> depts = dbHelper.getAllDepartments();
        List<Course> allCourses = dbHelper.getAllCourses();

        final List<String> editTeacherDeptList = new ArrayList<>(user.getDepartmentList());
        final List<String> editTeacherCourseList = new ArrayList<>(user.getCourseList());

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
                    ArrayAdapter<String> yearAdapter = new ArrayAdapter<>(AdminDashboardActivity.this, R.layout.item_spinner, yearsList);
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

        // Toggle layout for Role choice
        dialogBinding.rgAdminRegRole.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbAdminRegStudent) {
                dialogBinding.layoutStudentRegFields.setVisibility(View.VISIBLE);
                dialogBinding.layoutTeacherRegFields.setVisibility(View.GONE);
            } else {
                dialogBinding.layoutStudentRegFields.setVisibility(View.GONE);
                dialogBinding.layoutTeacherRegFields.setVisibility(View.VISIBLE);
            }
        });

        // Set initial button text for teacher depts & courses
        if (editTeacherDeptList.isEmpty()) {
            dialogBinding.btnTeacherSelectDepts.setText("Choose Department(s)...");
        } else {
            dialogBinding.btnTeacherSelectDepts.setText(TextUtils.join(", ", editTeacherDeptList));
        }

        if (editTeacherCourseList.isEmpty()) {
            dialogBinding.btnTeacherSelectCourses.setText("Choose Course(s)...");
        } else {
            dialogBinding.btnTeacherSelectCourses.setText(TextUtils.join(", ", editTeacherCourseList));
        }

        // Multi-Department selection for Teacher
        dialogBinding.btnTeacherSelectDepts.setOnClickListener(v -> {
            String[] deptNames = new String[depts.size()];
            boolean[] checkedItems = new boolean[depts.size()];
            for (int i = 0; i < depts.size(); i++) {
                deptNames[i] = depts.get(i).getName() + " (" + depts.get(i).getCode() + ")";
                checkedItems[i] = editTeacherDeptList.contains(depts.get(i).getCode());
            }

            new AlertDialog.Builder(AdminDashboardActivity.this)
                    .setTitle("Select Assigned Department(s)")
                    .setMultiChoiceItems(deptNames, checkedItems, (dialog, which, isChecked) -> {
                        String code = depts.get(which).getCode();
                        if (isChecked) {
                            if (!editTeacherDeptList.contains(code)) editTeacherDeptList.add(code);
                        } else {
                            editTeacherDeptList.remove(code);
                        }
                    })
                    .setPositiveButton("OK", (dialog, which) -> {
                        if (editTeacherDeptList.isEmpty()) {
                            dialogBinding.btnTeacherSelectDepts.setText("Choose Department(s)...");
                        } else {
                            dialogBinding.btnTeacherSelectDepts.setText(TextUtils.join(", ", editTeacherDeptList));
                        }
                    })
                    .show();
        });

        // Multi-Course selection for Teacher
        dialogBinding.btnTeacherSelectCourses.setOnClickListener(v -> {
            List<Course> filteredCourses = new ArrayList<>();
            if (editTeacherDeptList.isEmpty()) {
                filteredCourses.addAll(allCourses);
            } else {
                for (Course c : allCourses) {
                    boolean matches = false;
                    for (String td : editTeacherDeptList) {
                        if (c.getDepartmentCode() != null && c.getDepartmentCode().contains(td)) {
                            matches = true;
                            break;
                        }
                    }
                    if (matches) filteredCourses.add(c);
                }
            }

            if (filteredCourses.isEmpty()) {
                filteredCourses.addAll(allCourses);
            }

            if (filteredCourses.isEmpty()) {
                Toast.makeText(AdminDashboardActivity.this, "No courses found.", Toast.LENGTH_SHORT).show();
                return;
            }

            String[] courseTitles = new String[filteredCourses.size()];
            boolean[] checkedItems = new boolean[filteredCourses.size()];
            for (int i = 0; i < filteredCourses.size(); i++) {
                courseTitles[i] = filteredCourses.get(i).getTitle() + " (" + filteredCourses.get(i).getCode() + ")";
                checkedItems[i] = editTeacherCourseList.contains(filteredCourses.get(i).getTitle());
            }

            new AlertDialog.Builder(AdminDashboardActivity.this)
                    .setTitle("Select Assigned Course(s)")
                    .setMultiChoiceItems(courseTitles, checkedItems, (dialog, which, isChecked) -> {
                        String title = filteredCourses.get(which).getTitle();
                        if (isChecked) {
                            if (!editTeacherCourseList.contains(title)) editTeacherCourseList.add(title);
                        } else {
                            editTeacherCourseList.remove(title);
                        }
                    })
                    .setPositiveButton("OK", (dialog, which) -> {
                        if (editTeacherCourseList.isEmpty()) {
                            dialogBinding.btnTeacherSelectCourses.setText("Choose Course(s)...");
                        } else {
                            dialogBinding.btnTeacherSelectCourses.setText(TextUtils.join(", ", editTeacherCourseList));
                        }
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
                .setTitle("Edit User Info (" + user.getRole() + ")")
                .setView(dialogBinding.getRoot())
                .setPositiveButton("Update", null)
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
                    Toast.makeText(AdminDashboardActivity.this, "User ID, Name, and Email are required.", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    dialogBinding.etAdminRegEmail.setError("Enter a valid email address (example: name@example.com)");
                    return;
                }
                dialogBinding.etAdminRegEmail.setError(null);
                if (dbHelper.checkUserExists(email, user.getId())) {
                    dialogBinding.etAdminRegEmail.setError("An account with this email already exists");
                    return;
                }

                user.setUserCodeId(userCode);
                user.setName(name);
                user.setEmail(email);
                user.setPhone(valueOf(dialogBinding.etAdminRegPhone));
                user.setGender(valueOrDefault(valueOf(dialogBinding.etAdminRegGender), "Not specified"));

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
                    if (editTeacherDeptList.isEmpty() || editTeacherCourseList.isEmpty()) {
                        Toast.makeText(AdminDashboardActivity.this, "Please assign at least one department and course to the teacher.", Toast.LENGTH_LONG).show();
                        return;
                    }
                    user.setDepartment(TextUtils.join(", ", editTeacherDeptList));
                    user.setCourse(TextUtils.join(", ", editTeacherCourseList));
                }

                boolean success = dbHelper.updateUser(user);
                if (success) {
                    Toast.makeText(AdminDashboardActivity.this, "User details updated successfully!", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                    if (user.isTeacher()) showTeachersManagementDialog();
                    else showStudentsManagementDialog();
                } else {
                    Toast.makeText(AdminDashboardActivity.this, "Failed to update user.", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void confirmDeleteUser(User user) {
        new AlertDialog.Builder(this)
                .setTitle("Delete User")
                .setMessage("Are you sure you want to delete user '" + user.getName() + "'?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    boolean success = dbHelper.deleteUser(user.getId());
                    if (success) {
                        Toast.makeText(AdminDashboardActivity.this, "User deleted!", Toast.LENGTH_SHORT).show();
                        if (user.isTeacher()) showTeachersManagementDialog();
                        else showStudentsManagementDialog();
                    } else {
                        Toast.makeText(AdminDashboardActivity.this, "Failed to delete user.", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void confirmDeleteExam(Exam exam) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Exam")
                .setMessage("Are you sure you want to delete '" + exam.getTitle() + "' and all its questions and results?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    boolean success = dbHelper.deleteExam(exam.getId());
                    if (success) {
                        Toast.makeText(AdminDashboardActivity.this, "Exam deleted", Toast.LENGTH_SHORT).show();
                        loadExams();
                    } else {
                        Toast.makeText(AdminDashboardActivity.this, "Failed to delete exam", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    public static String resolveDepartmentNames(String deptCodeStr, List<Department> depts) {
        if (deptCodeStr == null || deptCodeStr.trim().isEmpty()) {
            return "N/A";
        }
        if (depts == null || depts.isEmpty()) {
            return deptCodeStr;
        }
        String[] parts = deptCodeStr.split(",");
        List<String> names = new ArrayList<>();
        for (String part : parts) {
            String trimmed = part.trim();
            String foundName = null;
            for (Department d : depts) {
                if ((d.getCode() != null && d.getCode().equalsIgnoreCase(trimmed)) ||
                    (d.getName() != null && d.getName().equalsIgnoreCase(trimmed)) ||
                    String.valueOf(d.getId()).equals(trimmed)) {
                    foundName = d.getName();
                    break;
                }
            }
            if (foundName != null) {
                names.add(foundName);
            } else {
                names.add(trimmed);
            }
        }
        return TextUtils.join(", ", names);
    }

    private void confirmLogout() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to log out?")
                .setPositiveButton("Logout", (dialog, which) -> {
                    sessionManager.logoutUser();
                    startActivity(new Intent(AdminDashboardActivity.this, LoginActivity.class));
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private String valueOf(com.google.android.material.textfield.TextInputEditText input) {
        return input.getText() == null ? "" : input.getText().toString().trim();
    }

    private String valueOrDefault(String value, String fallback) {
        return value.isEmpty() ? fallback : value;
    }
}

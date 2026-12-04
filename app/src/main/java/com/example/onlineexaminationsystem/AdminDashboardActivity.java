package com.example.onlineexaminationsystem;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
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

import java.util.ArrayList;
import java.util.List;

public class AdminDashboardActivity extends AppCompatActivity {

    private ActivityAdminDashboardBinding binding;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private User currentUser;
    private ExamAdapter examAdapter;

    private final List<String> selectedTeacherDeptList = new ArrayList<>();
    private final List<String> selectedTeacherCourseList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAdminDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);
        currentUser = sessionManager.getUserDetails();

        if (currentUser == null || currentUser.isStudent()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        binding.tvAdminWelcome.setText("Welcome, " + currentUser.getName() + " (" + currentUser.getRole() + ")");

        binding.btnAdminLogout.setOnClickListener(v -> confirmLogout());
        binding.btnAdminSettings.setOnClickListener(v -> startActivity(new Intent(this, SettingsActivity.class)));

        binding.cardStudentResults.setOnClickListener(v -> {
            startActivity(new Intent(AdminDashboardActivity.this, StudentResultsActivity.class));
        });

        if (currentUser.isAdmin()) {
            // Admin hides Create Exam card (Requirement 2)
            binding.cardCreateExam.setVisibility(View.GONE);

            binding.cardRegisterUser.setVisibility(View.VISIBLE);
            binding.cardManageDepts.setVisibility(View.VISIBLE);
            binding.cardManageCourses.setVisibility(View.VISIBLE);
            binding.cardManageTeachers.setVisibility(View.VISIBLE);
            binding.cardManageStudents.setVisibility(View.VISIBLE);
            binding.cardManageTests.setVisibility(View.VISIBLE);

            binding.cardRegisterUser.setOnClickListener(v -> showRegisterUserDialog());
            binding.cardManageDepts.setOnClickListener(v -> showManageDeptsDialog());
            binding.cardManageCourses.setOnClickListener(v -> showManageCoursesDialog());
            binding.cardManageTeachers.setOnClickListener(v -> showTeachersManagementDialog());
            binding.cardManageStudents.setOnClickListener(v -> showStudentsManagementDialog());
            binding.cardManageTests.setOnClickListener(v -> {
                binding.rvAdminExams.requestFocus();
                Toast.makeText(this, "Showing all test objects", Toast.LENGTH_SHORT).show();
            });

        } else {
            // Teacher View
            binding.cardCreateExam.setVisibility(View.VISIBLE);
            binding.cardCreateExam.setOnClickListener(v -> {
                startActivity(new Intent(AdminDashboardActivity.this, CreateExamActivity.class));
            });

            binding.cardRegisterUser.setVisibility(View.GONE);
            binding.cardManageDepts.setVisibility(View.GONE);
            binding.cardManageCourses.setVisibility(View.GONE);
            binding.cardManageTeachers.setVisibility(View.GONE);
            binding.cardManageStudents.setVisibility(View.GONE);
            binding.cardManageTests.setVisibility(View.GONE);
        }

        setupRecyclerView();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadExams();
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
                Intent intent = new Intent(AdminDashboardActivity.this, CreateExamActivity.class);
                intent.putExtra("EDIT_EXAM_ID", exam.getId());
                startActivity(intent);
            }

            @Override
            public void onDeleteClick(Exam exam) {
                confirmDeleteExam(exam);
            }
        }, true, dbHelper, currentUser);

        binding.rvAdminExams.setLayoutManager(new LinearLayoutManager(this));
        binding.rvAdminExams.setAdapter(examAdapter);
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
        binding.tvAdminEmptyExams.setVisibility(exams.isEmpty() ? View.VISIBLE : View.GONE);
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
        selectedTeacherDeptList.clear();
        selectedTeacherCourseList.clear();

        // Populate Student Department Spinner
        ArrayAdapter<Department> deptAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, depts);
        deptAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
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
                    ArrayAdapter<String> yearAdapter = new ArrayAdapter<>(AdminDashboardActivity.this, android.R.layout.simple_spinner_item, yearsList);
                    yearAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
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

                User newUser = new User(userCode, name, email, "123456", role, deptStr, courseStr, "", "Male", selectedYear);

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

    private void showManageDeptsDialog() {
        DialogManageDeptsBinding deptBinding = DialogManageDeptsBinding.inflate(LayoutInflater.from(this));

        List<Department> currentDepts = dbHelper.getAllDepartments();
        StringBuilder listBuilder = new StringBuilder();
        if (currentDepts.isEmpty()) {
            listBuilder.append("No departments registered yet.");
        } else {
            for (Department d : currentDepts) {
                listBuilder.append("• ").append(d.getName()).append(" (").append(d.getCode()).append(") - ").append(d.getYearsDuration()).append(" Years\n");
            }
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Manage Departments")
                .setMessage("Existing Departments:\n" + listBuilder.toString())
                .setView(deptBinding.getRoot())
                .setPositiveButton("Add Department", null)
                .setNegativeButton("Close", null)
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
                } else {
                    Toast.makeText(AdminDashboardActivity.this, "Department code already exists.", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void showManageCoursesDialog() {
        List<Department> depts = dbHelper.getAllDepartments();
        if (depts.isEmpty()) {
            Toast.makeText(this, "Please add at least one Department before creating Courses.", Toast.LENGTH_LONG).show();
            return;
        }

        DialogManageCoursesBinding courseBinding = DialogManageCoursesBinding.inflate(LayoutInflater.from(this));

        ArrayAdapter<Department> deptAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, depts);
        deptAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        courseBinding.spinnerCourseDept.setAdapter(deptAdapter);

        // Academic Year Spinner limited to Selected Department's duration (Requirement 5)
        courseBinding.spinnerCourseDept.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                Department selectedDept = (Department) parent.getItemAtPosition(position);
                if (selectedDept != null) {
                    List<String> yearsList = new ArrayList<>();
                    int duration = selectedDept.getYearsDuration() > 0 ? selectedDept.getYearsDuration() : 4;
                    for (int i = 1; i <= duration; i++) {
                        yearsList.add("Year " + i);
                    }
                    ArrayAdapter<String> yearAdapter = new ArrayAdapter<>(AdminDashboardActivity.this, android.R.layout.simple_spinner_item, yearsList);
                    yearAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    courseBinding.spinnerCourseYear.setAdapter(yearAdapter);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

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
                Department selectedDept = (Department) courseBinding.spinnerCourseDept.getSelectedItem();
                int selectedYear = courseBinding.spinnerCourseYear.getSelectedItemPosition() + 1;

                if (TextUtils.isEmpty(code) || TextUtils.isEmpty(title) || selectedDept == null) {
                    Toast.makeText(AdminDashboardActivity.this, "Please fill in all course fields.", Toast.LENGTH_SHORT).show();
                    return;
                }

                Course c = new Course(code, title, selectedDept.getCode(), selectedYear);
                boolean success = dbHelper.addCourse(c);
                if (success) {
                    Toast.makeText(AdminDashboardActivity.this, "Course added!", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                } else {
                    Toast.makeText(AdminDashboardActivity.this, "Course code already exists.", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    // Teacher Management & Status Tracker Dialog (Requirement 2, 3, 10)
    private void showTeachersManagementDialog() {
        List<User> teachers = dbHelper.getUsersByRole(User.ROLE_TEACHER);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(32, 24, 32, 24);

        if (teachers.isEmpty()) {
            TextView tvEmpty = new TextView(this);
            tvEmpty.setText("No teachers registered yet.");
            tvEmpty.setPadding(0, 16, 0, 16);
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
                tvName.setText("👨‍🏫 " + t.getName() + " (ID: " + t.getUserCodeId() + ")");
                tvName.setTextSize(16);
                tvName.setTypeface(null, android.graphics.Typeface.BOLD);
                tvName.setTextColor(ContextCompat.getColor(this, R.color.text_primary));

                TextView tvDetails = new TextView(this);
                tvDetails.setText("Dept(s): " + t.getDepartment() + "\nCourse(s): " + t.getCourse());
                tvDetails.setTextSize(13);
                tvDetails.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));

                // Teacher Status Tracker Badge (Requirement 3)
                TextView tvStatus = new TextView(this);
                boolean createdExam = dbHelper.hasTeacherCreatedAnyExam(t.getId());
                if (createdExam) {
                    tvStatus.setText("✅ Exam(s) Created");
                    tvStatus.setTextColor(ContextCompat.getColor(this, R.color.pass_green));
                } else {
                    tvStatus.setText("⏳ No Exam Created Yet");
                    tvStatus.setTextColor(ContextCompat.getColor(this, R.color.fail_red));
                }
                tvStatus.setTextSize(12);

                row.addView(tvName);
                row.addView(tvDetails);
                row.addView(tvStatus);
                layout.addView(row);
            }
        }

        new AlertDialog.Builder(this)
                .setTitle("Teacher Tracker & Management")
                .setView(layout)
                .setPositiveButton("➕ Register Teacher", (dialog, which) -> showRegisterUserDialog())
                .setNegativeButton("Close", null)
                .show();
    }

    // Student Management & Status Tracker Dialog (Requirement 2, 10)
    private void showStudentsManagementDialog() {
        List<User> students = dbHelper.getUsersByRole(User.ROLE_STUDENT);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(32, 24, 32, 24);

        if (students.isEmpty()) {
            TextView tvEmpty = new TextView(this);
            tvEmpty.setText("No students registered yet.");
            tvEmpty.setPadding(0, 16, 0, 16);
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
                tvName.setText("👨‍🎓 " + s.getName() + " (ID: " + s.getUserCodeId() + ")");
                tvName.setTextSize(16);
                tvName.setTypeface(null, android.graphics.Typeface.BOLD);
                tvName.setTextColor(ContextCompat.getColor(this, R.color.text_primary));

                TextView tvDetails = new TextView(this);
                tvDetails.setText("Dept: " + s.getDepartment() + " | Year " + s.getAcademicYear() +
                        "\nAuto-Assigned Courses: " + (s.getCourse() != null && !s.getCourse().isEmpty() ? s.getCourse() : "None"));
                tvDetails.setTextSize(13);
                tvDetails.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));

                // Student Status Tracker Badge
                TextView tvStatus = new TextView(this);
                boolean hasSubmitted = !dbHelper.getUserResults(s.getId()).isEmpty();
                if (hasSubmitted) {
                    tvStatus.setText("✅ Submitted Test(s)");
                    tvStatus.setTextColor(ContextCompat.getColor(this, R.color.pass_green));
                } else {
                    tvStatus.setText("⏳ Not Taken Yet");
                    tvStatus.setTextColor(ContextCompat.getColor(this, R.color.fail_red));
                }
                tvStatus.setTextSize(12);

                row.addView(tvName);
                row.addView(tvDetails);
                row.addView(tvStatus);
                layout.addView(row);
            }
        }

        new AlertDialog.Builder(this)
                .setTitle("Student Tracker & Management")
                .setView(layout)
                .setPositiveButton("➕ Register Student", (dialog, which) -> showRegisterUserDialog())
                .setNegativeButton("Close", null)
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
}

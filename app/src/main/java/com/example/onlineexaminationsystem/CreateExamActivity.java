package com.example.onlineexaminationsystem;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.onlineexaminationsystem.database.DatabaseHelper;
import com.example.onlineexaminationsystem.databinding.ActivityCreateExamBinding;
import com.example.onlineexaminationsystem.model.Course;
import com.example.onlineexaminationsystem.model.Exam;
import com.example.onlineexaminationsystem.model.User;
import com.example.onlineexaminationsystem.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;

public class CreateExamActivity extends AppCompatActivity {
    public static final String EXTRA_SELECTED_COURSE = "SELECTED_COURSE";

    private ActivityCreateExamBinding binding;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private User currentUser;

    private int editExamId = -1;
    private Exam existingExam;
    private final List<String> availableCourseList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCreateExamBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);
        currentUser = sessionManager.getUserDetails(dbHelper);

        editExamId = getIntent().getIntExtra("EDIT_EXAM_ID", -1);

        binding.toolbarCreateExam.setNavigationIcon(android.R.drawable.ic_menu_revert);
        binding.toolbarCreateExam.setNavigationOnClickListener(v -> finish());

        if (currentUser != null && currentUser.isTeacher()) {
            binding.layoutCourseSelection.setVisibility(View.GONE);
        } else {
            setupCourseSpinner();
        }

        // Default permission toggles based on radio choice (Default published = true for both so student gets access!)
        binding.switchPublishPermission.setChecked(true);
        binding.rgExamType.setOnCheckedChangeListener((group, checkedId) -> {
            if (editExamId == -1) {
                binding.switchPublishPermission.setChecked(true);
                if (checkedId == R.id.rbPracticeType) {
                    binding.switchImmediateResult.setChecked(true);
                } else if (checkedId == R.id.rbOfficialType) {
                    binding.switchImmediateResult.setChecked(false);
                }
            }
        });

        if (editExamId != -1) {
            existingExam = dbHelper.getExamById(editExamId);
            if (existingExam == null) {
                Toast.makeText(this, "This exam could not be found.", Toast.LENGTH_LONG).show();
                finish();
                return;
            }
            if (currentUser != null && currentUser.isAdmin()) {
                binding.layoutCourseSelection.setVisibility(View.GONE);
            }
            if (currentUser != null && currentUser.isTeacher() &&
                    (existingExam.getCreatedBy() != currentUser.getId() ||
                            !isAssignedTeacherCourse(getIntent().getStringExtra(EXTRA_SELECTED_COURSE) != null
                                    ? getIntent().getStringExtra(EXTRA_SELECTED_COURSE)
                                    : existingExam.getCourse()))) {
                Toast.makeText(this, "You can only edit your own exams for your assigned courses.", Toast.LENGTH_LONG).show();
                finish();
                return;
            }
            populateFieldsForEdit();
        }

        // Restrict exam duration editing to Admin only if students have taken exam
        if (editExamId != -1 && existingExam != null && dbHelper.hasAnyStudentTakenExam(editExamId) && currentUser != null && !currentUser.isAdmin()) {
            binding.etCreateExamDuration.setEnabled(false);
            binding.tilExamDuration.setHelperText("Students have submitted this exam. Duration extension requires System Admin.");
        }

        binding.btnCreateExamSubmit.setOnClickListener(v -> saveExam());
    }

    private void setupCourseSpinner() {
        availableCourseList.clear();
        if (currentUser != null && currentUser.isTeacher()) {
            List<String> teacherCourses = currentUser.getCourseList();
            if (teacherCourses != null && !teacherCourses.isEmpty()) {
                availableCourseList.addAll(teacherCourses);
            }
        }

        if (availableCourseList.isEmpty()) {
            List<Course> allCourses = dbHelper.getAllCourses();
            for (Course c : allCourses) {
                availableCourseList.add(c.getTitle());
            }
        }

        if (availableCourseList.isEmpty()) {
            availableCourseList.add("General Course");
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, R.layout.item_spinner, availableCourseList);
        adapter.setDropDownViewResource(R.layout.item_spinner_dropdown);
        binding.spinnerExamCourse.setAdapter(adapter);
    }

    private void populateFieldsForEdit() {
        binding.toolbarCreateExam.setTitle("Edit Exam");
        binding.tvExamFormHeading.setText("Edit exam");
        binding.etCreateExamTitle.setText(existingExam.getTitle());
        binding.etCreateExamDuration.setText(String.valueOf(existingExam.getDurationMinutes()));
        binding.etCreateExamPassMark.setText(existingExam.getPassMarkPercent() > 0
                ? String.valueOf(existingExam.getPassMarkPercent())
                : "");

        if (binding.layoutCourseSelection.getVisibility() == View.VISIBLE && existingExam.getCourse() != null) {
            int pos = availableCourseList.indexOf(existingExam.getCourse());
            if (pos >= 0) binding.spinnerExamCourse.setSelection(pos);
        }

        if (existingExam.isPractice()) {
            binding.rbPracticeType.setChecked(true);
        } else {
            binding.rbOfficialType.setChecked(true);
        }

        binding.switchPublishPermission.setChecked(existingExam.isPublished());
        binding.switchImmediateResult.setChecked(existingExam.isShowResultImmediately());
        binding.btnCreateExamSubmit.setText("Update Exam Settings");
    }

    private void saveExam() {
        String title = binding.etCreateExamTitle.getText() != null ? binding.etCreateExamTitle.getText().toString().trim() : "";
        String durationStr = binding.etCreateExamDuration.getText() != null ? binding.etCreateExamDuration.getText().toString().trim() : "";
        String passMarkStr = binding.etCreateExamPassMark.getText() != null ? binding.etCreateExamPassMark.getText().toString().trim() : "";

        if (TextUtils.isEmpty(title)) {
            binding.tilExamTitle.setError("Title is required");
            return;
        } else {
            binding.tilExamTitle.setError(null);
        }

        if (TextUtils.isEmpty(durationStr)) {
            binding.tilExamDuration.setError("Duration is required");
            return;
        } else {
            binding.tilExamDuration.setError(null);
        }

        int passMark = 0;
        if (!TextUtils.isEmpty(passMarkStr)) {
            try {
                passMark = Integer.parseInt(passMarkStr);
            } catch (NumberFormatException e) {
                binding.tilExamPassMark.setError("Enter a whole number from 0 to 100");
                return;
            }
            if (passMark < 0 || passMark > 100) {
                binding.tilExamPassMark.setError("Enter a value from 0 to 100");
                return;
            }
        }
        binding.tilExamPassMark.setError(null);

        int duration;
        try {
            duration = Integer.parseInt(durationStr);
        } catch (NumberFormatException e) {
            binding.tilExamDuration.setError("Enter a valid duration");
            return;
        }
        if (duration <= 0) {
            binding.tilExamDuration.setError("Duration must be greater than zero");
            return;
        }
        binding.tilExamDuration.setError(null);
        String examType = binding.rbOfficialType.isChecked() ? Exam.TYPE_OFFICIAL : Exam.TYPE_PRACTICE;
        boolean isPublished = binding.switchPublishPermission.isChecked();
        boolean showResultImmediately = binding.switchImmediateResult.isChecked();

        String course;
        String dept;
        if (editExamId != -1 && existingExam != null && currentUser != null && currentUser.isAdmin()) {
            course = existingExam.getCourse();
            dept = existingExam.getDepartment();
        } else if (currentUser != null && currentUser.isTeacher()) {
            String selectedCourse = editExamId != -1 && existingExam != null
                    ? (getIntent().getStringExtra(EXTRA_SELECTED_COURSE) != null
                    ? getIntent().getStringExtra(EXTRA_SELECTED_COURSE)
                    : existingExam.getCourse())
                    : getIntent().getStringExtra(EXTRA_SELECTED_COURSE);
            Course courseObject = getAssignedTeacherCourse(selectedCourse);
            if (courseObject == null) {
                Toast.makeText(this, "Choose a valid course assigned to your account.", Toast.LENGTH_LONG).show();
                return;
            }
            course = courseObject.getTitle();
            dept = courseObject.getDepartmentCode();
        } else {
            String selectedCourse = (binding.spinnerExamCourse.getSelectedItem() != null) ?
                    binding.spinnerExamCourse.getSelectedItem().toString() : "General Course";
            Course cObj = dbHelper.getCourseByTitle(selectedCourse);
            dept = (cObj != null && cObj.getDepartmentCode() != null && !cObj.getDepartmentCode().isEmpty()) ?
                    cObj.getDepartmentCode() :
                    (currentUser != null ? currentUser.getDepartment() : "");
            course = selectedCourse;
        }

        if (editExamId != -1 && existingExam != null) {
            existingExam.setTitle(title);
            existingExam.setSubject(course);
            existingExam.setDepartment(dept);
            existingExam.setCourse(course);
            existingExam.setDurationMinutes(duration);
            existingExam.setPassMarkPercent(passMark);
            existingExam.setExamType(examType);
            existingExam.setPublished(isPublished);
            existingExam.setShowResultImmediately(showResultImmediately);

            boolean success = dbHelper.updateExam(existingExam);
            if (success) {
                Toast.makeText(this, "Exam updated successfully!", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Failed to update exam", Toast.LENGTH_SHORT).show();
            }
        } else {
            Exam exam = new Exam(title, course, dept, course, duration, passMark, currentUser != null ? currentUser.getId() : -1, examType, isPublished, showResultImmediately);
            long examId = dbHelper.addExam(exam);

            if (examId != -1) {
                Toast.makeText(this, "Exam created! Add questions now.", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(this, ManageQuestionsActivity.class);
                intent.putExtra("EXAM_ID", (int) examId);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, "Failed to create exam", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private boolean isAssignedTeacherCourse(String courseName) {
        return getAssignedTeacherCourse(courseName) != null;
    }

    private Course getAssignedTeacherCourse(String courseName) {
        if (currentUser == null || !currentUser.isTeacher() || TextUtils.isEmpty(courseName)) return null;
        Course selectedCourse = dbHelper.getCourseByTitle(courseName.trim());
        if (selectedCourse == null || TextUtils.isEmpty(selectedCourse.getDepartmentCode()) ||
                !dbHelper.checkDepartmentMatch(selectedCourse.getDepartmentCode(), currentUser.getDepartment())) {
            return null;
        }

        for (String assignedCourseName : currentUser.getCourseList()) {
            Course assignedCourse = dbHelper.getCourseByTitle(assignedCourseName);
            if (assignedCourse != null && assignedCourse.getId() == selectedCourse.getId()) {
                return selectedCourse;
            }
        }
        return null;
    }
}

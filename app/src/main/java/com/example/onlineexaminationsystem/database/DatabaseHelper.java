package com.example.onlineexaminationsystem.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.onlineexaminationsystem.model.Course;
import com.example.onlineexaminationsystem.model.Department;
import com.example.onlineexaminationsystem.model.Exam;
import com.example.onlineexaminationsystem.model.ExamResult;
import com.example.onlineexaminationsystem.model.Question;
import com.example.onlineexaminationsystem.model.User;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "OnlineExamSystem.db";
    private static final int DATABASE_VERSION = 9; // Version 9 with Course Academic Year & Strict Submission Isolation

    // Users Table
    private static final String TABLE_USERS = "users";
    private static final String COLUMN_USER_ID = "id";
    private static final String COLUMN_USER_CODE_ID = "user_code_id";
    private static final String COLUMN_USER_NAME = "name";
    private static final String COLUMN_USER_EMAIL = "email";
    private static final String COLUMN_USER_PASSWORD = "password";
    private static final String COLUMN_USER_ROLE = "role";
    private static final String COLUMN_USER_DEPT = "department";
    private static final String COLUMN_USER_COURSE = "course";
    private static final String COLUMN_USER_PHONE = "phone";
    private static final String COLUMN_USER_GENDER = "gender";
    private static final String COLUMN_USER_ACADEMIC_YEAR = "academic_year";
    private static final String COLUMN_USER_FIRST_LOGIN = "is_first_login";

    // Departments Table
    private static final String TABLE_DEPTS = "departments";
    private static final String COLUMN_DEPT_ID = "id";
    private static final String COLUMN_DEPT_CODE = "code";
    private static final String COLUMN_DEPT_NAME = "name";
    private static final String COLUMN_DEPT_YEARS = "years_duration";

    // Courses Table
    private static final String TABLE_COURSES = "courses";
    private static final String COLUMN_COURSE_ID = "id";
    private static final String COLUMN_COURSE_CODE = "code";
    private static final String COLUMN_COURSE_TITLE = "title";
    private static final String COLUMN_COURSE_DEPT = "department_code";
    private static final String COLUMN_COURSE_YEAR = "academic_year";

    // Exams Table
    private static final String TABLE_EXAMS = "exams";
    private static final String COLUMN_EXAM_ID = "id";
    private static final String COLUMN_EXAM_TITLE = "title";
    private static final String COLUMN_EXAM_SUBJECT = "subject";
    private static final String COLUMN_EXAM_DEPT = "department";
    private static final String COLUMN_EXAM_COURSE = "course";
    private static final String COLUMN_EXAM_DURATION = "duration_minutes";
    private static final String COLUMN_EXAM_PASS_MARK = "pass_mark_percent";
    private static final String COLUMN_EXAM_CREATED_BY = "created_by";
    private static final String COLUMN_EXAM_TYPE = "exam_type";
    private static final String COLUMN_EXAM_PUBLISHED = "is_published";
    private static final String COLUMN_EXAM_SHOW_RESULT = "show_result_immediately";

    // Questions Table
    private static final String TABLE_QUESTIONS = "questions";
    private static final String COLUMN_Q_ID = "id";
    private static final String COLUMN_Q_EXAM_ID = "exam_id";
    private static final String COLUMN_Q_TYPE = "question_type";
    private static final String COLUMN_Q_TEXT = "question_text";
    private static final String COLUMN_Q_OPT_A = "option_a";
    private static final String COLUMN_Q_OPT_B = "option_b";
    private static final String COLUMN_Q_OPT_C = "option_c";
    private static final String COLUMN_Q_OPT_D = "option_d";
    private static final String COLUMN_Q_OPT_E = "option_e";
    private static final String COLUMN_Q_CORRECT = "correct_option";
    private static final String COLUMN_Q_TEXT_ANS = "correct_text_answer";
    private static final String COLUMN_Q_POINTS = "points";
    private static final String COLUMN_Q_EXPLANATION = "explanation";

    // Exam Results Table
    private static final String TABLE_RESULTS = "exam_results";
    private static final String COLUMN_RES_ID = "id";
    private static final String COLUMN_RES_USER_ID = "user_id";
    private static final String COLUMN_RES_EXAM_ID = "exam_id";
    private static final String COLUMN_RES_SCORE = "score";
    private static final String COLUMN_RES_TOTAL_Q = "total_questions";
    private static final String COLUMN_RES_CORRECT = "correct_count";
    private static final String COLUMN_RES_WRONG = "wrong_count";
    private static final String COLUMN_RES_TIME = "time_taken_seconds";
    private static final String COLUMN_RES_DATE = "timestamp";
    private static final String COLUMN_RES_PASSED = "is_passed";
    private static final String COLUMN_RES_ANSWERS = "user_answers";
    private static final String COLUMN_RES_WARNINGS = "cheating_warnings";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_USERS_TABLE = "CREATE TABLE " + TABLE_USERS + "("
                + COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_USER_CODE_ID + " TEXT UNIQUE,"
                + COLUMN_USER_NAME + " TEXT,"
                + COLUMN_USER_EMAIL + " TEXT UNIQUE,"
                + COLUMN_USER_PASSWORD + " TEXT,"
                + COLUMN_USER_ROLE + " TEXT,"
                + COLUMN_USER_DEPT + " TEXT,"
                + COLUMN_USER_COURSE + " TEXT,"
                + COLUMN_USER_PHONE + " TEXT,"
                + COLUMN_USER_GENDER + " TEXT,"
                + COLUMN_USER_ACADEMIC_YEAR + " INTEGER,"
                + COLUMN_USER_FIRST_LOGIN + " INTEGER" + ")";

        String CREATE_DEPTS_TABLE = "CREATE TABLE " + TABLE_DEPTS + "("
                + COLUMN_DEPT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_DEPT_CODE + " TEXT UNIQUE,"
                + COLUMN_DEPT_NAME + " TEXT,"
                + COLUMN_DEPT_YEARS + " INTEGER" + ")";

        String CREATE_COURSES_TABLE = "CREATE TABLE " + TABLE_COURSES + "("
                + COLUMN_COURSE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_COURSE_CODE + " TEXT UNIQUE,"
                + COLUMN_COURSE_TITLE + " TEXT,"
                + COLUMN_COURSE_DEPT + " TEXT,"
                + COLUMN_COURSE_YEAR + " INTEGER" + ")";

        String CREATE_EXAMS_TABLE = "CREATE TABLE " + TABLE_EXAMS + "("
                + COLUMN_EXAM_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_EXAM_TITLE + " TEXT,"
                + COLUMN_EXAM_SUBJECT + " TEXT,"
                + COLUMN_EXAM_DEPT + " TEXT,"
                + COLUMN_EXAM_COURSE + " TEXT,"
                + COLUMN_EXAM_DURATION + " INTEGER,"
                + COLUMN_EXAM_PASS_MARK + " INTEGER,"
                + COLUMN_EXAM_CREATED_BY + " INTEGER,"
                + COLUMN_EXAM_TYPE + " TEXT,"
                + COLUMN_EXAM_PUBLISHED + " INTEGER,"
                + COLUMN_EXAM_SHOW_RESULT + " INTEGER" + ")";

        String CREATE_QUESTIONS_TABLE = "CREATE TABLE " + TABLE_QUESTIONS + "("
                + COLUMN_Q_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_Q_EXAM_ID + " INTEGER,"
                + COLUMN_Q_TYPE + " TEXT,"
                + COLUMN_Q_TEXT + " TEXT,"
                + COLUMN_Q_OPT_A + " TEXT,"
                + COLUMN_Q_OPT_B + " TEXT,"
                + COLUMN_Q_OPT_C + " TEXT,"
                + COLUMN_Q_OPT_D + " TEXT,"
                + COLUMN_Q_OPT_E + " TEXT,"
                + COLUMN_Q_CORRECT + " INTEGER,"
                + COLUMN_Q_TEXT_ANS + " TEXT,"
                + COLUMN_Q_POINTS + " INTEGER,"
                + COLUMN_Q_EXPLANATION + " TEXT" + ")";

        String CREATE_RESULTS_TABLE = "CREATE TABLE " + TABLE_RESULTS + "("
                + COLUMN_RES_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_RES_USER_ID + " INTEGER,"
                + COLUMN_RES_EXAM_ID + " INTEGER,"
                + COLUMN_RES_SCORE + " REAL,"
                + COLUMN_RES_TOTAL_Q + " INTEGER,"
                + COLUMN_RES_CORRECT + " INTEGER,"
                + COLUMN_RES_WRONG + " INTEGER,"
                + COLUMN_RES_TIME + " INTEGER,"
                + COLUMN_RES_DATE + " TEXT,"
                + COLUMN_RES_PASSED + " INTEGER,"
                + COLUMN_RES_ANSWERS + " TEXT,"
                + COLUMN_RES_WARNINGS + " INTEGER" + ")";

        db.execSQL(CREATE_USERS_TABLE);
        db.execSQL(CREATE_DEPTS_TABLE);
        db.execSQL(CREATE_COURSES_TABLE);
        db.execSQL(CREATE_EXAMS_TABLE);
        db.execSQL(CREATE_QUESTIONS_TABLE);
        db.execSQL(CREATE_RESULTS_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RESULTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_QUESTIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_EXAMS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_COURSES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_DEPTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    // --- DEPARTMENT & COURSE CRUD ---

    public boolean addDepartment(Department dept) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COLUMN_DEPT_CODE, dept.getCode().trim().toUpperCase());
        v.put(COLUMN_DEPT_NAME, dept.getName().trim());
        v.put(COLUMN_DEPT_YEARS, dept.getYearsDuration());
        return db.insert(TABLE_DEPTS, null, v) != -1;
    }

    public List<Department> getAllDepartments() {
        List<Department> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_DEPTS, null, null, null, null, null, COLUMN_DEPT_NAME + " ASC");
        if (cursor.moveToFirst()) {
            do {
                Department d = new Department(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_DEPT_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DEPT_CODE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DEPT_NAME)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_DEPT_YEARS))
                );
                list.add(d);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public Department getDepartmentByCodeOrName(String deptIdentifier) {
        if (deptIdentifier == null || deptIdentifier.trim().isEmpty()) return null;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_DEPTS, null,
                COLUMN_DEPT_CODE + "=? OR " + COLUMN_DEPT_NAME + "=?",
                new String[]{deptIdentifier.trim(), deptIdentifier.trim()}, null, null, null);
        if (cursor != null && cursor.moveToFirst()) {
            Department d = new Department(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_DEPT_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DEPT_CODE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DEPT_NAME)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_DEPT_YEARS))
            );
            cursor.close();
            return d;
        }
        if (cursor != null) cursor.close();
        return null;
    }

    public boolean deleteDepartment(int deptId) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_DEPTS, COLUMN_DEPT_ID + "=?", new String[]{String.valueOf(deptId)}) > 0;
    }

    public boolean addCourse(Course course) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COLUMN_COURSE_CODE, course.getCode().trim().toUpperCase());
        v.put(COLUMN_COURSE_TITLE, course.getTitle().trim());
        v.put(COLUMN_COURSE_DEPT, course.getDepartmentCode().trim());
        v.put(COLUMN_COURSE_YEAR, course.getAcademicYear());
        return db.insert(TABLE_COURSES, null, v) != -1;
    }

    public List<Course> getCoursesByDepartment(String deptCodeOrName) {
        List<Course> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String selection = null;
        String[] args = null;

        if (deptCodeOrName != null && !deptCodeOrName.trim().isEmpty() && !"All".equalsIgnoreCase(deptCodeOrName)) {
            selection = COLUMN_COURSE_DEPT + "=? OR " + COLUMN_COURSE_DEPT + " IN (SELECT " + COLUMN_DEPT_CODE + " FROM " + TABLE_DEPTS + " WHERE " + COLUMN_DEPT_NAME + "=?)";
            args = new String[]{deptCodeOrName.trim(), deptCodeOrName.trim()};
        }

        Cursor cursor = db.query(TABLE_COURSES, null, selection, args, null, null, COLUMN_COURSE_TITLE + " ASC");
        if (cursor.moveToFirst()) {
            do {
                Course c = new Course(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_COURSE_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COURSE_CODE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COURSE_TITLE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COURSE_DEPT)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_COURSE_YEAR))
                );
                list.add(c);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public List<Course> getCoursesByDeptAndYear(String deptCodeOrName, int academicYear) {
        List<Course> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String selection = "(" + COLUMN_COURSE_DEPT + "=? OR " + COLUMN_COURSE_DEPT + " IN (SELECT " + COLUMN_DEPT_CODE + " FROM " + TABLE_DEPTS + " WHERE " + COLUMN_DEPT_NAME + "=?)) AND " + COLUMN_COURSE_YEAR + "=?";
        String[] args = new String[]{deptCodeOrName.trim(), deptCodeOrName.trim(), String.valueOf(academicYear)};

        Cursor cursor = db.query(TABLE_COURSES, null, selection, args, null, null, COLUMN_COURSE_TITLE + " ASC");
        if (cursor.moveToFirst()) {
            do {
                Course c = new Course(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_COURSE_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COURSE_CODE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COURSE_TITLE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COURSE_DEPT)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_COURSE_YEAR))
                );
                list.add(c);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public List<Course> getAllCourses() {
        return getCoursesByDepartment(null);
    }

    public boolean deleteCourse(int courseId) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_COURSES, COLUMN_COURSE_ID + "=?", new String[]{String.valueOf(courseId)}) > 0;
    }

    // --- USER CRUD ---

    public boolean hasAnyAdmin() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, new String[]{COLUMN_USER_ID},
                COLUMN_USER_ROLE + "=?", new String[]{User.ROLE_ADMIN},
                null, null, null);
        boolean exists = (cursor != null && cursor.getCount() > 0);
        if (cursor != null) cursor.close();
        return exists;
    }

    public boolean registerUser(User user) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_CODE_ID, user.getUserCodeId());
        values.put(COLUMN_USER_NAME, user.getName());
        values.put(COLUMN_USER_EMAIL, user.getEmail().trim().toLowerCase());
        values.put(COLUMN_USER_PASSWORD, user.getPassword());
        values.put(COLUMN_USER_ROLE, user.getRole());
        values.put(COLUMN_USER_DEPT, user.getDepartment());
        values.put(COLUMN_USER_COURSE, user.getCourse());
        values.put(COLUMN_USER_PHONE, user.getPhone());
        values.put(COLUMN_USER_GENDER, user.getGender());
        values.put(COLUMN_USER_ACADEMIC_YEAR, user.getAcademicYear());
        values.put(COLUMN_USER_FIRST_LOGIN, user.isFirstLogin() ? 1 : 0);

        long result = db.insert(TABLE_USERS, null, values);
        return result != -1;
    }

    public List<User> getUsersByRole(String role) {
        List<User> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String selection = (role != null && !role.isEmpty()) ? COLUMN_USER_ROLE + "=?" : null;
        String[] args = (role != null && !role.isEmpty()) ? new String[]{role} : null;

        Cursor cursor = db.query(TABLE_USERS, null, selection, args, null, null, COLUMN_USER_ID + " DESC");
        if (cursor.moveToFirst()) {
            do {
                User u = extractUser(cursor);
                list.add(u);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public List<User> getStudentsForTeacherStrict(User teacher) {
        List<User> list = new ArrayList<>();
        if (teacher == null) return list;
        List<User> allStudents = getUsersByRole(User.ROLE_STUDENT);
        List<String> teacherDepts = teacher.getDepartmentList();
        List<String> teacherCourses = teacher.getCourseList();

        for (User student : allStudents) {
            boolean deptMatch = false;
            if (teacherDepts.isEmpty()) {
                deptMatch = true;
            } else {
                for (String td : teacherDepts) {
                    if (student.getDepartment() != null && student.getDepartment().toLowerCase().contains(td.toLowerCase())) {
                        deptMatch = true;
                        break;
                    }
                }
            }

            boolean courseMatch = false;
            if (teacherCourses.isEmpty()) {
                courseMatch = true;
            } else {
                for (String tc : teacherCourses) {
                    if (student.getCourse() != null && student.getCourse().toLowerCase().contains(tc.toLowerCase())) {
                        courseMatch = true;
                        break;
                    }
                }
            }

            if (deptMatch && courseMatch) {
                list.add(student);
            }
        }
        return list;
    }

    public List<User> getStudentsForTeacherStrict(String dept, String course) {
        User tempTeacher = new User();
        tempTeacher.setDepartment(dept);
        tempTeacher.setCourse(course);
        return getStudentsForTeacherStrict(tempTeacher);
    }

    public boolean hasStudentSubmittedForTeacher(int studentId, User teacher) {
        if (teacher == null) return false;
        List<ExamResult> results = getUserResults(studentId);
        List<String> teacherCourses = teacher.getCourseList();
        for (ExamResult r : results) {
            Exam exam = getExamById(r.getExamId());
            if (exam != null) {
                if (exam.getCreatedBy() == teacher.getId()) return true;
                for (String tc : teacherCourses) {
                    if (exam.getCourse() != null && exam.getCourse().equalsIgnoreCase(tc)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public boolean hasTeacherCreatedAnyExam(int teacherId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_EXAMS, new String[]{COLUMN_EXAM_ID},
                COLUMN_EXAM_CREATED_BY + "=?", new String[]{String.valueOf(teacherId)},
                null, null, null);
        boolean created = (cursor != null && cursor.getCount() > 0);
        if (cursor != null) cursor.close();
        return created;
    }

    public List<User> getAllUsers() {
        return getUsersByRole(null);
    }

    public boolean deleteUser(int userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_USERS, COLUMN_USER_ID + "=?", new String[]{String.valueOf(userId)});
        return rows > 0;
    }

    public boolean checkUserExists(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, new String[]{COLUMN_USER_ID},
                COLUMN_USER_EMAIL + "=?", new String[]{email.trim().toLowerCase()},
                null, null, null);
        boolean exists = false;
        if (cursor != null) {
            exists = cursor.getCount() > 0;
            cursor.close();
        }
        return exists;
    }

    public boolean checkUserCodeExists(String userCodeId) {
        if (userCodeId == null || userCodeId.trim().isEmpty()) return false;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, new String[]{COLUMN_USER_ID},
                COLUMN_USER_CODE_ID + "=?", new String[]{userCodeId.trim().toUpperCase()},
                null, null, null);
        boolean exists = false;
        if (cursor != null) {
            exists = cursor.getCount() > 0;
            cursor.close();
        }
        return exists;
    }

    public User authenticateUser(String email, String password, String role) {
        SQLiteDatabase db = this.getReadableDatabase();
        String selection = COLUMN_USER_EMAIL + "=? AND " + COLUMN_USER_PASSWORD + "=?";
        List<String> argsList = new ArrayList<>();
        argsList.add(email.trim().toLowerCase());
        argsList.add(password);

        if (role != null && !role.isEmpty()) {
            selection += " AND " + COLUMN_USER_ROLE + "=?";
            argsList.add(role);
        }

        Cursor cursor = db.query(TABLE_USERS, null, selection, argsList.toArray(new String[0]), null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            User user = extractUser(cursor);
            cursor.close();
            return user;
        }
        if (cursor != null) cursor.close();
        return null;
    }

    public boolean updatePassword(int userId, String newPassword) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COLUMN_USER_PASSWORD, newPassword);
        v.put(COLUMN_USER_FIRST_LOGIN, 0); // Password updated -> no longer first login!
        int count = db.update(TABLE_USERS, v, COLUMN_USER_ID + "=?", new String[]{String.valueOf(userId)});
        return count > 0;
    }

    private User extractUser(Cursor cursor) {
        return new User(
                cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_CODE_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_NAME)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_EMAIL)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_PASSWORD)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_ROLE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_DEPT)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_COURSE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_PHONE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_GENDER)),
                cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_ACADEMIC_YEAR)),
                cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_FIRST_LOGIN)) == 1
        );
    }

    // --- EXAM CRUD ---

    public List<Exam> getAllExams() {
        List<Exam> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT e.*, COUNT(q.id) as q_count FROM " + TABLE_EXAMS + " e " +
                "LEFT JOIN " + TABLE_QUESTIONS + " q ON e.id = q.exam_id " +
                "GROUP BY e.id ORDER BY e.id DESC", null);

        if (cursor.moveToFirst()) {
            do {
                Exam exam = extractExam(cursor);
                list.add(exam);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public List<Exam> getExamsForTeacher(User teacher) {
        List<Exam> list = new ArrayList<>();
        if (teacher == null) return list;
        List<Exam> allExams = getAllExams();
        List<String> teacherCourses = teacher.getCourseList();

        for (Exam exam : allExams) {
            if (exam.getCreatedBy() == teacher.getId()) {
                list.add(exam);
            } else if (teacherCourses != null && !teacherCourses.isEmpty()) {
                for (String tc : teacherCourses) {
                    if (exam.getCourse() != null && exam.getCourse().equalsIgnoreCase(tc)) {
                        list.add(exam);
                        break;
                    }
                }
            }
        }
        return list;
    }

    public List<Exam> getExamsForTeacher(int teacherId, String dept, String course) {
        User temp = new User();
        temp.setId(teacherId);
        temp.setDepartment(dept);
        temp.setCourse(course);
        return getExamsForTeacher(temp);
    }

    public List<Exam> getExamsForStudent(User student, String type) {
        List<Exam> list = new ArrayList<>();
        if (student == null) return list;

        String dept = student.getDepartment();
        if (dept == null || dept.trim().isEmpty()) return list;

        Department studentDeptObj = getDepartmentByCodeOrName(dept);
        String deptCode = studentDeptObj != null ? studentDeptObj.getCode().toLowerCase() : dept.toLowerCase();
        String deptName = studentDeptObj != null ? studentDeptObj.getName().toLowerCase() : dept.toLowerCase();

        // Get student's assigned courses
        String studentCoursesStr = student.getCourse() != null ? student.getCourse().toLowerCase() : "";
        List<String> studentAssignedCourses = new ArrayList<>();
        if (!studentCoursesStr.isEmpty()) {
            String[] parts = studentCoursesStr.split(",");
            for (String p : parts) {
                if (!p.trim().isEmpty()) {
                    studentAssignedCourses.add(p.trim().toLowerCase());
                }
            }
        }

        List<Exam> allExams = getAllExams();
        for (Exam exam : allExams) {
            if (!exam.isPublished()) continue;
            if (type != null && !type.equalsIgnoreCase(exam.getExamType())) continue;

            String examDept = exam.getDepartment() != null ? exam.getDepartment().trim().toLowerCase() : "";
            boolean deptMatches = examDept.isEmpty() || examDept.equals(deptCode) || examDept.equals(deptName);

            String examCourse = exam.getCourse() != null ? exam.getCourse().trim().toLowerCase() : "";
            boolean courseAssigned = false;

            if (examCourse.isEmpty()) {
                courseAssigned = true;
            } else {
                for (String assignedCourse : studentAssignedCourses) {
                    if (examCourse.equals(assignedCourse) || examCourse.contains(assignedCourse) || assignedCourse.contains(examCourse)) {
                        courseAssigned = true;
                        break;
                    }
                }
            }

            if (deptMatches && courseAssigned) {
                list.add(exam);
            }
        }
        return list;
    }

    public List<Exam> getExamsForStudentByDeptAndYear(String dept, int year, String type) {
        List<Exam> list = new ArrayList<>();
        if (dept == null || dept.trim().isEmpty()) return list;

        List<Course> coursesForDeptYear = getCoursesByDeptAndYear(dept, year);
        if (coursesForDeptYear.isEmpty()) {
            return list;
        }

        List<String> validCourseTitlesAndCodes = new ArrayList<>();
        for (Course c : coursesForDeptYear) {
            if (c.getTitle() != null) validCourseTitlesAndCodes.add(c.getTitle().trim().toLowerCase());
            if (c.getCode() != null) validCourseTitlesAndCodes.add(c.getCode().trim().toLowerCase());
        }

        Department studentDeptObj = getDepartmentByCodeOrName(dept);
        String deptCode = studentDeptObj != null ? studentDeptObj.getCode().toLowerCase() : dept.toLowerCase();
        String deptName = studentDeptObj != null ? studentDeptObj.getName().toLowerCase() : dept.toLowerCase();

        List<Exam> allExams = getAllExams();
        for (Exam exam : allExams) {
            if (!exam.isPublished()) continue;
            if (type != null && !type.equalsIgnoreCase(exam.getExamType())) continue;

            String examDept = exam.getDepartment() != null ? exam.getDepartment().trim().toLowerCase() : "";
            boolean deptMatches = examDept.isEmpty() || examDept.equals(deptCode) || examDept.equals(deptName);

            String examCourse = exam.getCourse() != null ? exam.getCourse().trim().toLowerCase() : "";
            boolean courseMatches = false;
            for (String validC : validCourseTitlesAndCodes) {
                if (examCourse.equals(validC) || examCourse.contains(validC) || validC.contains(examCourse)) {
                    courseMatches = true;
                    break;
                }
            }

            if (deptMatches && courseMatches) {
                list.add(exam);
            }
        }
        return list;
    }

    public Exam getExamById(int examId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_EXAMS, null, COLUMN_EXAM_ID + "=?",
                new String[]{String.valueOf(examId)}, null, null, null);
        if (cursor != null && cursor.moveToFirst()) {
            Exam exam = extractExam(cursor);
            cursor.close();
            exam.setQuestionCount(getQuestionCountForExam(examId));
            return exam;
        }
        if (cursor != null) cursor.close();
        return null;
    }

    public boolean hasAnyStudentTakenExam(int examId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_RESULTS, new String[]{COLUMN_RES_ID},
                COLUMN_RES_EXAM_ID + "=?", new String[]{String.valueOf(examId)},
                null, null, null);
        boolean hasTaken = (cursor != null && cursor.getCount() > 0);
        if (cursor != null) cursor.close();
        return hasTaken;
    }

    public long addExam(Exam exam) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COLUMN_EXAM_TITLE, exam.getTitle());
        v.put(COLUMN_EXAM_SUBJECT, exam.getSubject());
        v.put(COLUMN_EXAM_DEPT, exam.getDepartment());
        v.put(COLUMN_EXAM_COURSE, exam.getCourse());
        v.put(COLUMN_EXAM_DURATION, exam.getDurationMinutes());
        v.put(COLUMN_EXAM_PASS_MARK, exam.getPassMarkPercent());
        v.put(COLUMN_EXAM_CREATED_BY, exam.getCreatedBy());
        v.put(COLUMN_EXAM_TYPE, exam.getExamType());
        v.put(COLUMN_EXAM_PUBLISHED, exam.isPublished() ? 1 : 0);
        v.put(COLUMN_EXAM_SHOW_RESULT, exam.isShowResultImmediately() ? 1 : 0);
        return db.insert(TABLE_EXAMS, null, v);
    }

    public boolean updateExam(Exam exam) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COLUMN_EXAM_TITLE, exam.getTitle());
        v.put(COLUMN_EXAM_SUBJECT, exam.getSubject());
        v.put(COLUMN_EXAM_DEPT, exam.getDepartment());
        v.put(COLUMN_EXAM_COURSE, exam.getCourse());
        v.put(COLUMN_EXAM_DURATION, exam.getDurationMinutes());
        v.put(COLUMN_EXAM_PASS_MARK, exam.getPassMarkPercent());
        v.put(COLUMN_EXAM_TYPE, exam.getExamType());
        v.put(COLUMN_EXAM_PUBLISHED, exam.isPublished() ? 1 : 0);
        v.put(COLUMN_EXAM_SHOW_RESULT, exam.isShowResultImmediately() ? 1 : 0);
        int rows = db.update(TABLE_EXAMS, v, COLUMN_EXAM_ID + "=?", new String[]{String.valueOf(exam.getId())});
        return rows > 0;
    }

    public boolean deleteExam(int examId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_QUESTIONS, COLUMN_Q_EXAM_ID + "=?", new String[]{String.valueOf(examId)});
        db.delete(TABLE_RESULTS, COLUMN_RES_EXAM_ID + "=?", new String[]{String.valueOf(examId)});
        int count = db.delete(TABLE_EXAMS, COLUMN_EXAM_ID + "=?", new String[]{String.valueOf(examId)});
        return count > 0;
    }

    private Exam extractExam(Cursor cursor) {
        Exam exam = new Exam(
                cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_EXAM_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EXAM_TITLE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EXAM_SUBJECT)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EXAM_DEPT)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EXAM_COURSE)),
                cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_EXAM_DURATION)),
                cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_EXAM_PASS_MARK)),
                cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_EXAM_CREATED_BY)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EXAM_TYPE)),
                cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_EXAM_PUBLISHED)) == 1,
                cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_EXAM_SHOW_RESULT)) == 1
        );
        if (cursor.getColumnIndex("q_count") != -1) {
            exam.setQuestionCount(cursor.getInt(cursor.getColumnIndexOrThrow("q_count")));
        }
        return exam;
    }

    // --- QUESTION CRUD ---

    public List<Question> getQuestionsForExam(int examId) {
        List<Question> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_QUESTIONS, null, COLUMN_Q_EXAM_ID + "=?",
                new String[]{String.valueOf(examId)}, null, null, COLUMN_Q_ID + " ASC");

        if (cursor.moveToFirst()) {
            do {
                Question q = new Question(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_Q_ID)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_Q_EXAM_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_Q_TYPE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_Q_TEXT)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_Q_OPT_A)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_Q_OPT_B)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_Q_OPT_C)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_Q_OPT_D)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_Q_OPT_E)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_Q_CORRECT)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_Q_TEXT_ANS)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_Q_POINTS)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_Q_EXPLANATION))
                );
                list.add(q);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public int getQuestionCountForExam(int examId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_QUESTIONS + " WHERE " + COLUMN_Q_EXAM_ID + "=?",
                new String[]{String.valueOf(examId)});
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }

    public long addQuestion(Question question) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COLUMN_Q_EXAM_ID, question.getExamId());
        v.put(COLUMN_Q_TYPE, question.getQuestionType());
        v.put(COLUMN_Q_TEXT, question.getQuestionText());
        v.put(COLUMN_Q_OPT_A, question.getOptionA());
        v.put(COLUMN_Q_OPT_B, question.getOptionB());
        v.put(COLUMN_Q_OPT_C, question.getOptionC());
        v.put(COLUMN_Q_OPT_D, question.getOptionD());
        v.put(COLUMN_Q_OPT_E, question.getOptionE());
        v.put(COLUMN_Q_CORRECT, question.getCorrectOption());
        v.put(COLUMN_Q_TEXT_ANS, question.getCorrectTextAnswer());
        v.put(COLUMN_Q_POINTS, question.getPoints());
        v.put(COLUMN_Q_EXPLANATION, question.getExplanation());
        return db.insert(TABLE_QUESTIONS, null, v);
    }

    public boolean updateQuestion(Question question) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COLUMN_Q_TYPE, question.getQuestionType());
        v.put(COLUMN_Q_TEXT, question.getQuestionText());
        v.put(COLUMN_Q_OPT_A, question.getOptionA());
        v.put(COLUMN_Q_OPT_B, question.getOptionB());
        v.put(COLUMN_Q_OPT_C, question.getOptionC());
        v.put(COLUMN_Q_OPT_D, question.getOptionD());
        v.put(COLUMN_Q_OPT_E, question.getOptionE());
        v.put(COLUMN_Q_CORRECT, question.getCorrectOption());
        v.put(COLUMN_Q_TEXT_ANS, question.getCorrectTextAnswer());
        v.put(COLUMN_Q_POINTS, question.getPoints());
        v.put(COLUMN_Q_EXPLANATION, question.getExplanation());
        int rows = db.update(TABLE_QUESTIONS, v, COLUMN_Q_ID + "=?", new String[]{String.valueOf(question.getId())});
        return rows > 0;
    }

    public boolean deleteQuestion(int questionId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_QUESTIONS, COLUMN_Q_ID + "=?", new String[]{String.valueOf(questionId)});
        return rows > 0;
    }

    // --- RESULT CRUD ---

    public boolean hasUserCompletedExam(int userId, int examId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_RESULTS, new String[]{COLUMN_RES_ID},
                COLUMN_RES_USER_ID + "=? AND " + COLUMN_RES_EXAM_ID + "=?",
                new String[]{String.valueOf(userId), String.valueOf(examId)},
                null, null, null);
        boolean completed = (cursor != null && cursor.getCount() > 0);
        if (cursor != null) cursor.close();
        return completed;
    }

    public long saveExamResult(ExamResult res) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COLUMN_RES_USER_ID, res.getUserId());
        v.put(COLUMN_RES_EXAM_ID, res.getExamId());
        v.put(COLUMN_RES_SCORE, res.getScore());
        v.put(COLUMN_RES_TOTAL_Q, res.getTotalQuestions());
        v.put(COLUMN_RES_CORRECT, res.getCorrectCount());
        v.put(COLUMN_RES_WRONG, res.getWrongCount());
        v.put(COLUMN_RES_TIME, res.getTimeTakenSeconds());
        v.put(COLUMN_RES_DATE, res.getTimestamp());
        v.put(COLUMN_RES_PASSED, res.isPassed() ? 1 : 0);
        v.put(COLUMN_RES_ANSWERS, res.getUserAnswers());
        v.put(COLUMN_RES_WARNINGS, res.getCheatingWarnings());
        return db.insert(TABLE_RESULTS, null, v);
    }

    public List<ExamResult> getUserResults(int userId) {
        List<ExamResult> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT r.*, e.title as exam_title, u.name as user_name FROM " + TABLE_RESULTS + " r " +
                "JOIN " + TABLE_EXAMS + " e ON r.exam_id = e.id " +
                "JOIN " + TABLE_USERS + " u ON r.user_id = u.id " +
                "WHERE r.user_id=? ORDER BY r.id DESC";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});
        if (cursor.moveToFirst()) {
            do {
                ExamResult r = extractExamResult(cursor);
                list.add(r);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public List<ExamResult> getResultsForTeacherStrict(User teacher) {
        List<ExamResult> list = new ArrayList<>();
        if (teacher == null) return list;
        List<ExamResult> allResults = getAllResults();
        List<String> teacherCourses = teacher.getCourseList();

        for (ExamResult res : allResults) {
            Exam exam = getExamById(res.getExamId());
            if (exam != null) {
                if (exam.getCreatedBy() == teacher.getId()) {
                    list.add(res);
                } else if (teacherCourses != null && !teacherCourses.isEmpty()) {
                    for (String tc : teacherCourses) {
                        if (exam.getCourse() != null && exam.getCourse().equalsIgnoreCase(tc)) {
                            list.add(res);
                            break;
                        }
                    }
                }
            }
        }
        return list;
    }

    public List<ExamResult> getResultsForTeacherStrict(String dept, String course) {
        User temp = new User();
        temp.setDepartment(dept);
        temp.setCourse(course);
        return getResultsForTeacherStrict(temp);
    }

    public List<ExamResult> getAllResults() {
        List<ExamResult> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT r.*, e.title as exam_title, u.name as user_name FROM " + TABLE_RESULTS + " r " +
                "JOIN " + TABLE_EXAMS + " e ON r.exam_id = e.id " +
                "JOIN " + TABLE_USERS + " u ON r.user_id = u.id " +
                "ORDER BY r.id DESC";

        Cursor cursor = db.rawQuery(query, null);
        if (cursor.moveToFirst()) {
            do {
                ExamResult r = extractExamResult(cursor);
                list.add(r);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public boolean clearUserHistory(int userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_RESULTS, COLUMN_RES_USER_ID + "=?", new String[]{String.valueOf(userId)});
        return rows > 0;
    }

    private ExamResult extractExamResult(Cursor cursor) {
        ExamResult r = new ExamResult();
        r.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_RES_ID)));
        r.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_RES_USER_ID)));
        r.setExamId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_RES_EXAM_ID)));
        r.setScore(cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_RES_SCORE)));
        r.setTotalQuestions(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_RES_TOTAL_Q)));
        r.setCorrectCount(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_RES_CORRECT)));
        r.setWrongCount(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_RES_WRONG)));
        r.setTimeTakenSeconds(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_RES_TIME)));
        r.setTimestamp(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RES_DATE)));
        r.setPassed(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_RES_PASSED)) == 1);
        r.setUserAnswers(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RES_ANSWERS)));
        if (cursor.getColumnIndex(COLUMN_RES_WARNINGS) != -1) {
            r.setCheatingWarnings(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_RES_WARNINGS)));
        }
        r.setExamTitle(cursor.getString(cursor.getColumnIndexOrThrow("exam_title")));
        r.setUserName(cursor.getString(cursor.getColumnIndexOrThrow("user_name")));
        return r;
    }
}

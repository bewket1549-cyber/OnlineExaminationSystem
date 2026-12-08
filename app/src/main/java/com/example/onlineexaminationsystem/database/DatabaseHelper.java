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
import com.example.onlineexaminationsystem.utils.MatchingQuestionUtils;

import java.util.ArrayList;
import java.util.List;
import java.security.SecureRandom;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "OnlineExamSystem.db";
    private static final int DATABASE_VERSION = 16;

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
    private static final String COLUMN_USER_BLOCKED = "is_blocked";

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
    private static final String COLUMN_EXAM_CREATED_AT = "created_at";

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
    private static final String COLUMN_RES_EARNED_MARKS = "earned_marks";
    private static final String COLUMN_RES_TEACHER_COMMENTS = "teacher_comments";
    private static final String COLUMN_RES_STARTED_AT = "started_at";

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
                + COLUMN_USER_FIRST_LOGIN + " INTEGER,"
                + COLUMN_USER_BLOCKED + " INTEGER NOT NULL DEFAULT 0" + ")";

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
                + COLUMN_EXAM_SHOW_RESULT + " INTEGER,"
                + COLUMN_EXAM_CREATED_AT + " TEXT" + ")";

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
                + COLUMN_Q_POINTS + " REAL,"
                + COLUMN_Q_EXPLANATION + " TEXT" + ")";

        String CREATE_RESULTS_TABLE = "CREATE TABLE " + TABLE_RESULTS + "("
                + COLUMN_RES_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_RES_USER_ID + " INTEGER,"
                + COLUMN_RES_EXAM_ID + " INTEGER,"
                + COLUMN_RES_SCORE + " REAL,"
                + COLUMN_RES_TOTAL_Q + " INTEGER,"
                + COLUMN_RES_CORRECT + " REAL,"
                + COLUMN_RES_WRONG + " REAL,"
                + COLUMN_RES_TIME + " INTEGER,"
                + COLUMN_RES_DATE + " TEXT,"
                + COLUMN_RES_PASSED + " INTEGER,"
                + COLUMN_RES_ANSWERS + " TEXT,"
                + COLUMN_RES_WARNINGS + " INTEGER,"
                + COLUMN_RES_EARNED_MARKS + " TEXT,"
                + COLUMN_RES_TEACHER_COMMENTS + " TEXT,"
                + COLUMN_RES_STARTED_AT + " TEXT" + ")";

        db.execSQL(CREATE_USERS_TABLE);
        db.execSQL(CREATE_DEPTS_TABLE);
        db.execSQL(CREATE_COURSES_TABLE);
        db.execSQL(CREATE_EXAMS_TABLE);
        db.execSQL(CREATE_QUESTIONS_TABLE);
        db.execSQL(CREATE_RESULTS_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 11) {
            db.execSQL("ALTER TABLE " + TABLE_USERS + " ADD COLUMN " +
                    COLUMN_USER_BLOCKED + " INTEGER NOT NULL DEFAULT 0");
        }
        if (oldVersion < 12) {
            db.execSQL("ALTER TABLE " + TABLE_RESULTS + " ADD COLUMN " +
                    COLUMN_RES_EARNED_MARKS + " TEXT");
        }
        if (oldVersion < 13) {
            db.execSQL("ALTER TABLE " + TABLE_RESULTS + " ADD COLUMN " +
                    COLUMN_RES_STARTED_AT + " TEXT");
        }
        if (oldVersion < 14) {
            db.execSQL("ALTER TABLE " + TABLE_EXAMS + " ADD COLUMN " +
                    COLUMN_EXAM_CREATED_AT + " TEXT");
        }
        if (oldVersion < 15) {
            db.execSQL("ALTER TABLE " + TABLE_RESULTS + " ADD COLUMN " +
                    COLUMN_RES_TEACHER_COMMENTS + " TEXT");
        }
        if (oldVersion < 16) {
            migrateResultPointTotals(db);
        }
    }

    private void migrateResultPointTotals(SQLiteDatabase db) {
        Cursor results = db.query(TABLE_RESULTS,
                new String[]{COLUMN_RES_ID, COLUMN_RES_EXAM_ID, COLUMN_RES_SCORE,
                        COLUMN_RES_EARNED_MARKS},
                null, null, null, null, null);
        try {
            while (results.moveToNext()) {
                int resultId = results.getInt(0);
                int examId = results.getInt(1);
                double score = results.getDouble(2);
                String storedMarks = results.getString(3);

                double possiblePoints = 0;
                int questionCount = 0;
                Cursor questions = db.query(TABLE_QUESTIONS,
                        new String[]{COLUMN_Q_TYPE, COLUMN_Q_OPT_A, COLUMN_Q_POINTS},
                        COLUMN_Q_EXAM_ID + "=?", new String[]{String.valueOf(examId)},
                        null, null, null);
                try {
                    while (questions.moveToNext()) {
                        double points = questions.getDouble(2);
                        possiblePoints += Question.TYPE_MATCHING.equals(questions.getString(0))
                                ? points * MatchingQuestionUtils.parseItems(questions.getString(1)).size()
                                : points;
                        questionCount++;
                    }
                } finally {
                    questions.close();
                }

                if (possiblePoints <= 0) continue;

                double earnedPoints = possiblePoints * score / 100.0;
                if (storedMarks != null && !storedMarks.trim().isEmpty()) {
                    String[] marks = storedMarks.split(";", -1);
                    if (marks.length == questionCount) {
                        try {
                            earnedPoints = 0;
                            for (String mark : marks) earnedPoints += Double.parseDouble(mark.trim());
                        } catch (NumberFormatException ignored) {
                            earnedPoints = possiblePoints * score / 100.0;
                        }
                    }
                }

                earnedPoints = Math.max(0, Math.min(possiblePoints, earnedPoints));
                ContentValues values = new ContentValues();
                values.put(COLUMN_RES_CORRECT, earnedPoints);
                values.put(COLUMN_RES_WRONG, possiblePoints - earnedPoints);
                if (storedMarks != null && !storedMarks.trim().isEmpty()) {
                    double migratedScore = earnedPoints * 100.0 / possiblePoints;
                    values.put(COLUMN_RES_SCORE, migratedScore);
                    Cursor exam = db.query(TABLE_EXAMS, new String[]{COLUMN_EXAM_PASS_MARK},
                            COLUMN_EXAM_ID + "=?", new String[]{String.valueOf(examId)},
                            null, null, null);
                    try {
                        if (exam.moveToFirst()) {
                            int passMark = exam.getInt(0);
                            values.put(COLUMN_RES_PASSED,
                                    passMark > 0 && migratedScore >= passMark ? 1 : 0);
                        }
                    } finally {
                        exam.close();
                    }
                }
                db.update(TABLE_RESULTS, values, COLUMN_RES_ID + "=?",
                        new String[]{String.valueOf(resultId)});
            }
        } finally {
            results.close();
        }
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

    public boolean updateDepartment(Department dept) {
        SQLiteDatabase db = this.getWritableDatabase();
        Department previous = getDepartmentById(db, dept.getId());
        ContentValues v = new ContentValues();
        v.put(COLUMN_DEPT_CODE, dept.getCode().trim().toUpperCase());
        v.put(COLUMN_DEPT_NAME, dept.getName().trim());
        v.put(COLUMN_DEPT_YEARS, dept.getYearsDuration());
        db.beginTransaction();
        try {
            boolean updated = db.update(TABLE_DEPTS, v, COLUMN_DEPT_ID + "=?",
                    new String[]{String.valueOf(dept.getId())}) > 0;
            if (!updated) return false;
            if (previous != null) {
                String[] oldValues = {previous.getCode(), previous.getName()};
                String newCode = dept.getCode().trim().toUpperCase();
                replaceDelimitedReferences(db, TABLE_COURSES, COLUMN_COURSE_DEPT, oldValues, newCode);
                replaceDelimitedReferences(db, TABLE_USERS, COLUMN_USER_DEPT, oldValues, newCode);
                replaceDelimitedReferences(db, TABLE_EXAMS, COLUMN_EXAM_DEPT, oldValues, newCode);
            }
            refreshStudentCourseAssignments(db);
            db.setTransactionSuccessful();
            return true;
        } finally {
            db.endTransaction();
        }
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
        Department department = getDepartmentById(db, deptId);
        db.beginTransaction();
        try {
            boolean deleted = db.delete(TABLE_DEPTS, COLUMN_DEPT_ID + "=?",
                    new String[]{String.valueOf(deptId)}) > 0;
            if (!deleted) return false;
            if (department != null) {
                String[] values = {department.getCode(), department.getName()};
                replaceDelimitedReferences(db, TABLE_COURSES, COLUMN_COURSE_DEPT, values, null);
                replaceDelimitedReferences(db, TABLE_USERS, COLUMN_USER_DEPT, values, null);
                replaceDelimitedReferences(db, TABLE_EXAMS, COLUMN_EXAM_DEPT, values, null);
            }
            refreshStudentCourseAssignments(db);
            db.setTransactionSuccessful();
            return true;
        } finally {
            db.endTransaction();
        }
    }

    public int deleteAllDepartments() {
        SQLiteDatabase db = this.getWritableDatabase();
        List<Department> departments = getAllDepartments();
        String[] values = new String[departments.size() * 2];
        for (int i = 0; i < departments.size(); i++) {
            values[i * 2] = departments.get(i).getCode();
            values[i * 2 + 1] = departments.get(i).getName();
        }
        db.beginTransaction();
        try {
            if (values.length > 0) {
                replaceDelimitedReferences(db, TABLE_COURSES, COLUMN_COURSE_DEPT, values, null);
                replaceDelimitedReferences(db, TABLE_USERS, COLUMN_USER_DEPT, values, null);
                replaceDelimitedReferences(db, TABLE_EXAMS, COLUMN_EXAM_DEPT, values, null);
            }
            int deleted = db.delete(TABLE_DEPTS, null, null);
            refreshStudentCourseAssignments(db);
            db.setTransactionSuccessful();
            return deleted;
        } finally {
            db.endTransaction();
        }
    }

    public boolean addCourse(Course course) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COLUMN_COURSE_CODE, course.getCode().trim().toUpperCase());
        v.put(COLUMN_COURSE_TITLE, course.getTitle().trim());
        v.put(COLUMN_COURSE_DEPT, course.getDepartmentCode().trim());
        v.put(COLUMN_COURSE_YEAR, course.getAcademicYear());
        db.beginTransaction();
        try {
            if (db.insert(TABLE_COURSES, null, v) == -1) return false;
            refreshStudentCourseAssignments(db);
            db.setTransactionSuccessful();
            return true;
        } finally {
            db.endTransaction();
        }
    }

    public boolean updateCourse(Course course) {
        SQLiteDatabase db = this.getWritableDatabase();
        Course previous = getCourseById(db, course.getId());
        ContentValues v = new ContentValues();
        v.put(COLUMN_COURSE_CODE, course.getCode().trim().toUpperCase());
        v.put(COLUMN_COURSE_TITLE, course.getTitle().trim());
        v.put(COLUMN_COURSE_DEPT, course.getDepartmentCode().trim());
        v.put(COLUMN_COURSE_YEAR, course.getAcademicYear());
        db.beginTransaction();
        try {
            boolean updated = db.update(TABLE_COURSES, v, COLUMN_COURSE_ID + "=?",
                    new String[]{String.valueOf(course.getId())}) > 0;
            if (!updated) return false;
            if (previous != null) {
                String[] oldValues = {previous.getTitle(), previous.getCode()};
                String newTitle = course.getTitle().trim();
                replaceDelimitedReferences(db, TABLE_USERS, COLUMN_USER_COURSE, oldValues, newTitle);
                replaceDelimitedReferences(db, TABLE_EXAMS, COLUMN_EXAM_COURSE, oldValues, newTitle);
                replaceDelimitedReferences(db, TABLE_EXAMS, COLUMN_EXAM_SUBJECT, oldValues, newTitle);
            }
            refreshStudentCourseAssignments(db);
            db.setTransactionSuccessful();
            return true;
        } finally {
            db.endTransaction();
        }
    }

    public List<Course> getCoursesByDepartment(String deptCodeOrName) {
        List<Course> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_COURSES, null, null, null, null, null,
                COLUMN_COURSE_TITLE + " ASC");
        if (cursor.moveToFirst()) {
            do {
                Course c = new Course(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_COURSE_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COURSE_CODE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COURSE_TITLE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COURSE_DEPT)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_COURSE_YEAR))
                );
                if (deptCodeOrName == null || deptCodeOrName.trim().isEmpty() ||
                        "All".equalsIgnoreCase(deptCodeOrName) ||
                        checkDepartmentMatch(deptCodeOrName, c.getDepartmentCode())) {
                    list.add(c);
                }
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public List<Course> getCoursesByDeptAndYear(String deptCodeOrName, int year) {
        List<Course> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_COURSES, null, COLUMN_COURSE_YEAR + "=?",
                new String[]{String.valueOf(year)}, null, null, COLUMN_COURSE_TITLE + " ASC");
        if (cursor.moveToFirst()) {
            do {
                Course c = new Course(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_COURSE_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COURSE_CODE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COURSE_TITLE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COURSE_DEPT)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_COURSE_YEAR))
                );
                if (deptCodeOrName == null || deptCodeOrName.trim().isEmpty() ||
                        "All".equalsIgnoreCase(deptCodeOrName) ||
                        checkDepartmentMatch(deptCodeOrName, c.getDepartmentCode())) {
                    list.add(c);
                }
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public Course getCourseByTitle(String title) {
        if (title == null || title.trim().isEmpty()) return null;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_COURSES, null, COLUMN_COURSE_TITLE + "=? OR " + COLUMN_COURSE_CODE + "=?",
                new String[]{title.trim(), title.trim()}, null, null, null);
        if (cursor != null && cursor.moveToFirst()) {
            Course c = new Course(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_COURSE_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COURSE_CODE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COURSE_TITLE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COURSE_DEPT)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_COURSE_YEAR))
            );
            cursor.close();
            return c;
        }
        if (cursor != null) cursor.close();
        return null;
    }

    private Course getCourseById(SQLiteDatabase db, int courseId) {
        Cursor cursor = db.query(TABLE_COURSES, null, COLUMN_COURSE_ID + "=?",
                new String[]{String.valueOf(courseId)}, null, null, null);
        try {
            if (!cursor.moveToFirst()) return null;
            return new Course(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_COURSE_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COURSE_CODE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COURSE_TITLE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COURSE_DEPT)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_COURSE_YEAR)));
        } finally {
            cursor.close();
        }
    }

    private Department getDepartmentById(SQLiteDatabase db, int departmentId) {
        Cursor cursor = db.query(TABLE_DEPTS, null, COLUMN_DEPT_ID + "=?",
                new String[]{String.valueOf(departmentId)}, null, null, null);
        try {
            if (!cursor.moveToFirst()) return null;
            return new Department(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_DEPT_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DEPT_CODE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DEPT_NAME)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_DEPT_YEARS)));
        } finally {
            cursor.close();
        }
    }

    private void replaceDelimitedReferences(SQLiteDatabase db, String table, String column,
                                            String[] oldValues, String replacement) {
        Cursor cursor = db.query(table, new String[]{"id", column},
                null, null, null, null, null);
        List<String[]> rows = new ArrayList<>();
        try {
            while (cursor.moveToNext()) {
                rows.add(new String[]{cursor.getString(0), cursor.getString(1)});
            }
        } finally {
            cursor.close();
        }
        for (String[] row : rows) {
            String updatedValue = replaceDelimitedValues(row[1], oldValues, replacement);
            if (!java.util.Objects.equals(row[1], updatedValue)) {
                ContentValues values = new ContentValues();
                values.put(column, updatedValue);
                db.update(table, values, "id=?", new String[]{row[0]});
            }
        }
    }

    private String replaceDelimitedValues(String value, String[] oldValues, String replacement) {
        if (value == null || value.trim().isEmpty()) return value;
        List<String> updatedValues = new ArrayList<>();
        for (String part : value.split(",")) {
            String trimmed = part.trim();
            boolean matches = false;
            for (String oldValue : oldValues) {
                if (oldValue != null && trimmed.equalsIgnoreCase(oldValue.trim())) {
                    matches = true;
                    break;
                }
            }
            if (matches) {
                if (replacement != null && !replacement.trim().isEmpty() &&
                        !containsIgnoreCase(updatedValues, replacement.trim())) {
                    updatedValues.add(replacement.trim());
                }
            } else if (!containsIgnoreCase(updatedValues, trimmed)) {
                updatedValues.add(trimmed);
            }
        }
        return android.text.TextUtils.join(", ", updatedValues);
    }

    private boolean containsIgnoreCase(List<String> values, String value) {
        for (String existing : values) {
            if (existing.equalsIgnoreCase(value)) return true;
        }
        return false;
    }

    private void refreshStudentCourseAssignments(SQLiteDatabase db) {
        List<Course> courses = getAllCourses();
        List<String[]> students = new ArrayList<>();
        Cursor cursor = db.query(TABLE_USERS,
                new String[]{COLUMN_USER_ID, COLUMN_USER_DEPT, COLUMN_USER_ACADEMIC_YEAR},
                COLUMN_USER_ROLE + "=?", new String[]{User.ROLE_STUDENT}, null, null, null);
        try {
            while (cursor.moveToNext()) {
                students.add(new String[]{
                        cursor.getString(0),
                        cursor.getString(1),
                        String.valueOf(cursor.getInt(2))
                });
            }
        } finally {
            cursor.close();
        }

        for (String[] student : students) {
            int year = Integer.parseInt(student[2]);
            List<String> assignedCourses = new ArrayList<>();
            for (Course course : courses) {
                if (course.getAcademicYear() == year &&
                        course.getDepartmentCode() != null &&
                        !course.getDepartmentCode().trim().isEmpty() &&
                        checkDepartmentMatch(student[1], course.getDepartmentCode())) {
                    assignedCourses.add(course.getTitle());
                }
            }
            ContentValues values = new ContentValues();
            values.put(COLUMN_USER_COURSE, android.text.TextUtils.join(", ", assignedCourses));
            db.update(TABLE_USERS, values, COLUMN_USER_ID + "=?", new String[]{student[0]});
        }
    }

    public List<Course> getAllCourses() {
        return getCoursesByDepartment(null);
    }

    public boolean deleteCourse(int courseId) {
        SQLiteDatabase db = this.getWritableDatabase();
        Course course = getCourseById(db, courseId);
        db.beginTransaction();
        try {
            boolean deleted = db.delete(TABLE_COURSES, COLUMN_COURSE_ID + "=?",
                    new String[]{String.valueOf(courseId)}) > 0;
            if (!deleted) return false;
            if (course != null) {
                replaceDelimitedReferences(db, TABLE_USERS, COLUMN_USER_COURSE,
                        new String[]{course.getTitle(), course.getCode()}, null);
            }
            refreshStudentCourseAssignments(db);
            db.setTransactionSuccessful();
            return true;
        } finally {
            db.endTransaction();
        }
    }

    public int deleteAllCourses() {
        SQLiteDatabase db = this.getWritableDatabase();
        List<Course> courses = getAllCourses();
        String[] values = new String[courses.size() * 2];
        for (int i = 0; i < courses.size(); i++) {
            values[i * 2] = courses.get(i).getTitle();
            values[i * 2 + 1] = courses.get(i).getCode();
        }
        db.beginTransaction();
        try {
            if (values.length > 0) {
                replaceDelimitedReferences(db, TABLE_USERS, COLUMN_USER_COURSE, values, null);
            }
            int deleted = db.delete(TABLE_COURSES, null, null);
            refreshStudentCourseAssignments(db);
            db.setTransactionSuccessful();
            return deleted;
        } finally {
            db.endTransaction();
        }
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
        if (user == null || user.getPassword() == null ||
                user.getPassword().length() < 4 || user.getPassword().length() > 6) return false;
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
        if (result != -1 && user.isStudent()) {
            refreshStudentCourseAssignments(db);
        }
        return result != -1;
    }

    public boolean updateUser(User user) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_CODE_ID, user.getUserCodeId());
        values.put(COLUMN_USER_NAME, user.getName());
        values.put(COLUMN_USER_EMAIL, user.getEmail().trim().toLowerCase());
        values.put(COLUMN_USER_ROLE, user.getRole());
        values.put(COLUMN_USER_DEPT, user.getDepartment());
        values.put(COLUMN_USER_COURSE, user.getCourse());
        values.put(COLUMN_USER_PHONE, user.getPhone());
        values.put(COLUMN_USER_GENDER, user.getGender());
        values.put(COLUMN_USER_ACADEMIC_YEAR, user.getAcademicYear());

        int rows = db.update(TABLE_USERS, values, COLUMN_USER_ID + "=?", new String[]{String.valueOf(user.getId())});
        if (rows > 0 && user.isStudent()) {
            refreshStudentCourseAssignments(db);
        }
        return rows > 0;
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

    public User getUserById(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, null, COLUMN_USER_ID + "=?",
                new String[]{String.valueOf(userId)}, null, null, null);
        if (cursor != null && cursor.moveToFirst()) {
            User user = extractUser(cursor);
            cursor.close();
            return user;
        }
        if (cursor != null) cursor.close();
        return null;
    }

    public boolean checkDepartmentMatch(String studentDept, String targetDept) {
        if (targetDept == null || targetDept.trim().isEmpty() || "General".equalsIgnoreCase(targetDept) || "All".equalsIgnoreCase(targetDept)) {
            return true;
        }
        if (studentDept == null || studentDept.trim().isEmpty()) {
            return false;
        }

        Department sDeptObj = getDepartmentByCodeOrName(studentDept);
        String sCode = sDeptObj != null ? sDeptObj.getCode() : studentDept.trim();
        String sName = sDeptObj != null ? sDeptObj.getName() : studentDept.trim();

        String[] parts = targetDept.split(",");
        for (String p : parts) {
            String trimmed = p.trim();
            if (trimmed.equalsIgnoreCase(sCode) || trimmed.equalsIgnoreCase(sName) ||
                trimmed.equalsIgnoreCase(studentDept) ||
                sCode.equalsIgnoreCase(trimmed) || sName.equalsIgnoreCase(trimmed)) {
                return true;
            }
        }
        return false;
    }

    public boolean isCourseAssignedToTeacher(User teacher, Course course) {
        if (teacher == null || !teacher.isTeacher() || course == null ||
                course.getDepartmentCode() == null || course.getDepartmentCode().trim().isEmpty()) {
            return false;
        }

        boolean courseAssigned = false;
        for (String assignedCourseName : teacher.getCourseList()) {
            Course assignedCourse = getCourseByTitle(assignedCourseName);
            if (assignedCourse != null && assignedCourse.getId() == course.getId()) {
                courseAssigned = true;
                break;
            }
        }
        if (!courseAssigned) return false;

        for (String assignedDepartment : teacher.getDepartmentList()) {
            if ("General".equalsIgnoreCase(assignedDepartment) || "All".equalsIgnoreCase(assignedDepartment) ||
                    checkDepartmentMatch(assignedDepartment, course.getDepartmentCode())) {
                return true;
            }
        }
        return false;
    }

    public boolean isStudentTakingTeacherCourses(User student, User teacher) {
        if (student == null || teacher == null) return false;

        List<String> teacherCourses = teacher.getCourseList();
        if (teacherCourses.isEmpty() ||
                student.getDepartment() == null || student.getAcademicYear() <= 0) {
            return false;
        }

        for (String teacherCourseName : teacherCourses) {
            Course teacherCourse = getCourseByTitle(teacherCourseName);
            if (teacherCourse == null || teacherCourse.getDepartmentCode() == null ||
                    teacherCourse.getDepartmentCode().trim().isEmpty() ||
                    teacherCourse.getAcademicYear() != student.getAcademicYear() ||
                    !checkDepartmentMatch(student.getDepartment(), teacherCourse.getDepartmentCode()) ||
                    !isCourseAssignedToTeacher(teacher, teacherCourse)) {
                continue;
            }
            return true;
        }
        return false;
    }

    private boolean matchesAnyDepartment(String department, List<String> departments) {
        if (departments == null || departments.isEmpty()) return false;
        for (String assignedDepartment : departments) {
            if ("General".equalsIgnoreCase(assignedDepartment) || "All".equalsIgnoreCase(assignedDepartment) ||
                    checkDepartmentMatch(assignedDepartment, department)) {
                return true;
            }
        }
        return false;
    }

    private boolean matchesAnyCourse(String courseValue, List<String> assignedCourses) {
        if (courseValue == null || assignedCourses == null || assignedCourses.isEmpty()) return false;
        String[] courseParts = courseValue.split(",");
        for (String coursePart : courseParts) {
            String candidate = coursePart.trim();
            if (candidate.isEmpty()) continue;
            Course candidateCourse = getCourseByTitle(candidate);
            for (String assignedCourseName : assignedCourses) {
                Course assignedCourse = getCourseByTitle(assignedCourseName);
                if (candidateCourse != null && assignedCourse != null &&
                        candidateCourse.getId() == assignedCourse.getId()) {
                    return true;
                }
                if (candidate.equalsIgnoreCase(assignedCourseName.trim())) return true;
            }
        }
        return false;
    }

    public List<User> getStudentsForTeacherStrict(User teacher) {
        List<User> list = new ArrayList<>();
        if (teacher == null) return list;

        List<User> allStudents = getUsersByRole(User.ROLE_STUDENT);
        for (User s : allStudents) {
            if (isStudentTakingTeacherCourses(s, teacher)) {
                list.add(s);
            }
        }
        return list;
    }

    public List<User> getStudentsForTeacherStrict(String dept, String course) {
        User dummyTeacher = new User();
        dummyTeacher.setDepartment(dept);
        dummyTeacher.setCourse(course);
        dummyTeacher.setRole(User.ROLE_TEACHER);
        return getStudentsForTeacherStrict(dummyTeacher);
    }

    public List<User> getAllUsers() {
        return getUsersByRole(null);
    }

    public boolean deleteUser(int userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor target = db.query(TABLE_USERS, new String[]{COLUMN_USER_ROLE, COLUMN_USER_BLOCKED},
                COLUMN_USER_ID + "=?", new String[]{String.valueOf(userId)}, null, null, null);
        if (target == null || !target.moveToFirst()) {
            if (target != null) target.close();
            return false;
        }
        boolean activeAdmin = User.ROLE_ADMIN.equalsIgnoreCase(target.getString(0)) && target.getInt(1) == 0;
        target.close();
        if (activeAdmin) {
            Cursor admins = db.query(TABLE_USERS, new String[]{COLUMN_USER_ID},
                    COLUMN_USER_ROLE + "=? AND " + COLUMN_USER_BLOCKED + "=0",
                    new String[]{User.ROLE_ADMIN}, null, null, null);
            int activeAdmins = admins == null ? 0 : admins.getCount();
            if (admins != null) admins.close();
            if (activeAdmins <= 1) return false;
        }
        int rows = db.delete(TABLE_USERS, COLUMN_USER_ID + "=?", new String[]{String.valueOf(userId)});
        return rows > 0;
    }

    public int deleteAllUsersByRole(String role) {
        if (!User.ROLE_TEACHER.equalsIgnoreCase(role) &&
                !User.ROLE_STUDENT.equalsIgnoreCase(role)) {
            return 0;
        }
        return getWritableDatabase().delete(TABLE_USERS, COLUMN_USER_ROLE + "=?",
                new String[]{role.toUpperCase(java.util.Locale.ROOT)});
    }

    public void resetSystemData() {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            db.delete(TABLE_RESULTS, null, null);
            db.delete(TABLE_QUESTIONS, null, null);
            db.delete(TABLE_EXAMS, null, null);
            db.delete(TABLE_USERS, null, null);
            db.delete(TABLE_COURSES, null, null);
            db.delete(TABLE_DEPTS, null, null);
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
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

    public boolean checkUserExists(String email, int excludedUserId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, new String[]{COLUMN_USER_ID},
                COLUMN_USER_EMAIL + "=? AND " + COLUMN_USER_ID + "!=?",
                new String[]{email.trim().toLowerCase(), String.valueOf(excludedUserId)},
                null, null, null);
        boolean exists = cursor != null && cursor.getCount() > 0;
        if (cursor != null) cursor.close();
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
        String selection = COLUMN_USER_EMAIL + "=? AND " + COLUMN_USER_PASSWORD + "=? AND " +
                COLUMN_USER_BLOCKED + "=0";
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

    public boolean isAccountBlocked(String email, String role) {
        SQLiteDatabase db = this.getReadableDatabase();
        String selection = COLUMN_USER_EMAIL + "=? AND " + COLUMN_USER_BLOCKED + "=1";
        List<String> args = new ArrayList<>();
        args.add(email.trim().toLowerCase());
        if (role != null && !role.isEmpty()) {
            selection += " AND " + COLUMN_USER_ROLE + "=?";
            args.add(role);
        }
        Cursor cursor = db.query(TABLE_USERS, new String[]{COLUMN_USER_ID}, selection,
                args.toArray(new String[0]), null, null, null);
        boolean blocked = cursor != null && cursor.moveToFirst();
        if (cursor != null) cursor.close();
        return blocked;
    }

    public boolean updatePassword(int userId, String newPassword) {
        if (newPassword == null || newPassword.length() < 4 || newPassword.length() > 6) return false;
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COLUMN_USER_PASSWORD, newPassword);
        v.put(COLUMN_USER_FIRST_LOGIN, 0);
        int count = db.update(TABLE_USERS, v, COLUMN_USER_ID + "=?", new String[]{String.valueOf(userId)});
        return count > 0;
    }

    public String resetUserPassword(int userId) {
        String alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789";
        SecureRandom random = new SecureRandom();
        StringBuilder temporaryPassword = new StringBuilder(6);
        for (int i = 0; i < 6; i++) {
            temporaryPassword.append(alphabet.charAt(random.nextInt(alphabet.length())));
        }

        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_PASSWORD, temporaryPassword.toString());
        values.put(COLUMN_USER_FIRST_LOGIN, 1);
        return db.update(TABLE_USERS, values, COLUMN_USER_ID + "=?",
                new String[]{String.valueOf(userId)}) > 0 ? temporaryPassword.toString() : null;
    }

    public boolean setUserBlocked(int userId, boolean blocked) {
        SQLiteDatabase db = this.getWritableDatabase();
        if (blocked) {
            Cursor target = db.query(TABLE_USERS, new String[]{COLUMN_USER_ROLE}, COLUMN_USER_ID + "=?",
                    new String[]{String.valueOf(userId)}, null, null, null);
            boolean isAdmin = target != null && target.moveToFirst() &&
                    User.ROLE_ADMIN.equalsIgnoreCase(target.getString(0));
            if (target != null) target.close();
            if (isAdmin) {
                return false;
            }
        }

        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_BLOCKED, blocked ? 1 : 0);
        return db.update(TABLE_USERS, values, COLUMN_USER_ID + "=?",
                new String[]{String.valueOf(userId)}) > 0;
    }

    private User extractUser(Cursor cursor) {
        User user = new User(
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
        user.setBlocked(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_BLOCKED)) == 1);
        return user;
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

    public List<Exam> getExamsForTeacher(int teacherId, String dept, String course) {
        List<Exam> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT e.*, COUNT(q.id) as q_count FROM " + TABLE_EXAMS + " e " +
                "LEFT JOIN " + TABLE_QUESTIONS + " q ON e.id = q.exam_id " +
                "WHERE e." + COLUMN_EXAM_CREATED_BY + " = ? " +
                "GROUP BY e.id ORDER BY e.id DESC";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(teacherId)});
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
        if (teacher == null) return new ArrayList<>();
        return getExamsForTeacher(teacher.getId(), teacher.getDepartment(), teacher.getCourse());
    }

    public boolean hasTeacherCreatedAnyExam(int teacherId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_EXAMS, new String[]{COLUMN_EXAM_ID},
                COLUMN_EXAM_CREATED_BY + "=?", new String[]{String.valueOf(teacherId)},
                null, null, null);
        boolean hasExams = (cursor != null && cursor.getCount() > 0);
        if (cursor != null) cursor.close();
        return hasExams;
    }

    public boolean isExamForStudent(Exam exam, User student) {
        if (exam == null || student == null) return false;

        String studentDept = student.getDepartment() != null ? student.getDepartment().trim() : "";
        if (studentDept.isEmpty() || student.getAcademicYear() <= 0) return false;
        if (exam.getCourse() == null || exam.getCourse().trim().isEmpty()) return false;

        String[] examCourses = exam.getCourse().split(",");
        for (String examCourseName : examCourses) {
            Course examCourse = getCourseByTitle(examCourseName.trim());
            if (examCourse == null || examCourse.getDepartmentCode() == null ||
                    examCourse.getDepartmentCode().trim().isEmpty() ||
                    examCourse.getAcademicYear() != student.getAcademicYear() ||
                    !checkDepartmentMatch(studentDept, examCourse.getDepartmentCode())) {
                continue;
            }
            // The registered course defines the departments and year eligible for this exam.
            return true;
        }
        return false;
    }

    public List<Exam> getExamsForStudentStrict(User student, String examType) {
        List<Exam> list = new ArrayList<>();
        if (student == null) return list;

        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT e.*, COUNT(q.id) as q_count FROM " + TABLE_EXAMS + " e " +
                "LEFT JOIN " + TABLE_QUESTIONS + " q ON e.id = q.exam_id " +
                "WHERE e." + COLUMN_EXAM_PUBLISHED + " = 1 ";

        List<String> argsList = new ArrayList<>();
        if (examType != null && !examType.isEmpty()) {
            query += "AND e." + COLUMN_EXAM_TYPE + " = ? ";
            argsList.add(examType);
        }
        query += "GROUP BY e.id ORDER BY e.id DESC";

        Cursor cursor = db.rawQuery(query, argsList.toArray(new String[0]));
        if (cursor.moveToFirst()) {
            do {
                Exam exam = extractExam(cursor);
                if (isExamForStudent(exam, student)) {
                    list.add(exam);
                }
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public List<Exam> getExamsForStudentByDeptAndYear(String dept, int year, String type) {
        List<Exam> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT e.*, COUNT(q.id) as q_count FROM " + TABLE_EXAMS + " e " +
                "LEFT JOIN " + TABLE_QUESTIONS + " q ON e.id = q.exam_id " +
                "WHERE e." + COLUMN_EXAM_PUBLISHED + " = 1 ";

        List<String> argsList = new ArrayList<>();
        if (type != null && !type.isEmpty()) {
            query += "AND e." + COLUMN_EXAM_TYPE + " = ? ";
            argsList.add(type);
        }
        query += "GROUP BY e.id ORDER BY e.id DESC";

        Cursor cursor = db.rawQuery(query, argsList.toArray(new String[0]));
        if (cursor.moveToFirst()) {
            do {
                Exam exam = extractExam(cursor);
                boolean deptMatch = (dept == null || dept.isEmpty() || "General".equalsIgnoreCase(dept) || "All".equalsIgnoreCase(dept) ||
                        exam.getDepartment() == null || exam.getDepartment().isEmpty() || "General".equalsIgnoreCase(exam.getDepartment()) ||
                        exam.getDepartment().equalsIgnoreCase(dept) || exam.getDepartment().contains(dept) || dept.contains(exam.getDepartment()));

                if (deptMatch) {
                    list.add(exam);
                }
            } while (cursor.moveToNext());
        }
        cursor.close();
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

    public boolean hasStudentSubmittedForTeacher(int studentId, User teacher) {
        if (teacher == null) return false;
        List<ExamResult> teacherResults = getResultsForTeacherStrict(teacher);
        for (ExamResult r : teacherResults) {
            if (r.getUserId() == studentId) {
                return true;
            }
        }
        return false;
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
        v.put(COLUMN_EXAM_CREATED_AT, new java.text.SimpleDateFormat(
                "yyyy-MM-dd HH:mm:ss", java.util.Locale.US).format(new java.util.Date()));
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
        int createdAtIndex = cursor.getColumnIndex(COLUMN_EXAM_CREATED_AT);
        if (createdAtIndex >= 0) exam.setCreatedAt(cursor.getString(createdAtIndex));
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
                        cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_Q_POINTS)),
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
        v.put(COLUMN_RES_EARNED_MARKS, res.getEarnedMarks());
        v.put(COLUMN_RES_TEACHER_COMMENTS, res.getTeacherComments());
        v.put(COLUMN_RES_STARTED_AT, res.getStartedAt());
        return db.insert(TABLE_RESULTS, null, v);
    }

    public boolean updateExamResultGrade(ExamResult result) {
        if (result == null || result.getId() <= 0) return false;
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_RES_SCORE, result.getScore());
        values.put(COLUMN_RES_CORRECT, result.getCorrectCount());
        values.put(COLUMN_RES_WRONG, result.getWrongCount());
        values.put(COLUMN_RES_PASSED, result.isPassed() ? 1 : 0);
        values.put(COLUMN_RES_EARNED_MARKS, result.getEarnedMarks());
        values.put(COLUMN_RES_TEACHER_COMMENTS, result.getTeacherComments());
        values.put(COLUMN_RES_STARTED_AT, result.getStartedAt());
        return db.update(TABLE_RESULTS, values, COLUMN_RES_ID + "=?",
                new String[]{String.valueOf(result.getId())}) > 0;
    }

    public List<ExamResult> getUserResults(int userId) {
        List<ExamResult> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT r.*, e.title as exam_title, e." + COLUMN_EXAM_PASS_MARK +
                " as exam_pass_mark, e." + COLUMN_EXAM_COURSE + " as exam_course, u.name as user_name, u." +
                COLUMN_USER_CODE_ID + " as student_code FROM " + TABLE_RESULTS + " r " +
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

    public List<ExamResult> getUserResultsForStudentStrict(User student) {
        List<ExamResult> list = new ArrayList<>();
        if (student == null) return list;

        List<ExamResult> allUserResults = getUserResults(student.getId());
        for (ExamResult r : allUserResults) {
            Exam exam = getExamById(r.getExamId());
            if (exam != null && isExamForStudent(exam, student)) {
                list.add(r);
            }
        }
        return list;
    }

    public List<ExamResult> getResultsForTeacherStrict(User teacher) {
        List<ExamResult> list = new ArrayList<>();
        if (teacher == null) return list;

        List<ExamResult> allResults = getAllResults();
        List<String> teacherCourses = teacher.getCourseList();
        List<String> teacherDepts = teacher.getDepartmentList();
        if (teacherCourses.isEmpty() || teacherDepts.isEmpty()) return list;

        for (ExamResult res : allResults) {
            Exam exam = getExamById(res.getExamId());
            User student = getUserById(res.getUserId());
            if (exam != null && student != null &&
                    matchesAnyCourse(exam.getCourse(), teacherCourses) &&
                    matchesAnyDepartment(exam.getDepartment(), teacherDepts) &&
                    isExamForStudent(exam, student)) {
                list.add(res);
            }
        }
        return list;
    }

    public List<ExamResult> getResultsForTeacherStrict(String dept, String course) {
        User dummyTeacher = new User();
        dummyTeacher.setDepartment(dept);
        dummyTeacher.setCourse(course);
        dummyTeacher.setRole(User.ROLE_TEACHER);
        return getResultsForTeacherStrict(dummyTeacher);
    }

    public List<ExamResult> getAllResults() {
        List<ExamResult> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT r.*, e.title as exam_title, e." + COLUMN_EXAM_PASS_MARK +
                " as exam_pass_mark, e." + COLUMN_EXAM_COURSE + " as exam_course, u.name as user_name, u." +
                COLUMN_USER_CODE_ID + " as student_code FROM " + TABLE_RESULTS + " r " +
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
        r.setCorrectCount(cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_RES_CORRECT)));
        r.setWrongCount(cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_RES_WRONG)));
        r.setTimeTakenSeconds(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_RES_TIME)));
        r.setTimestamp(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RES_DATE)));
        r.setPassed(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_RES_PASSED)) == 1);
        int passMarkIndex = cursor.getColumnIndex("exam_pass_mark");
        if (passMarkIndex != -1) {
            r.setPassMarkPercent(cursor.getInt(passMarkIndex));
        }
        r.setUserAnswers(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RES_ANSWERS)));
        if (cursor.getColumnIndex(COLUMN_RES_WARNINGS) != -1) {
            r.setCheatingWarnings(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_RES_WARNINGS)));
        }
        if (cursor.getColumnIndex(COLUMN_RES_EARNED_MARKS) != -1) {
            r.setEarnedMarks(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RES_EARNED_MARKS)));
        }
        int commentsIndex = cursor.getColumnIndex(COLUMN_RES_TEACHER_COMMENTS);
        if (commentsIndex >= 0) r.setTeacherComments(cursor.getString(commentsIndex));
        int startedAtIndex = cursor.getColumnIndex(COLUMN_RES_STARTED_AT);
        if (startedAtIndex >= 0) r.setStartedAt(cursor.getString(startedAtIndex));
        r.setExamTitle(cursor.getString(cursor.getColumnIndexOrThrow("exam_title")));
        r.setUserName(cursor.getString(cursor.getColumnIndexOrThrow("user_name")));
        int courseIndex = cursor.getColumnIndex("exam_course");
        if (courseIndex != -1) r.setCourseName(cursor.getString(courseIndex));
        int studentCodeIndex = cursor.getColumnIndex("student_code");
        if (studentCodeIndex != -1) r.setStudentCode(cursor.getString(studentCodeIndex));
        return r;
    }
}

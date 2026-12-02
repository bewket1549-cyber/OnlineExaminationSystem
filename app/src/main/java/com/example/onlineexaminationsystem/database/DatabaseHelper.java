package com.example.onlineexaminationsystem.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.onlineexaminationsystem.model.Exam;
import com.example.onlineexaminationsystem.model.ExamResult;
import com.example.onlineexaminationsystem.model.Question;
import com.example.onlineexaminationsystem.model.User;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "OnlineExamSystem.db";
    private static final int DATABASE_VERSION = 1;

    // Users Table
    private static final String TABLE_USERS = "users";
    private static final String COLUMN_USER_ID = "id";
    private static final String COLUMN_USER_NAME = "name";
    private static final String COLUMN_USER_EMAIL = "email";
    private static final String COLUMN_USER_PASSWORD = "password";
    private static final String COLUMN_USER_ROLE = "role";

    // Exams Table
    private static final String TABLE_EXAMS = "exams";
    private static final String COLUMN_EXAM_ID = "id";
    private static final String COLUMN_EXAM_TITLE = "title";
    private static final String COLUMN_EXAM_SUBJECT = "subject";
    private static final String COLUMN_EXAM_DURATION = "duration_minutes";
    private static final String COLUMN_EXAM_PASS_MARK = "pass_mark_percent";
    private static final String COLUMN_EXAM_CREATED_BY = "created_by";

    // Questions Table
    private static final String TABLE_QUESTIONS = "questions";
    private static final String COLUMN_Q_ID = "id";
    private static final String COLUMN_Q_EXAM_ID = "exam_id";
    private static final String COLUMN_Q_TEXT = "question_text";
    private static final String COLUMN_Q_OPT_A = "option_a";
    private static final String COLUMN_Q_OPT_B = "option_b";
    private static final String COLUMN_Q_OPT_C = "option_c";
    private static final String COLUMN_Q_OPT_D = "option_d";
    private static final String COLUMN_Q_CORRECT = "correct_option";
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

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_USERS_TABLE = "CREATE TABLE " + TABLE_USERS + "("
                + COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_USER_NAME + " TEXT,"
                + COLUMN_USER_EMAIL + " TEXT UNIQUE,"
                + COLUMN_USER_PASSWORD + " TEXT,"
                + COLUMN_USER_ROLE + " TEXT" + ")";

        String CREATE_EXAMS_TABLE = "CREATE TABLE " + TABLE_EXAMS + "("
                + COLUMN_EXAM_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_EXAM_TITLE + " TEXT,"
                + COLUMN_EXAM_SUBJECT + " TEXT,"
                + COLUMN_EXAM_DURATION + " INTEGER,"
                + COLUMN_EXAM_PASS_MARK + " INTEGER,"
                + COLUMN_EXAM_CREATED_BY + " INTEGER" + ")";

        String CREATE_QUESTIONS_TABLE = "CREATE TABLE " + TABLE_QUESTIONS + "("
                + COLUMN_Q_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_Q_EXAM_ID + " INTEGER,"
                + COLUMN_Q_TEXT + " TEXT,"
                + COLUMN_Q_OPT_A + " TEXT,"
                + COLUMN_Q_OPT_B + " TEXT,"
                + COLUMN_Q_OPT_C + " TEXT,"
                + COLUMN_Q_OPT_D + " TEXT,"
                + COLUMN_Q_CORRECT + " INTEGER,"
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
                + COLUMN_RES_PASSED + " INTEGER" + ")";

        db.execSQL(CREATE_USERS_TABLE);
        db.execSQL(CREATE_EXAMS_TABLE);
        db.execSQL(CREATE_QUESTIONS_TABLE);
        db.execSQL(CREATE_RESULTS_TABLE);

        seedInitialData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RESULTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_QUESTIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_EXAMS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    private void seedInitialData(SQLiteDatabase db) {
        // Seed default Admin & Student
        ContentValues adminValues = new ContentValues();
        adminValues.put(COLUMN_USER_NAME, "Teacher Admin");
        adminValues.put(COLUMN_USER_EMAIL, "admin@exam.com");
        adminValues.put(COLUMN_USER_PASSWORD, "admin123");
        adminValues.put(COLUMN_USER_ROLE, "TEACHER");
        long adminId = db.insert(TABLE_USERS, null, adminValues);

        ContentValues studentValues = new ContentValues();
        studentValues.put(COLUMN_USER_NAME, "John Student");
        studentValues.put(COLUMN_USER_EMAIL, "student@exam.com");
        studentValues.put(COLUMN_USER_PASSWORD, "student123");
        studentValues.put(COLUMN_USER_ROLE, "STUDENT");
        db.insert(TABLE_USERS, null, studentValues);

        // Seed Exam 1: Android Development
        ContentValues exam1 = new ContentValues();
        exam1.put(COLUMN_EXAM_TITLE, "Android Fundamentals Quiz");
        exam1.put(COLUMN_EXAM_SUBJECT, "Mobile Development");
        exam1.put(COLUMN_EXAM_DURATION, 10);
        exam1.put(COLUMN_EXAM_PASS_MARK, 60);
        exam1.put(COLUMN_EXAM_CREATED_BY, adminId);
        long exam1Id = db.insert(TABLE_EXAMS, null, exam1);

        insertQuestion(db, exam1Id, "Which Android component presents a user interface screen?",
                "Service", "BroadcastReceiver", "Activity", "ContentProvider", 2,
                "An Activity provides a single screen with a user interface.");
        insertQuestion(db, exam1Id, "Which component runs long-running operations in background without UI?",
                "Activity", "Service", "Intent", "Fragment", 1,
                "A Service is designed for background processing without a UI.");
        insertQuestion(db, exam1Id, "What helper class manages SQLite database creation and version updates in Android?",
                "SQLiteOpenHelper", "SQLiteDatabase", "Cursor", "ContentValues", 0,
                "SQLiteOpenHelper manages database creation and version management.");
        insertQuestion(db, exam1Id, "Which XML file contains essential configuration & permissions for Android app?",
                "build.gradle", "AndroidManifest.xml", "strings.xml", "styles.xml", 1,
                "AndroidManifest.xml presents essential information about the application to the Android system.");
        insertQuestion(db, exam1Id, "Which layout allows flexible positioning of views relative to each other?",
                "LinearLayout", "FrameLayout", "ConstraintLayout", "TableLayout", 2,
                "ConstraintLayout positions child views using spatial constraints relative to other views or parent.");

        // Seed Exam 2: Java Programming Essentials
        ContentValues exam2 = new ContentValues();
        exam2.put(COLUMN_EXAM_TITLE, "Java Core Concepts");
        exam2.put(COLUMN_EXAM_SUBJECT, "Programming");
        exam2.put(COLUMN_EXAM_DURATION, 10);
        exam2.put(COLUMN_EXAM_PASS_MARK, 60);
        exam2.put(COLUMN_EXAM_CREATED_BY, adminId);
        long exam2Id = db.insert(TABLE_EXAMS, null, exam2);

        insertQuestion(db, exam2Id, "Which OOP concept allows a class to derive features from another parent class?",
                "Encapsulation", "Polymorphism", "Inheritance", "Abstraction", 2,
                "Inheritance enables a subclass to acquire properties and methods from a superclass.");
        insertQuestion(db, exam2Id, "Which keyword prevents a method from being overridden in Java?",
                "static", "final", "abstract", "private", 1,
                "Declaring a method final prevents it from being overridden by subclasses.");
        insertQuestion(db, exam2Id, "What is the ultimate root superclass of all classes in Java?",
                "java.lang.Object", "java.lang.System", "java.lang.Class", "java.lang.Main", 0,
                "Object is the root class of the Java class hierarchy.");
        insertQuestion(db, exam2Id, "Which collection interface does NOT allow duplicate elements?",
                "List", "Set", "Queue", "ArrayList", 1,
                "A Set is a collection that cannot contain duplicate elements.");
        insertQuestion(db, exam2Id, "What exception is thrown when an invalid index of an array is accessed?",
                "NullPointerException", "IllegalArgumentException", "ArrayIndexOutOfBoundsException", "IOException", 2,
                "ArrayIndexOutOfBoundsException is thrown to signal that an array index is out of range.");

        // Seed Exam 3: Computer Science & Science
        ContentValues exam3 = new ContentValues();
        exam3.put(COLUMN_EXAM_TITLE, "General Computer Science");
        exam3.put(COLUMN_EXAM_SUBJECT, "Computer Science");
        exam3.put(COLUMN_EXAM_DURATION, 8);
        exam3.put(COLUMN_EXAM_PASS_MARK, 50);
        exam3.put(COLUMN_EXAM_CREATED_BY, adminId);
        long exam3Id = db.insert(TABLE_EXAMS, null, exam3);

        insertQuestion(db, exam3Id, "What does CPU stand for?",
                "Central Process Unit", "Central Processing Unit", "Computer Personal Unit", "Central Program Utility", 1,
                "CPU stands for Central Processing Unit.");
        insertQuestion(db, exam3Id, "Which data structure follows the First-In-First-Out (FIFO) principle?",
                "Stack", "Array", "Queue", "Tree", 2,
                "Queue operates on First-In-First-Out basis.");
        insertQuestion(db, exam3Id, "What does HTTP stand for?",
                "HyperText Transfer Protocol", "HighText Transfer Protocol", "HyperText Test Product", "Heavy Transfer Text Protocol", 0,
                "HTTP stands for HyperText Transfer Protocol.");
        insertQuestion(db, exam3Id, "Which language is primarily used for styling web documents?",
                "HTML", "CSS", "SQL", "JavaScript", 1,
                "CSS (Cascading Style Sheets) describes how HTML elements are to be displayed.");
        insertQuestion(db, exam3Id, "In binary code, what two digits are used?",
                "1 and 2", "0 and 1", "0 and 2", "1 and 10", 1,
                "Binary system represents numbers using only digits 0 and 1.");
    }

    private void insertQuestion(SQLiteDatabase db, long examId, String text, String optA, String optB, String optC, String optD, int correctOpt, String explanation) {
        ContentValues q = new ContentValues();
        q.put(COLUMN_Q_EXAM_ID, examId);
        q.put(COLUMN_Q_TEXT, text);
        q.put(COLUMN_Q_OPT_A, optA);
        q.put(COLUMN_Q_OPT_B, optB);
        q.put(COLUMN_Q_OPT_C, optC);
        q.put(COLUMN_Q_OPT_D, optD);
        q.put(COLUMN_Q_CORRECT, correctOpt);
        q.put(COLUMN_Q_EXPLANATION, explanation);
        db.insert(TABLE_QUESTIONS, null, q);
    }

    // --- USER CRUD ---

    public boolean registerUser(User user) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_NAME, user.getName());
        values.put(COLUMN_USER_EMAIL, user.getEmail().trim().toLowerCase());
        values.put(COLUMN_USER_PASSWORD, user.getPassword());
        values.put(COLUMN_USER_ROLE, user.getRole());

        long result = db.insert(TABLE_USERS, null, values);
        return result != -1;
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

    public User authenticateUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, null,
                COLUMN_USER_EMAIL + "=? AND " + COLUMN_USER_PASSWORD + "=?",
                new String[]{email.trim().toLowerCase(), password}, null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            User user = new User(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_NAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_EMAIL)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_PASSWORD)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_ROLE))
            );
            cursor.close();
            return user;
        }
        if (cursor != null) cursor.close();
        return null;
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
                Exam exam = new Exam(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_EXAM_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EXAM_TITLE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EXAM_SUBJECT)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_EXAM_DURATION)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_EXAM_PASS_MARK)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_EXAM_CREATED_BY))
                );
                exam.setQuestionCount(cursor.getInt(cursor.getColumnIndexOrThrow("q_count")));
                list.add(exam);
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
            Exam exam = new Exam(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_EXAM_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EXAM_TITLE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EXAM_SUBJECT)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_EXAM_DURATION)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_EXAM_PASS_MARK)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_EXAM_CREATED_BY))
            );
            cursor.close();
            exam.setQuestionCount(getQuestionCountForExam(examId));
            return exam;
        }
        if (cursor != null) cursor.close();
        return null;
    }

    public long addExam(Exam exam) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COLUMN_EXAM_TITLE, exam.getTitle());
        v.put(COLUMN_EXAM_SUBJECT, exam.getSubject());
        v.put(COLUMN_EXAM_DURATION, exam.getDurationMinutes());
        v.put(COLUMN_EXAM_PASS_MARK, exam.getPassMarkPercent());
        v.put(COLUMN_EXAM_CREATED_BY, exam.getCreatedBy());
        return db.insert(TABLE_EXAMS, null, v);
    }

    public boolean deleteExam(int examId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_QUESTIONS, COLUMN_Q_EXAM_ID + "=?", new String[]{String.valueOf(examId)});
        db.delete(TABLE_RESULTS, COLUMN_RES_EXAM_ID + "=?", new String[]{String.valueOf(examId)});
        int count = db.delete(TABLE_EXAMS, COLUMN_EXAM_ID + "=?", new String[]{String.valueOf(examId)});
        return count > 0;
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
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_Q_TEXT)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_Q_OPT_A)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_Q_OPT_B)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_Q_OPT_C)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_Q_OPT_D)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_Q_CORRECT)),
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
        v.put(COLUMN_Q_TEXT, question.getQuestionText());
        v.put(COLUMN_Q_OPT_A, question.getOptionA());
        v.put(COLUMN_Q_OPT_B, question.getOptionB());
        v.put(COLUMN_Q_OPT_C, question.getOptionC());
        v.put(COLUMN_Q_OPT_D, question.getOptionD());
        v.put(COLUMN_Q_CORRECT, question.getCorrectOption());
        v.put(COLUMN_Q_EXPLANATION, question.getExplanation());
        return db.insert(TABLE_QUESTIONS, null, v);
    }

    public boolean deleteQuestion(int questionId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_QUESTIONS, COLUMN_Q_ID + "=?", new String[]{String.valueOf(questionId)});
        return rows > 0;
    }

    // --- RESULT CRUD ---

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
        r.setExamTitle(cursor.getString(cursor.getColumnIndexOrThrow("exam_title")));
        r.setUserName(cursor.getString(cursor.getColumnIndexOrThrow("user_name")));
        return r;
    }
}

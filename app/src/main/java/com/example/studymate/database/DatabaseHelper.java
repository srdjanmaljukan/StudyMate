package com.example.studymate.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "studymate.db";
    private static final int DATABASE_VERSION = 3; // Povećana verzija!

    // ==================== TABELA: users ====================
    public static final String TABLE_USERS = "users";
    public static final String USERS_ID = "id";
    public static final String USERS_NAME = "name";
    public static final String USERS_EMAIL = "email";
    public static final String USERS_PASSWORD = "password";
    public static final String USERS_PROFILE_IMAGE = "profile_image";

    private static final String CREATE_TABLE_USERS =
            "CREATE TABLE " + TABLE_USERS + " (" +
                    USERS_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    USERS_NAME + " TEXT NOT NULL, " +
                    USERS_EMAIL + " TEXT NOT NULL UNIQUE, " +
                    USERS_PASSWORD + " TEXT NOT NULL, " +
                    USERS_PROFILE_IMAGE + " TEXT" + ");";

    // ==================== TABELA: subjects ====================
    public static final String TABLE_SUBJECTS = "subjects";
    public static final String SUBJECTS_ID = "id";
    public static final String SUBJECTS_NAME = "name";
    public static final String SUBJECTS_PROFESSOR = "professor";
    public static final String SUBJECTS_SEMESTER = "semester";
    public static final String SUBJECTS_IS_FINALIZED = "is_finalized";
    public static final String SUBJECTS_FINAL_GRADE = "final_grade";

    private static final String CREATE_TABLE_SUBJECTS =
            "CREATE TABLE " + TABLE_SUBJECTS + " (" +
                    SUBJECTS_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    SUBJECTS_NAME + " TEXT NOT NULL, " +
                    SUBJECTS_PROFESSOR + " TEXT, " +
                    SUBJECTS_SEMESTER + " INTEGER NOT NULL, " +
                    SUBJECTS_IS_FINALIZED + " INTEGER DEFAULT 0, " +
                    SUBJECTS_FINAL_GRADE + " INTEGER DEFAULT 0" + ");";

    // ==================== TABELA: grades ====================
    public static final String TABLE_GRADES = "grades";
    public static final String GRADES_ID = "id";
    public static final String GRADES_SUBJECT_ID = "subject_id";
    public static final String GRADES_POINTS = "points";
    public static final String GRADES_DESCRIPTION = "description";
    public static final String GRADES_DATE = "date";

    private static final String CREATE_TABLE_GRADES =
            "CREATE TABLE " + TABLE_GRADES + " (" +
                    GRADES_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    GRADES_SUBJECT_ID + " INTEGER NOT NULL, " +
                    GRADES_POINTS + " INTEGER NOT NULL, " +
                    GRADES_DESCRIPTION + " TEXT, " +
                    GRADES_DATE + " TEXT, " +
                    "FOREIGN KEY(" + GRADES_SUBJECT_ID + ") REFERENCES " + TABLE_SUBJECTS + "(" + SUBJECTS_ID + ")" + ");";

    // ==================== TABELA: tasks ====================
    public static final String TABLE_TASKS = "tasks";
    public static final String TASKS_ID = "id";
    public static final String TASKS_TITLE = "title";
    public static final String TASKS_DESCRIPTION = "description";
    public static final String TASKS_DEADLINE = "deadline";
    public static final String TASKS_PRIORITY = "priority";
    public static final String TASKS_IS_DONE = "is_done";

    private static final String CREATE_TABLE_TASKS =
            "CREATE TABLE " + TABLE_TASKS + " (" +
                    TASKS_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    TASKS_TITLE + " TEXT NOT NULL, " +
                    TASKS_DESCRIPTION + " TEXT, " +
                    TASKS_DEADLINE + " TEXT, " +
                    TASKS_PRIORITY + " TEXT DEFAULT 'medium', " +
                    TASKS_IS_DONE + " INTEGER DEFAULT 0" + ");";

    // ==================== TABELA: contacts ====================
    public static final String TABLE_CONTACTS = "contacts";
    public static final String CONTACTS_ID = "id";
    public static final String CONTACTS_NAME = "name";
    public static final String CONTACTS_EMAIL = "email";
    public static final String CONTACTS_SUBJECT = "subject";
    public static final String CONTACTS_IMAGE_RES = "image_res";

    private static final String CREATE_TABLE_CONTACTS =
            "CREATE TABLE " + TABLE_CONTACTS + " (" +
                    CONTACTS_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    CONTACTS_NAME + " TEXT NOT NULL, " +
                    CONTACTS_EMAIL + " TEXT, " +
                    CONTACTS_SUBJECT + " TEXT, " +
                    CONTACTS_IMAGE_RES + " TEXT DEFAULT 'prof_default'" + ");";

    // ==================== TABELA: schedule ====================
    public static final String TABLE_SCHEDULE = "schedule";
    public static final String SCHEDULE_ID = "id";
    public static final String SCHEDULE_DAY = "day_of_week";
    public static final String SCHEDULE_SUBJECT = "subject_name";
    public static final String SCHEDULE_TIME_FROM = "time_from";
    public static final String SCHEDULE_TIME_TO = "time_to";
    public static final String SCHEDULE_ROOM = "room";

    private static final String CREATE_TABLE_SCHEDULE =
            "CREATE TABLE " + TABLE_SCHEDULE + " (" +
                    SCHEDULE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    SCHEDULE_DAY + " INTEGER NOT NULL, " +
                    SCHEDULE_SUBJECT + " TEXT NOT NULL, " +
                    SCHEDULE_TIME_FROM + " TEXT, " +
                    SCHEDULE_TIME_TO + " TEXT, " +
                    SCHEDULE_ROOM + " TEXT" + ");";

    // ==================== Singleton ====================
    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_USERS);
        db.execSQL(CREATE_TABLE_SUBJECTS);
        db.execSQL(CREATE_TABLE_GRADES);
        db.execSQL(CREATE_TABLE_TASKS);
        db.execSQL(CREATE_TABLE_CONTACTS);
        db.execSQL(CREATE_TABLE_SCHEDULE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SCHEDULE);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_GRADES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SUBJECTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TASKS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CONTACTS);
        onCreate(db);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }
}
package com.example.studymate.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.studymate.models.Contact;
import com.example.studymate.models.Grade;
import com.example.studymate.models.ScheduleEntry;
import com.example.studymate.models.Subject;
import com.example.studymate.models.Task;
import com.example.studymate.models.User;

import java.util.ArrayList;
import java.util.List;

public class DatabaseManager {

    private final DatabaseHelper dbHelper;

    public DatabaseManager(Context context) {
        dbHelper = DatabaseHelper.getInstance(context);
    }

    // ============================================================
    //  KORISNICI
    // ============================================================

    public long registerUser(User user) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.USERS_NAME, user.getName());
        values.put(DatabaseHelper.USERS_EMAIL, user.getEmail());
        values.put(DatabaseHelper.USERS_PASSWORD, user.getPassword());
        values.put(DatabaseHelper.USERS_PROFILE_IMAGE, user.getProfileImage());
        long id = db.insert(DatabaseHelper.TABLE_USERS, null, values);
        db.close();
        return id;
    }

    public User loginUser(String email, String password) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(
                DatabaseHelper.TABLE_USERS, null,
                DatabaseHelper.USERS_EMAIL + "=? AND " + DatabaseHelper.USERS_PASSWORD + "=?",
                new String[]{email, password}, null, null, null
        );
        User user = null;
        if (cursor != null && cursor.moveToFirst()) {
            user = cursorToUser(cursor);
            cursor.close();
        }
        db.close();
        return user;
    }

    public boolean emailExists(String email) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(DatabaseHelper.TABLE_USERS,
                new String[]{DatabaseHelper.USERS_ID},
                DatabaseHelper.USERS_EMAIL + "=?",
                new String[]{email}, null, null, null);
        boolean exists = cursor != null && cursor.getCount() > 0;
        if (cursor != null) cursor.close();
        db.close();
        return exists;
    }

    public boolean updateUser(User user) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.USERS_NAME, user.getName());
        values.put(DatabaseHelper.USERS_PROFILE_IMAGE, user.getProfileImage());
        int rows = db.update(DatabaseHelper.TABLE_USERS, values,
                DatabaseHelper.USERS_ID + "=?",
                new String[]{String.valueOf(user.getId())});
        db.close();
        return rows > 0;
    }

    public User getUserById(int id) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(DatabaseHelper.TABLE_USERS, null,
                DatabaseHelper.USERS_ID + "=?",
                new String[]{String.valueOf(id)}, null, null, null);
        User user = null;
        if (cursor != null && cursor.moveToFirst()) {
            user = cursorToUser(cursor);
            cursor.close();
        }
        db.close();
        return user;
    }

    private User cursorToUser(Cursor cursor) {
        return new User(
                cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.USERS_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.USERS_NAME)),
                cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.USERS_EMAIL)),
                cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.USERS_PASSWORD)),
                cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.USERS_PROFILE_IMAGE))
        );
    }

    // ============================================================
    //  PREDMETI
    // ============================================================

    public long addSubject(Subject subject) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.SUBJECTS_NAME, subject.getName());
        values.put(DatabaseHelper.SUBJECTS_PROFESSOR, subject.getProfessor());
        values.put(DatabaseHelper.SUBJECTS_SEMESTER, subject.getSemester());
        values.put(DatabaseHelper.SUBJECTS_IS_FINALIZED, 0);
        values.put(DatabaseHelper.SUBJECTS_FINAL_GRADE, 0);
        long id = db.insert(DatabaseHelper.TABLE_SUBJECTS, null, values);
        db.close();
        return id;
    }

    public List<Subject> getAllSubjects() {
        List<Subject> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(DatabaseHelper.TABLE_SUBJECTS, null, null, null, null, null,
                DatabaseHelper.SUBJECTS_SEMESTER + " ASC, " + DatabaseHelper.SUBJECTS_NAME + " ASC");
        if (cursor != null && cursor.moveToFirst()) {
            do { list.add(cursorToSubject(cursor)); } while (cursor.moveToNext());
            cursor.close();
        }
        db.close();
        return list;
    }

    public List<Subject> getSubjectsBySemester(int semester) {
        List<Subject> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(DatabaseHelper.TABLE_SUBJECTS, null,
                DatabaseHelper.SUBJECTS_SEMESTER + "=?",
                new String[]{String.valueOf(semester)},
                null, null, DatabaseHelper.SUBJECTS_NAME + " ASC");
        if (cursor != null && cursor.moveToFirst()) {
            do {
                Subject subject = cursorToSubject(cursor);
                subject.setTotalPoints(getTotalPoints(subject.getId()));
                list.add(subject);
            } while (cursor.moveToNext());
            cursor.close();
        }
        db.close();
        return list;
    }

    public boolean updateSubject(Subject subject) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.SUBJECTS_NAME, subject.getName());
        values.put(DatabaseHelper.SUBJECTS_PROFESSOR, subject.getProfessor());
        values.put(DatabaseHelper.SUBJECTS_SEMESTER, subject.getSemester());
        int rows = db.update(DatabaseHelper.TABLE_SUBJECTS, values,
                DatabaseHelper.SUBJECTS_ID + "=?",
                new String[]{String.valueOf(subject.getId())});
        db.close();
        return rows > 0;
    }

    public boolean deleteSubject(int subjectId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete(DatabaseHelper.TABLE_GRADES,
                DatabaseHelper.GRADES_SUBJECT_ID + "=?",
                new String[]{String.valueOf(subjectId)});
        int rows = db.delete(DatabaseHelper.TABLE_SUBJECTS,
                DatabaseHelper.SUBJECTS_ID + "=?",
                new String[]{String.valueOf(subjectId)});
        db.close();
        return rows > 0;
    }

    public boolean finalizeSubject(int subjectId) {
        int totalPoints = getTotalPoints(subjectId);
        int finalGrade = calculateGrade(totalPoints);
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.SUBJECTS_IS_FINALIZED, 1);
        values.put(DatabaseHelper.SUBJECTS_FINAL_GRADE, finalGrade);
        int rows = db.update(DatabaseHelper.TABLE_SUBJECTS, values,
                DatabaseHelper.SUBJECTS_ID + "=?",
                new String[]{String.valueOf(subjectId)});
        db.close();
        return rows > 0;
    }

    public int calculateGrade(int totalPoints) {
        if (totalPoints <= 50) return 5;
        else if (totalPoints <= 60) return 6;
        else if (totalPoints <= 70) return 7;
        else if (totalPoints <= 80) return 8;
        else if (totalPoints <= 90) return 9;
        else return 10;
    }

    public int getTotalPoints(int subjectId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT SUM(" + DatabaseHelper.GRADES_POINTS + ") FROM " + DatabaseHelper.TABLE_GRADES +
                        " WHERE " + DatabaseHelper.GRADES_SUBJECT_ID + "=?",
                new String[]{String.valueOf(subjectId)}
        );
        int total = 0;
        if (cursor != null && cursor.moveToFirst()) {
            total = cursor.getInt(0);
            cursor.close();
        }
        db.close();
        return total;
    }

    private Subject cursorToSubject(Cursor cursor) {
        return new Subject(
                cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.SUBJECTS_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.SUBJECTS_NAME)),
                cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.SUBJECTS_PROFESSOR)),
                cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.SUBJECTS_SEMESTER)),
                cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.SUBJECTS_IS_FINALIZED)) == 1,
                cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.SUBJECTS_FINAL_GRADE))
        );
    }

    // ============================================================
    //  OCJENE
    // ============================================================

    public long addGrade(Grade grade) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.GRADES_SUBJECT_ID, grade.getSubjectId());
        values.put(DatabaseHelper.GRADES_POINTS, grade.getPoints());
        values.put(DatabaseHelper.GRADES_DESCRIPTION, grade.getDescription());
        values.put(DatabaseHelper.GRADES_DATE, grade.getDate());
        long id = db.insert(DatabaseHelper.TABLE_GRADES, null, values);
        db.close();
        return id;
    }

    public List<Grade> getGradesBySubject(int subjectId) {
        List<Grade> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(DatabaseHelper.TABLE_GRADES, null,
                DatabaseHelper.GRADES_SUBJECT_ID + "=?",
                new String[]{String.valueOf(subjectId)},
                null, null, DatabaseHelper.GRADES_DATE + " ASC");
        if (cursor != null && cursor.moveToFirst()) {
            do {
                list.add(new Grade(
                        cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.GRADES_ID)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.GRADES_SUBJECT_ID)),
                        "",
                        cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.GRADES_POINTS)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.GRADES_DESCRIPTION)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.GRADES_DATE))
                ));
            } while (cursor.moveToNext());
            cursor.close();
        }
        db.close();
        return list;
    }

    public List<Grade> getAllGrades() {
        List<Grade> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String query = "SELECT g.*, s." + DatabaseHelper.SUBJECTS_NAME +
                " FROM " + DatabaseHelper.TABLE_GRADES + " g " +
                " JOIN " + DatabaseHelper.TABLE_SUBJECTS + " s " +
                " ON g." + DatabaseHelper.GRADES_SUBJECT_ID + " = s." + DatabaseHelper.SUBJECTS_ID +
                " ORDER BY g." + DatabaseHelper.GRADES_DATE + " DESC";
        Cursor cursor = db.rawQuery(query, null);
        if (cursor != null && cursor.moveToFirst()) {
            do {
                list.add(new Grade(
                        cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.GRADES_ID)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.GRADES_SUBJECT_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.SUBJECTS_NAME)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.GRADES_POINTS)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.GRADES_DESCRIPTION)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.GRADES_DATE))
                ));
            } while (cursor.moveToNext());
            cursor.close();
        }
        db.close();
        return list;
    }

    public boolean deleteGrade(int gradeId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rows = db.delete(DatabaseHelper.TABLE_GRADES,
                DatabaseHelper.GRADES_ID + "=?",
                new String[]{String.valueOf(gradeId)});
        db.close();
        return rows > 0;
    }

    // ============================================================
    //  ZADACI
    // ============================================================

    public long addTask(Task task) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.TASKS_TITLE, task.getTitle());
        values.put(DatabaseHelper.TASKS_DESCRIPTION, task.getDescription());
        values.put(DatabaseHelper.TASKS_DEADLINE, task.getDeadline());
        values.put(DatabaseHelper.TASKS_PRIORITY, task.getPriority());
        values.put(DatabaseHelper.TASKS_IS_DONE, task.isDone() ? 1 : 0);
        long id = db.insert(DatabaseHelper.TABLE_TASKS, null, values);
        db.close();
        return id;
    }

    public List<Task> getAllTasks() {
        List<Task> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(DatabaseHelper.TABLE_TASKS, null, null, null, null, null,
                DatabaseHelper.TASKS_IS_DONE + " ASC, " + DatabaseHelper.TASKS_DEADLINE + " ASC");
        if (cursor != null && cursor.moveToFirst()) {
            do { list.add(cursorToTask(cursor)); } while (cursor.moveToNext());
            cursor.close();
        }
        db.close();
        return list;
    }

    public List<Task> getPendingTasks() {
        List<Task> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(DatabaseHelper.TABLE_TASKS, null,
                DatabaseHelper.TASKS_IS_DONE + "=0",
                null, null, null, DatabaseHelper.TASKS_DEADLINE + " ASC");
        if (cursor != null && cursor.moveToFirst()) {
            do { list.add(cursorToTask(cursor)); } while (cursor.moveToNext());
            cursor.close();
        }
        db.close();
        return list;
    }

    public boolean toggleTaskDone(int taskId, boolean isDone) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.TASKS_IS_DONE, isDone ? 1 : 0);
        int rows = db.update(DatabaseHelper.TABLE_TASKS, values,
                DatabaseHelper.TASKS_ID + "=?",
                new String[]{String.valueOf(taskId)});
        db.close();
        return rows > 0;
    }

    public boolean updateTask(Task task) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.TASKS_TITLE, task.getTitle());
        values.put(DatabaseHelper.TASKS_DESCRIPTION, task.getDescription());
        values.put(DatabaseHelper.TASKS_DEADLINE, task.getDeadline());
        values.put(DatabaseHelper.TASKS_PRIORITY, task.getPriority());
        values.put(DatabaseHelper.TASKS_IS_DONE, task.isDone() ? 1 : 0);
        int rows = db.update(DatabaseHelper.TABLE_TASKS, values,
                DatabaseHelper.TASKS_ID + "=?",
                new String[]{String.valueOf(task.getId())});
        db.close();
        return rows > 0;
    }

    public boolean deleteTask(int taskId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rows = db.delete(DatabaseHelper.TABLE_TASKS,
                DatabaseHelper.TASKS_ID + "=?",
                new String[]{String.valueOf(taskId)});
        db.close();
        return rows > 0;
    }

    private Task cursorToTask(Cursor cursor) {
        return new Task(
                cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.TASKS_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.TASKS_TITLE)),
                cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.TASKS_DESCRIPTION)),
                cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.TASKS_DEADLINE)),
                cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.TASKS_PRIORITY)),
                cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.TASKS_IS_DONE)) == 1
        );
    }

    // ============================================================
    //  KONTAKTI
    // ============================================================

    public long addContact(Contact contact) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.CONTACTS_NAME, contact.getName());
        values.put(DatabaseHelper.CONTACTS_EMAIL, contact.getEmail());
        values.put(DatabaseHelper.CONTACTS_SUBJECT, contact.getSubject());
        values.put(DatabaseHelper.CONTACTS_IMAGE_RES, contact.getImageRes());
        long id = db.insert(DatabaseHelper.TABLE_CONTACTS, null, values);
        db.close();
        return id;
    }

    public List<Contact> getAllContacts() {
        List<Contact> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(DatabaseHelper.TABLE_CONTACTS, null, null, null, null, null,
                DatabaseHelper.CONTACTS_NAME + " ASC");
        if (cursor != null && cursor.moveToFirst()) {
            do { list.add(cursorToContact(cursor)); } while (cursor.moveToNext());
            cursor.close();
        }
        db.close();
        return list;
    }

    public List<Contact> searchContacts(String query) {
        List<Contact> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(DatabaseHelper.TABLE_CONTACTS, null,
                DatabaseHelper.CONTACTS_NAME + " LIKE ?",
                new String[]{"%" + query + "%"},
                null, null, DatabaseHelper.CONTACTS_NAME + " ASC");
        if (cursor != null && cursor.moveToFirst()) {
            do { list.add(cursorToContact(cursor)); } while (cursor.moveToNext());
            cursor.close();
        }
        db.close();
        return list;
    }

    public boolean updateContact(Contact contact) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.CONTACTS_NAME, contact.getName());
        values.put(DatabaseHelper.CONTACTS_EMAIL, contact.getEmail());
        values.put(DatabaseHelper.CONTACTS_SUBJECT, contact.getSubject());
        values.put(DatabaseHelper.CONTACTS_IMAGE_RES, contact.getImageRes());
        int rows = db.update(DatabaseHelper.TABLE_CONTACTS, values,
                DatabaseHelper.CONTACTS_ID + "=?",
                new String[]{String.valueOf(contact.getId())});
        db.close();
        return rows > 0;
    }

    public boolean deleteContact(int contactId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rows = db.delete(DatabaseHelper.TABLE_CONTACTS,
                DatabaseHelper.CONTACTS_ID + "=?",
                new String[]{String.valueOf(contactId)});
        db.close();
        return rows > 0;
    }

    private Contact cursorToContact(Cursor cursor) {
        return new Contact(
                cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.CONTACTS_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.CONTACTS_NAME)),
                cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.CONTACTS_EMAIL)),
                cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.CONTACTS_SUBJECT)),
                cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.CONTACTS_IMAGE_RES))
        );
    }

    // ============================================================
    //  RASPORED
    // ============================================================

    public long addScheduleEntry(ScheduleEntry entry) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.SCHEDULE_DAY, entry.getDayOfWeek());
        values.put(DatabaseHelper.SCHEDULE_SUBJECT, entry.getSubjectName());
        values.put(DatabaseHelper.SCHEDULE_TIME_FROM, entry.getTimeFrom());
        values.put(DatabaseHelper.SCHEDULE_TIME_TO, entry.getTimeTo());
        values.put(DatabaseHelper.SCHEDULE_ROOM, entry.getRoom());
        long id = db.insert(DatabaseHelper.TABLE_SCHEDULE, null, values);
        db.close();
        return id;
    }

    public List<ScheduleEntry> getScheduleEntriesByDay(int dayOfWeek) {
        List<ScheduleEntry> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(DatabaseHelper.TABLE_SCHEDULE, null,
                DatabaseHelper.SCHEDULE_DAY + "=?",
                new String[]{String.valueOf(dayOfWeek)},
                null, null, DatabaseHelper.SCHEDULE_TIME_FROM + " ASC");
        if (cursor != null && cursor.moveToFirst()) {
            do {
                list.add(new ScheduleEntry(
                        cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.SCHEDULE_ID)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.SCHEDULE_DAY)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.SCHEDULE_SUBJECT)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.SCHEDULE_TIME_FROM)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.SCHEDULE_TIME_TO)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.SCHEDULE_ROOM))
                ));
            } while (cursor.moveToNext());
            cursor.close();
        }
        db.close();
        return list;
    }

    public boolean deleteScheduleEntry(int entryId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rows = db.delete(DatabaseHelper.TABLE_SCHEDULE,
                DatabaseHelper.SCHEDULE_ID + "=?",
                new String[]{String.valueOf(entryId)});
        db.close();
        return rows > 0;
    }
}
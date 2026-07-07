package com.example.studymate.utils;

import android.util.Patterns;

public class ValidationUtils {

    /** Provjeri da li je string prazan ili null. */
    public static boolean isEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }

    /** Provjeri da li je email validan. */
    public static boolean isValidEmail(String email) {
        return !isEmpty(email) && Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    /** Provjeri da li je lozinka dovoljno duga (min 6 znakova). */
    public static boolean isValidPassword(String password) {
        return !isEmpty(password) && password.length() >= 6;
    }

    /** Provjeri da li se lozinke poklapaju. */
    public static boolean passwordsMatch(String password, String confirmPassword) {
        return password != null && password.equals(confirmPassword);
    }

    /** Provjeri da li je ocjena u validnom opsegu (6-10). */
    public static boolean isValidGrade(int grade) {
        return grade >= 6 && grade <= 10;
    }

    /** Provjeri da li je semestar u validnom opsegu (1-8). */
    public static boolean isValidSemester(int semester) {
        return semester >= 1 && semester <= 8;
    }

    /** Kapitalizuj prvi karakter stringa. */
    public static String capitalize(String text) {
        if (isEmpty(text)) return text;
        return text.substring(0, 1).toUpperCase() + text.substring(1).toLowerCase();
    }
}

package com.example.groupexpensetracker.utils;

import android.content.Context;

import com.google.firebase.auth.FirebaseAuth;

/**
 * Thin SharedPreferences helper.
 * Firebase Auth is the source of truth for authentication state.
 * AppPrefs only caches the display name so the rest of the app can
 * read it synchronously without network calls.
 */
public class AppPrefs {
    private static final String PREF_NAME    = "GroupExpensePrefs";
    private static final String KEY_FULL_NAME = "user_name";
    private static final String KEY_EMAIL     = "email";

    /** Cache display name and email after a successful Firebase sign-in/registration. */
    public static void saveLoginSession(Context ctx, String email, String fullName) {
        ctx.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_EMAIL,     email.trim().toLowerCase())
                .putString(KEY_FULL_NAME, fullName)
                .apply();
    }

    /** Full display name used as member name inside rooms. */
    public static String getUserName(Context ctx) {
        return ctx.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                .getString(KEY_FULL_NAME, "");
    }

    /** Email address used for login. */
    public static String getEmail(Context ctx) {
        return ctx.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                .getString(KEY_EMAIL, "");
    }

    /**
     * Auth check delegates to Firebase so it is always accurate,
     * even after a token expiry or remote sign-out.
     */
    public static boolean isLoggedIn(Context ctx) {
        return FirebaseAuth.getInstance().getCurrentUser() != null;
    }

    /** Clear local cache. Call AFTER FirebaseAuth.getInstance().signOut(). */
    public static void logout(Context ctx) {
        ctx.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                .edit().clear().apply();
    }
}

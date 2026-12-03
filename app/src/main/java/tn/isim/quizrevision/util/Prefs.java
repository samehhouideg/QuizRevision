package tn.isim.quizrevision.util;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

/** SharedPreferences (écriture avec apply()) : thème sombre et nombre de questions par quiz. */
public final class Prefs {
    private static final String FILE = "quiz_prefs";
    private static final String KEY_DARK = "dark_mode";
    private static final String KEY_NB = "nb_questions";

    /** 0 = toutes les questions de la catégorie. */
    public static final int NB_TOUTES = 0;

    private Prefs() {}

    private static SharedPreferences sp(Context c) {
        return c.getApplicationContext().getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    public static boolean isDark(Context c) {
        return sp(c).getBoolean(KEY_DARK, false);
    }

    public static void setDark(Context c, boolean dark) {
        sp(c).edit().putBoolean(KEY_DARK, dark).apply();
    }

    public static int getNbQuestions(Context c) {
        return sp(c).getInt(KEY_NB, 10);
    }

    public static void setNbQuestions(Context c, int nb) {
        sp(c).edit().putInt(KEY_NB, nb).apply();
    }

    public static void applyTheme(Context c) {
        AppCompatDelegate.setDefaultNightMode(
                isDark(c) ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
    }
}

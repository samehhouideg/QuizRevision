package tn.isim.quizrevision;

import android.app.Application;

import tn.isim.quizrevision.util.Prefs;

public class QuizApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        Prefs.applyTheme(this);
    }
}

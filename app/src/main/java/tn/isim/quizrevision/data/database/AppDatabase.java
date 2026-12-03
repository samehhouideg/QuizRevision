package tn.isim.quizrevision.data.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import tn.isim.quizrevision.data.dao.CategorieDao;
import tn.isim.quizrevision.data.dao.QuestionDao;
import tn.isim.quizrevision.data.entity.Categorie;
import tn.isim.quizrevision.data.entity.Question;

@Database(entities = {Categorie.class, Question.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    public abstract CategorieDao categorieDao();

    public abstract QuestionDao questionDao();

    private static volatile AppDatabase INSTANCE;

    /** Un seul thread d'écriture : écritures ordonnées et hors du thread principal. */
    public static final ExecutorService databaseWriteExecutor = Executors.newSingleThreadExecutor();

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            "quiz_db").build();
                }
            }
        }
        return INSTANCE;
    }
}

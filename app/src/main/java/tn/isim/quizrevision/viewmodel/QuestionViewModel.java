package tn.isim.quizrevision.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import java.util.List;

import tn.isim.quizrevision.data.dao.QuestionDao;
import tn.isim.quizrevision.data.database.AppDatabase;
import tn.isim.quizrevision.data.entity.Question;

public class QuestionViewModel extends AndroidViewModel {

    private final QuestionDao dao;

    public QuestionViewModel(@NonNull Application application) {
        super(application);
        dao = AppDatabase.getInstance(application).questionDao();
    }

    public LiveData<List<Question>> getByCategorie(int categorieId) {
        return dao.getByCategorie(categorieId);
    }

    public void insert(Question q) {
        AppDatabase.databaseWriteExecutor.execute(() -> dao.insert(q));
    }

    public void update(Question q) {
        AppDatabase.databaseWriteExecutor.execute(() -> dao.update(q));
    }

    public void delete(Question q) {
        AppDatabase.databaseWriteExecutor.execute(() -> dao.delete(q));
    }
}

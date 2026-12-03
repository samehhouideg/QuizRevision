package tn.isim.quizrevision.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import java.util.List;

import tn.isim.quizrevision.data.dao.CategorieDao;
import tn.isim.quizrevision.data.database.AppDatabase;
import tn.isim.quizrevision.data.entity.Categorie;
import tn.isim.quizrevision.data.entity.CategorieStats;

public class CategorieViewModel extends AndroidViewModel {

    private final CategorieDao dao;

    public CategorieViewModel(@NonNull Application application) {
        super(application);
        dao = AppDatabase.getInstance(application).categorieDao();
    }

    public LiveData<List<CategorieStats>> getCategories() {
        return dao.getAllWithStats();
    }

    public LiveData<Categorie> getById(int id) {
        return dao.getById(id);
    }

    public void insert(Categorie c) {
        AppDatabase.databaseWriteExecutor.execute(() -> dao.insert(c));
    }

    public void update(Categorie c) {
        AppDatabase.databaseWriteExecutor.execute(() -> dao.update(c));
    }

    public void delete(Categorie c) {
        AppDatabase.databaseWriteExecutor.execute(() -> dao.delete(c));
    }

    public void majMeilleurScore(int id, int score) {
        AppDatabase.databaseWriteExecutor.execute(() -> dao.majMeilleurScore(id, score));
    }
}

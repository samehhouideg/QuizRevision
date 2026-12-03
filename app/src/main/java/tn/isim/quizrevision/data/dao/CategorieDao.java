package tn.isim.quizrevision.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

import tn.isim.quizrevision.data.entity.Categorie;
import tn.isim.quizrevision.data.entity.CategorieStats;

@Dao
public interface CategorieDao {
    @Insert
    long insert(Categorie c);

    @Update
    int update(Categorie c);

    @Delete
    int delete(Categorie c);

    @Query("SELECT c.*, (SELECT COUNT(*) FROM question WHERE categorieId = c.id) AS nbQuestions "
            + "FROM categorie c ORDER BY c.nom COLLATE NOCASE ASC")
    LiveData<List<CategorieStats>> getAllWithStats();

    @Query("SELECT * FROM categorie WHERE id = :id")
    LiveData<Categorie> getById(int id);

    /** Met à jour le meilleur score seulement s'il est battu. */
    @Query("UPDATE categorie SET meilleurScore = :score WHERE id = :id AND meilleurScore < :score")
    void majMeilleurScore(int id, int score);
}

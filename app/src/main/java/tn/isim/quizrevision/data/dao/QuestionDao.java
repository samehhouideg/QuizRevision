package tn.isim.quizrevision.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

import tn.isim.quizrevision.data.entity.Question;

@Dao
public interface QuestionDao {
    @Insert
    long insert(Question q);

    @Update
    int update(Question q);

    @Delete
    int delete(Question q);

    /** Requête paramétrée observable : questions d'une catégorie. */
    @Query("SELECT * FROM question WHERE categorieId = :categorieId ORDER BY id ASC")
    LiveData<List<Question>> getByCategorie(int categorieId);

    /** Version synchrone (à appeler hors du thread principal) pour lancer un quiz. */
    @Query("SELECT * FROM question WHERE categorieId = :categorieId")
    List<Question> getByCategorieSync(int categorieId);
}

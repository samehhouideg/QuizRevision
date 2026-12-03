package tn.isim.quizrevision.data.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import java.io.Serializable;

/**
 * Entité ENFANT (relation 1-N avec Categorie).
 * FK categorieId avec CASCADE : supprimer une catégorie supprime ses questions.
 */
@Entity(
        tableName = "question",
        foreignKeys = @ForeignKey(
                entity = Categorie.class,
                parentColumns = "id",
                childColumns = "categorieId",
                onDelete = ForeignKey.CASCADE),
        indices = {@Index("categorieId")})
public class Question implements Serializable {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public int categorieId;
    public String texte;
    public String reponse1;
    public String reponse2;
    public String reponse3;
    public String reponse4;
    /** Index de la bonne réponse : 0 à 3. */
    public int bonneReponse;

    /** Retourne la réponse numéro i (0 à 3). */
    public String reponse(int i) {
        switch (i) {
            case 0: return reponse1;
            case 1: return reponse2;
            case 2: return reponse3;
            default: return reponse4;
        }
    }
}

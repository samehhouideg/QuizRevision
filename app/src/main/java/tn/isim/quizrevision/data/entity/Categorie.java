package tn.isim.quizrevision.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.io.Serializable;

/** Entité PARENT : une catégorie de questions (ex. Android, Réseaux). */
@Entity(tableName = "categorie")
public class Categorie implements Serializable {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String nom;
    /** Meilleur score en % (-1 = jamais joué). */
    public int meilleurScore = -1;
}

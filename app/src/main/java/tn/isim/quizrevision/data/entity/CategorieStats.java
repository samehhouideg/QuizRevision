package tn.isim.quizrevision.data.entity;

import androidx.room.Embedded;

/** Résultat d'une requête : une catégorie + son nombre de questions. */
public class CategorieStats {
    @Embedded
    public Categorie categorie;
    public int nbQuestions;
}

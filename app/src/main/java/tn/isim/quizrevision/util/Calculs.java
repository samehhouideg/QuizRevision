package tn.isim.quizrevision.util;

import tn.isim.quizrevision.R;

/** Logique métier : score en pourcentage et mention. */
public final class Calculs {
    private Calculs() {}

    /** Pourcentage de bonnes réponses (0 si aucune question). */
    public static int pourcentage(int bonnes, int total) {
        if (total <= 0) return 0;
        return Math.round(bonnes * 100f / total);
    }

    /** Ressource texte de la mention selon le pourcentage. */
    public static int mention(int pct) {
        if (pct < 50) return R.string.mention_revoir;
        if (pct < 70) return R.string.mention_passable;
        if (pct < 85) return R.string.mention_bien;
        return R.string.mention_tres_bien;
    }
}

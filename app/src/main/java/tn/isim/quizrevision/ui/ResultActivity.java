package tn.isim.quizrevision.ui;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import tn.isim.quizrevision.R;
import tn.isim.quizrevision.databinding.ActivityResultBinding;
import tn.isim.quizrevision.util.Calculs;

/** Résultat du quiz : score, mention, partage et e-mail (Intents implicites). */
public class ResultActivity extends AppCompatActivity {

    public static final String EXTRA_CATEGORIE_ID = "extra_categorie_id";
    public static final String EXTRA_CATEGORIE_NOM = "extra_categorie_nom";
    public static final String EXTRA_SCORE = "extra_score";
    public static final String EXTRA_TOTAL = "extra_total";

    private int categorieId;
    private String nom;
    private int score;
    private int total;
    private int pct;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityResultBinding binding = ActivityResultBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setTitle(R.string.title_resultat);

        Intent in = getIntent();
        categorieId = in.getIntExtra(EXTRA_CATEGORIE_ID, -1);
        nom = in.getStringExtra(EXTRA_CATEGORIE_NOM);
        score = in.getIntExtra(EXTRA_SCORE, 0);
        total = in.getIntExtra(EXTRA_TOTAL, 0);
        pct = Calculs.pourcentage(score, total);

        binding.tvCategorie.setText(nom);
        binding.tvScore.setText(getString(R.string.score_sur, score, total));
        binding.tvPourcentage.setText(getString(R.string.pourcentage, pct));
        binding.tvMention.setText(Calculs.mention(pct));

        binding.btnPartager.setOnClickListener(v -> partager());
        binding.btnEmail.setOnClickListener(v -> envoyerEmail());
        binding.btnRejouer.setOnClickListener(v -> rejouer());
        binding.btnAccueil.setOnClickListener(v -> accueil());
    }

    private String message() {
        return getString(R.string.share_message, score, total, pct, nom);
    }

    /** Intent implicite 1 : partage du score. */
    private void partager() {
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(Intent.EXTRA_TEXT, message());
        try {
            startActivity(Intent.createChooser(send, getString(R.string.chooser_title)));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.toast_no_app, Toast.LENGTH_SHORT).show();
        }
    }

    /** Intent implicite 2 : e-mail (seules les applications e-mail répondent). */
    private void envoyerEmail() {
        Intent mail = new Intent(Intent.ACTION_SENDTO);
        mail.setData(Uri.parse("mailto:"));
        mail.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.email_subject, nom));
        mail.putExtra(Intent.EXTRA_TEXT, message());
        try {
            startActivity(mail);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.toast_no_app, Toast.LENGTH_SHORT).show();
        }
    }

    private void rejouer() {
        Intent intent = new Intent(this, QuizActivity.class);
        intent.putExtra(QuizActivity.EXTRA_CATEGORIE_ID, categorieId);
        intent.putExtra(QuizActivity.EXTRA_CATEGORIE_NOM, nom);
        startActivity(intent);
        finish();
    }

    private void accueil() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }
}

package tn.isim.quizrevision.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.List;

import tn.isim.quizrevision.R;
import tn.isim.quizrevision.data.entity.Categorie;
import tn.isim.quizrevision.data.entity.Question;
import tn.isim.quizrevision.databinding.ActivityCategorieDetailBinding;
import tn.isim.quizrevision.viewmodel.CategorieViewModel;
import tn.isim.quizrevision.viewmodel.QuestionViewModel;

/** Détail d'une catégorie : ses questions, son meilleur score, et le bouton pour lancer le quiz. */
public class CategorieDetailActivity extends AppCompatActivity
        implements QuestionAdapter.OnQuestionClickListener {

    public static final String EXTRA_CATEGORIE_ID = "extra_categorie_id";

    private ActivityCategorieDetailBinding binding;
    private QuestionViewModel questionVm;
    private int categorieId;
    private Categorie categorie;
    private List<Question> questions;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCategorieDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        categorieId = getIntent().getIntExtra(EXTRA_CATEGORIE_ID, -1);
        if (categorieId < 0) {
            finish();
            return;
        }
        CategorieViewModel categorieVm = new ViewModelProvider(this).get(CategorieViewModel.class);
        questionVm = new ViewModelProvider(this).get(QuestionViewModel.class);

        QuestionAdapter adapter = new QuestionAdapter(this);
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerView.setAdapter(adapter);

        categorieVm.getById(categorieId).observe(this, c -> {
            if (c == null) {
                finish(); // catégorie supprimée
                return;
            }
            categorie = c;
            refresh();
        });
        questionVm.getByCategorie(categorieId).observe(this, list -> {
            questions = list;
            adapter.submitList(list);
            refresh();
        });

        binding.fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(this, QuestionFormActivity.class);
            intent.putExtra(QuestionFormActivity.EXTRA_CATEGORIE_ID, categorieId);
            startActivity(intent);
        });
        binding.btnCommencer.setOnClickListener(v -> commencer());
    }

    private void refresh() {
        if (categorie == null || questions == null) return;
        setTitle(categorie.nom);
        binding.tvNbQuestions.setText(getString(R.string.nb_questions, questions.size()));
        binding.tvMeilleur.setText(categorie.meilleurScore < 0
                ? getString(R.string.jamais_joue)
                : getString(R.string.meilleur_score, categorie.meilleurScore));
        binding.tvEmpty.setVisibility(questions.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void commencer() {
        if (questions == null || questions.isEmpty()) {
            Toast.makeText(this, R.string.toast_aucune_question, Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(this, QuizActivity.class);
        intent.putExtra(QuizActivity.EXTRA_CATEGORIE_ID, categorieId);
        intent.putExtra(QuizActivity.EXTRA_CATEGORIE_NOM, categorie != null ? categorie.nom : "");
        startActivity(intent);
    }

    @Override
    public void onEdit(Question q) {
        Intent intent = new Intent(this, QuestionFormActivity.class);
        intent.putExtra(QuestionFormActivity.EXTRA_CATEGORIE_ID, categorieId);
        intent.putExtra(QuestionFormActivity.EXTRA_QUESTION, q);
        startActivity(intent);
    }

    @Override
    public void onDelete(Question q) {
        new MaterialAlertDialogBuilder(this)
                .setMessage(R.string.confirm_delete_question)
                .setPositiveButton(R.string.delete, (d, w) -> questionVm.delete(q))
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}

package tn.isim.quizrevision.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.RadioButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import tn.isim.quizrevision.R;
import tn.isim.quizrevision.data.entity.Question;
import tn.isim.quizrevision.databinding.ActivityQuizBinding;
import tn.isim.quizrevision.util.Calculs;
import tn.isim.quizrevision.util.Prefs;
import tn.isim.quizrevision.viewmodel.CategorieViewModel;
import tn.isim.quizrevision.viewmodel.QuizViewModel;

/** Écran du quiz. L'état est dans QuizViewModel : il survit à la rotation. */
public class QuizActivity extends AppCompatActivity {

    public static final String EXTRA_CATEGORIE_ID = "extra_categorie_id";
    public static final String EXTRA_CATEGORIE_NOM = "extra_categorie_nom";

    private ActivityQuizBinding binding;
    private QuizViewModel vm;
    private CategorieViewModel categorieVm;
    private RadioButton[] rbs;
    private int categorieId;
    private String categorieNom;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityQuizBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        categorieId = getIntent().getIntExtra(EXTRA_CATEGORIE_ID, -1);
        categorieNom = getIntent().getStringExtra(EXTRA_CATEGORIE_NOM);
        if (categorieId < 0) {
            finish();
            return;
        }
        setTitle(categorieNom);

        vm = new ViewModelProvider(this).get(QuizViewModel.class);
        categorieVm = new ViewModelProvider(this).get(CategorieViewModel.class);
        rbs = new RadioButton[]{binding.rb1, binding.rb2, binding.rb3, binding.rb4};

        binding.rgReponses.setOnCheckedChangeListener((group, checkedId) -> {
            int i = indexOf(checkedId);
            if (i >= 0 && !vm.isAnswered()) vm.setSelected(i);
        });
        binding.btnValider.setOnClickListener(v -> onValider());

        vm.getQuestions().observe(this, list -> {
            if (list == null) return;
            if (list.isEmpty()) {
                Toast.makeText(this, R.string.toast_aucune_question, Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
            render();
        });
        vm.load(categorieId, Prefs.getNbQuestions(this));
    }

    private int indexOf(int viewId) {
        for (int i = 0; i < rbs.length; i++) {
            if (rbs[i].getId() == viewId) return i;
        }
        return -1;
    }

    /** Affiche l'état courant du ViewModel (appelé aussi après une rotation). */
    private void render() {
        Question q = vm.current();
        int total = vm.total();
        boolean answered = vm.isAnswered();

        binding.tvProgress.setText(getString(R.string.progression, vm.getIndex() + 1, total));
        binding.progressBar.setMax(total);
        binding.progressBar.setProgress(vm.getIndex() + (answered ? 1 : 0));
        binding.tvQuestion.setText(q.texte);

        binding.rgReponses.clearCheck();
        for (int i = 0; i < rbs.length; i++) {
            rbs[i].setText(q.reponse(i));
            rbs[i].setEnabled(!answered);
        }
        if (vm.getSelected() >= 0) rbs[vm.getSelected()].setChecked(true);

        if (answered) {
            boolean ok = vm.getSelected() == q.bonneReponse;
            if (ok) {
                binding.tvFeedback.setText(R.string.bonne_reponse);
                binding.tvFeedback.setTextColor(ContextCompat.getColor(this, R.color.success));
            } else {
                binding.tvFeedback.setText(getString(R.string.mauvaise_reponse, q.reponse(q.bonneReponse)));
                binding.tvFeedback.setTextColor(ContextCompat.getColor(this, R.color.alert));
            }
            binding.tvFeedback.setVisibility(android.view.View.VISIBLE);
            binding.btnValider.setText(vm.isLast() ? R.string.btn_terminer : R.string.btn_suivant);
        } else {
            binding.tvFeedback.setVisibility(android.view.View.GONE);
            binding.btnValider.setText(R.string.btn_valider);
        }
    }

    private void onValider() {
        if (!vm.isAnswered()) {
            if (vm.getSelected() < 0) {
                Toast.makeText(this, R.string.toast_choisir_reponse, Toast.LENGTH_SHORT).show();
                return;
            }
            vm.validate();
            render();
        } else if (vm.isLast()) {
            terminer();
        } else {
            vm.next();
            render();
        }
    }

    private void terminer() {
        int total = vm.total();
        int score = vm.getScore();
        int pct = Calculs.pourcentage(score, total);
        categorieVm.majMeilleurScore(categorieId, pct);

        Intent intent = new Intent(this, ResultActivity.class);
        intent.putExtra(ResultActivity.EXTRA_CATEGORIE_ID, categorieId);
        intent.putExtra(ResultActivity.EXTRA_CATEGORIE_NOM, categorieNom);
        intent.putExtra(ResultActivity.EXTRA_SCORE, score);
        intent.putExtra(ResultActivity.EXTRA_TOTAL, total);
        startActivity(intent);
        finish(); // on ne revient pas dans un quiz terminé
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}

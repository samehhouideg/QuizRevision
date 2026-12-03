package tn.isim.quizrevision.ui;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import tn.isim.quizrevision.R;
import tn.isim.quizrevision.data.entity.Question;
import tn.isim.quizrevision.databinding.ActivityQuestionFormBinding;
import tn.isim.quizrevision.viewmodel.QuestionViewModel;

/** Ajout ou modification d'une question (4 réponses, une seule bonne). */
public class QuestionFormActivity extends AppCompatActivity {

    public static final String EXTRA_CATEGORIE_ID = "extra_categorie_id";
    public static final String EXTRA_QUESTION = "extra_question";

    private ActivityQuestionFormBinding binding;
    private QuestionViewModel viewModel;
    private int categorieId;
    private Question editing;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityQuestionFormBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        categorieId = getIntent().getIntExtra(EXTRA_CATEGORIE_ID, -1);
        if (categorieId < 0) {
            finish();
            return;
        }
        viewModel = new ViewModelProvider(this).get(QuestionViewModel.class);
        editing = (Question) getIntent().getSerializableExtra(EXTRA_QUESTION);

        if (editing == null) {
            setTitle(R.string.title_add_question);
        } else {
            setTitle(R.string.title_edit_question);
            // Pré-remplissage uniquement à la 1re création : la rotation restaure la saisie
            if (savedInstanceState == null) {
                binding.etTexte.setText(editing.texte);
                binding.etR1.setText(editing.reponse1);
                binding.etR2.setText(editing.reponse2);
                binding.etR3.setText(editing.reponse3);
                binding.etR4.setText(editing.reponse4);
                int[] ids = {R.id.rbBonne1, R.id.rbBonne2, R.id.rbBonne3, R.id.rbBonne4};
                binding.rgBonne.check(ids[editing.bonneReponse]);
            }
        }
        binding.btnSave.setOnClickListener(v -> save());
    }

    private String text(TextInputEditText e) {
        return e.getText() == null ? "" : e.getText().toString().trim();
    }

    /** Retourne false et affiche l'erreur si le champ est vide. */
    private boolean requis(TextInputLayout til, TextInputEditText et) {
        til.setError(null);
        if (text(et).isEmpty()) {
            til.setError(getString(R.string.error_champ_vide));
            return false;
        }
        return true;
    }

    private void save() {
        boolean ok = requis(binding.tilTexte, binding.etTexte);
        ok &= requis(binding.tilR1, binding.etR1);
        ok &= requis(binding.tilR2, binding.etR2);
        ok &= requis(binding.tilR3, binding.etR3);
        ok &= requis(binding.tilR4, binding.etR4);
        if (!ok) return;

        int checked = binding.rgBonne.getCheckedRadioButtonId();
        int bonne = 0;
        if (checked == R.id.rbBonne2) bonne = 1;
        else if (checked == R.id.rbBonne3) bonne = 2;
        else if (checked == R.id.rbBonne4) bonne = 3;

        Question q = editing != null ? editing : new Question();
        q.categorieId = categorieId;
        q.texte = text(binding.etTexte);
        q.reponse1 = text(binding.etR1);
        q.reponse2 = text(binding.etR2);
        q.reponse3 = text(binding.etR3);
        q.reponse4 = text(binding.etR4);
        q.bonneReponse = bonne;

        if (editing == null) viewModel.insert(q);
        else viewModel.update(q);
        finish();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}

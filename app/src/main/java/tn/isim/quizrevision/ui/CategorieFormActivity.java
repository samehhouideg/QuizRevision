package tn.isim.quizrevision.ui;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import tn.isim.quizrevision.R;
import tn.isim.quizrevision.data.entity.Categorie;
import tn.isim.quizrevision.databinding.ActivityCategorieFormBinding;
import tn.isim.quizrevision.viewmodel.CategorieViewModel;

/** Ajout ou modification d'une catégorie. */
public class CategorieFormActivity extends AppCompatActivity {

    public static final String EXTRA_CATEGORIE = "extra_categorie";

    private ActivityCategorieFormBinding binding;
    private CategorieViewModel viewModel;
    private Categorie editing;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCategorieFormBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        viewModel = new ViewModelProvider(this).get(CategorieViewModel.class);
        editing = (Categorie) getIntent().getSerializableExtra(EXTRA_CATEGORIE);

        if (editing == null) {
            setTitle(R.string.title_add_categorie);
        } else {
            setTitle(R.string.title_edit_categorie);
            if (savedInstanceState == null) binding.etNom.setText(editing.nom);
        }
        binding.btnSave.setOnClickListener(v -> save());
    }

    private void save() {
        binding.tilNom.setError(null);
        String nom = binding.etNom.getText() == null ? "" : binding.etNom.getText().toString().trim();
        if (nom.isEmpty()) {
            binding.tilNom.setError(getString(R.string.error_nom_vide));
            return;
        }
        Categorie c = editing != null ? editing : new Categorie();
        c.nom = nom;
        if (editing == null) viewModel.insert(c);
        else viewModel.update(c);
        finish();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}

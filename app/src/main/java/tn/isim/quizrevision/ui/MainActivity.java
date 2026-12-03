package tn.isim.quizrevision.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import tn.isim.quizrevision.R;
import tn.isim.quizrevision.data.entity.CategorieStats;
import tn.isim.quizrevision.databinding.ActivityMainBinding;
import tn.isim.quizrevision.viewmodel.CategorieViewModel;

/** Écran d'accueil : liste des catégories. */
public class MainActivity extends AppCompatActivity implements CategorieAdapter.OnCategorieClickListener {

    private ActivityMainBinding binding;
    private CategorieViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(CategorieViewModel.class);

        CategorieAdapter adapter = new CategorieAdapter(this);
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerView.setAdapter(adapter);

        viewModel.getCategories().observe(this, list -> {
            adapter.submitList(list);
            boolean empty = list == null || list.isEmpty();
            binding.tvEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        });

        binding.fabAdd.setOnClickListener(v ->
                startActivity(new Intent(this, CategorieFormActivity.class)));
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_settings) {
            startActivity(new Intent(this, SettingsActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onOpen(CategorieStats c) {
        Intent intent = new Intent(this, CategorieDetailActivity.class);
        intent.putExtra(CategorieDetailActivity.EXTRA_CATEGORIE_ID, c.categorie.id);
        startActivity(intent);
    }

    @Override
    public void onEdit(CategorieStats c) {
        Intent intent = new Intent(this, CategorieFormActivity.class);
        intent.putExtra(CategorieFormActivity.EXTRA_CATEGORIE, c.categorie);
        startActivity(intent);
    }

    @Override
    public void onDelete(CategorieStats c) {
        new MaterialAlertDialogBuilder(this)
                .setMessage(getString(R.string.confirm_delete_categorie, c.categorie.nom))
                .setPositiveButton(R.string.delete, (d, w) -> viewModel.delete(c.categorie))
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}

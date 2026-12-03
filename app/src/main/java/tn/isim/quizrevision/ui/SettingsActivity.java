package tn.isim.quizrevision.ui;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import tn.isim.quizrevision.R;
import tn.isim.quizrevision.databinding.ActivitySettingsBinding;
import tn.isim.quizrevision.util.Prefs;

/** Réglages (SharedPreferences) : thème sombre et nombre de questions par quiz. */
public class SettingsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivitySettingsBinding binding = ActivitySettingsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setTitle(R.string.title_settings);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        // 1) état initial AVANT d'attacher les listeners
        binding.switchDark.setChecked(Prefs.isDark(this));
        int nb = Prefs.getNbQuestions(this);
        binding.rgNb.check(nb == 5 ? R.id.rbNb5 : nb == Prefs.NB_TOUTES ? R.id.rbNbTous : R.id.rbNb10);

        // 2) listeners
        binding.switchDark.setOnCheckedChangeListener((b, checked) -> {
            Prefs.setDark(this, checked);
            Prefs.applyTheme(this); // l'Activity est recréée avec le nouveau thème
        });
        binding.rgNb.setOnCheckedChangeListener((g, id) -> {
            if (id == R.id.rbNb5) Prefs.setNbQuestions(this, 5);
            else if (id == R.id.rbNbTous) Prefs.setNbQuestions(this, Prefs.NB_TOUTES);
            else Prefs.setNbQuestions(this, 10);
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}

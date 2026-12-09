package tn.isim.echeance.ui;

import android.os.Bundle;

import tn.isim.echeance.R;
import tn.isim.echeance.databinding.ActivitySettingsBinding;
import tn.isim.echeance.util.PrefsManager;

/** Reglages memorises avec SharedPreferences (apply()) : theme sombre et mode de tri. */
public class SettingsActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivitySettingsBinding binding = ActivitySettingsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        enableUp();
        setTitle(R.string.title_settings);

        PrefsManager prefs = new PrefsManager(this);

        // On affiche d'abord l'etat memorise, puis on branche les ecouteurs.
        binding.switchDark.setChecked(prefs.isDarkMode());
        boolean parTitre = PrefsManager.SORT_TITRE.equals(prefs.getSortMode());
        binding.rgSort.check(parTitre ? R.id.rb_titre : R.id.rb_urgence);

        binding.switchDark.setOnCheckedChangeListener((button, checked) -> {
            prefs.setDarkMode(checked);
            prefs.applyTheme(); // recree les ecrans ouverts avec le nouveau theme
        });
        binding.rgSort.setOnCheckedChangeListener((group, checkedId) ->
                prefs.setSortMode(checkedId == R.id.rb_titre
                        ? PrefsManager.SORT_TITRE
                        : PrefsManager.SORT_URGENCE));
    }
}

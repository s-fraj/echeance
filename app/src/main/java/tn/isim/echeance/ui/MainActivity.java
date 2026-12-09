package tn.isim.echeance.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import tn.isim.echeance.R;
import tn.isim.echeance.databinding.ActivityMainBinding;
import tn.isim.echeance.viewmodel.MatiereViewModel;

/** Accueil : liste des matieres et acces aux autres ecrans. */
public class MainActivity extends BaseActivity {

    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setTitle(R.string.title_matieres);

        MatiereViewModel viewModel = new ViewModelProvider(this).get(MatiereViewModel.class);

        // Clic sur une matiere -> Intent explicite avec extra : l'id de la matiere.
        MatiereAdapter adapter = new MatiereAdapter(matiere -> {
            Intent intent = new Intent(this, DevoirsActivity.class);
            intent.putExtra(DevoirsActivity.EXTRA_MATIERE_ID, matiere.id);
            startActivity(intent);
        });
        binding.rvMatieres.setLayoutManager(new LinearLayoutManager(this));
        binding.rvMatieres.setAdapter(adapter);

        // LiveData : la liste se met a jour toute seule quand la base change.
        viewModel.getMatieres().observe(this, matieres -> {
            adapter.submitList(matieres);
            binding.tvEmpty.setVisibility(matieres.isEmpty() ? View.VISIBLE : View.GONE);
        });

        binding.btnAddMatiere.setOnClickListener(v ->
                startActivity(new Intent(this, MatiereFormActivity.class)));
        binding.btnUrgences.setOnClickListener(v ->
                startActivity(new Intent(this, UrgencesActivity.class)));
        binding.btnSettings.setOnClickListener(v ->
                startActivity(new Intent(this, SettingsActivity.class)));
    }
}

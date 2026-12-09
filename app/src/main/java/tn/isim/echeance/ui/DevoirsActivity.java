package tn.isim.echeance.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import tn.isim.echeance.databinding.ActivityDevoirsBinding;
import tn.isim.echeance.viewmodel.DevoirViewModel;

/** Devoirs d'une matiere (extra : matiereId), tries par urgence avec les jours restants. */
public class DevoirsActivity extends BaseActivity {

    public static final String EXTRA_MATIERE_ID = "matiereId";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityDevoirsBinding binding = ActivityDevoirsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        enableUp();

        long matiereId = getIntent().getLongExtra(EXTRA_MATIERE_ID, -1);
        if (matiereId == -1) { // lance sans extra : rien a afficher
            finish();
            return;
        }

        DevoirViewModel viewModel = new ViewModelProvider(this).get(DevoirViewModel.class);
        viewModel.setMatiereId(matiereId);

        // Le titre de l'ecran est le nom de la matiere. Si elle est supprimee, on ferme l'ecran.
        viewModel.getMatiere(matiereId).observe(this, matiere -> {
            if (matiere == null) {
                finish();
            } else {
                setTitle(matiere.nom);
            }
        });

        DevoirAdapter adapter = new DevoirAdapter(false, devoir -> {
            Intent intent = new Intent(this, DevoirFormActivity.class);
            intent.putExtra(DevoirFormActivity.EXTRA_MATIERE_ID, matiereId);
            intent.putExtra(DevoirFormActivity.EXTRA_DEVOIR_ID, devoir.id);
            startActivity(intent);
        });
        binding.rvDevoirs.setLayoutManager(new LinearLayoutManager(this));
        binding.rvDevoirs.setAdapter(adapter);

        viewModel.getDevoirs().observe(this, devoirs -> {
            adapter.submitList(devoirs);
            binding.tvEmpty.setVisibility(devoirs.isEmpty() ? View.VISIBLE : View.GONE);
        });

        binding.btnAddDevoir.setOnClickListener(v -> {
            Intent intent = new Intent(this, DevoirFormActivity.class);
            intent.putExtra(DevoirFormActivity.EXTRA_MATIERE_ID, matiereId);
            startActivity(intent);
        });
        binding.btnEditMatiere.setOnClickListener(v -> {
            Intent intent = new Intent(this, MatiereFormActivity.class);
            intent.putExtra(MatiereFormActivity.EXTRA_MATIERE_ID, matiereId);
            startActivity(intent);
        });
    }
}

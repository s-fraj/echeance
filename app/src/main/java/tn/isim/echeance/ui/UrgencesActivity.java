package tn.isim.echeance.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;

import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import tn.isim.echeance.R;
import tn.isim.echeance.databinding.ActivityUrgencesBinding;
import tn.isim.echeance.util.PrefsManager;
import tn.isim.echeance.viewmodel.UrgencesViewModel;

/** Tous les devoirs, tries par urgence (ou par titre), avec recherche et charge restante. */
public class UrgencesActivity extends BaseActivity {

    private ActivityUrgencesBinding binding;
    private UrgencesViewModel viewModel;
    private PrefsManager prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityUrgencesBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        enableUp();
        setTitle(R.string.title_urgences);

        prefs = new PrefsManager(this);
        viewModel = new ViewModelProvider(this).get(UrgencesViewModel.class);

        DevoirAdapter adapter = new DevoirAdapter(true, devoir -> {
            Intent intent = new Intent(this, DevoirFormActivity.class);
            intent.putExtra(DevoirFormActivity.EXTRA_MATIERE_ID, devoir.matiereId);
            intent.putExtra(DevoirFormActivity.EXTRA_DEVOIR_ID, devoir.id);
            startActivity(intent);
        });
        binding.rvUrgences.setLayoutManager(new LinearLayoutManager(this));
        binding.rvUrgences.setAdapter(adapter);

        viewModel.getDevoirs().observe(this, devoirs -> {
            adapter.submitList(devoirs);
            majEtatVide(devoirs.isEmpty());
        });

        // Calcul metier : total des heures restantes ; 0 si la liste est vide.
        viewModel.getCharge().observe(this, heures ->
                binding.tvCharge.setText(getString(R.string.charge_restante, heures == null ? 0 : heures)));

        // Recherche : la liste se filtre pendant la frappe.
        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                viewModel.setRecherche(s.toString());
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // On relit le mode de tri : l'utilisateur a pu le changer dans les Reglages.
        viewModel.setTri(prefs.getSortMode());
    }

    /** Etat vide : message different s'il n'y a aucun devoir ou si la recherche ne trouve rien. */
    private void majEtatVide(boolean vide) {
        boolean rechercheActive = !String.valueOf(binding.etSearch.getText()).trim().isEmpty();
        binding.tvEmpty.setText(rechercheActive ? R.string.empty_search : R.string.empty_urgences);
        binding.tvEmpty.setVisibility(vide ? View.VISIBLE : View.GONE);
    }
}

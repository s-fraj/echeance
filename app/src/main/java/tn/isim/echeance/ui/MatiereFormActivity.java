package tn.isim.echeance.ui;

import android.os.Bundle;
import android.view.View;

import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import tn.isim.echeance.R;
import tn.isim.echeance.databinding.ActivityMatiereFormBinding;
import tn.isim.echeance.viewmodel.MatiereViewModel;

/** Formulaire matiere : ajout (sans extra) ou modification/suppression (extra matiereId). */
public class MatiereFormActivity extends BaseActivity {

    public static final String EXTRA_MATIERE_ID = "matiereId";

    private ActivityMatiereFormBinding binding;
    private MatiereViewModel viewModel;
    private long matiereId = -1;
    private boolean editMode;
    /** Vrai quand les champs ont deja ete remplis (ou restaures apres rotation). */
    private boolean filled;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMatiereFormBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        enableUp();

        viewModel = new ViewModelProvider(this).get(MatiereViewModel.class);
        matiereId = getIntent().getLongExtra(EXTRA_MATIERE_ID, -1);
        editMode = matiereId != -1;
        setTitle(editMode ? R.string.title_matiere_edit : R.string.title_matiere_new);

        // Apres une rotation, Android restaure deja les champs : on ne les ecrase pas.
        filled = savedInstanceState != null;

        if (editMode) {
            binding.btnDelete.setVisibility(View.VISIBLE);
            viewModel.getMatiere(matiereId).observe(this, matiere -> {
                if (matiere != null && !filled) {
                    filled = true;
                    binding.etNom.setText(matiere.nom);
                    binding.etEnseignant.setText(matiere.enseignant);
                }
            });
        }

        binding.btnSave.setOnClickListener(v -> enregistrer());
        binding.btnDelete.setOnClickListener(v -> confirmerSuppression());
    }

    private void enregistrer() {
        String nom = String.valueOf(binding.etNom.getText()).trim();
        String enseignant = String.valueOf(binding.etEnseignant.getText()).trim();

        // Saisie vide : message d'erreur, rien n'est enregistre.
        if (nom.isEmpty()) {
            binding.tilNom.setError(getString(R.string.error_nom_requis));
            binding.etNom.requestFocus();
            return;
        }
        binding.tilNom.setError(null);

        if (editMode) {
            viewModel.update(matiereId, nom, enseignant);
        } else {
            viewModel.insert(nom, enseignant);
        }
        finish(); // formulaire termine : on revient a l'ecran precedent
    }

    private void confirmerSuppression() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_delete_matiere_title)
                .setMessage(R.string.dialog_delete_matiere_msg)
                .setPositiveButton(R.string.btn_delete, (dialog, which) -> {
                    viewModel.delete(matiereId);
                    finish();
                })
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }
}

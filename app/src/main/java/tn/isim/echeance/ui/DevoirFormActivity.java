package tn.isim.echeance.ui;

import android.os.Bundle;
import android.view.View;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;

import tn.isim.echeance.R;
import tn.isim.echeance.data.entity.Devoir;
import tn.isim.echeance.databinding.ActivityDevoirFormBinding;
import tn.isim.echeance.util.DateUtils;
import tn.isim.echeance.util.IntentHelper;
import tn.isim.echeance.viewmodel.DevoirViewModel;

/**
 * Formulaire devoir. Extras : matiereId (obligatoire) et devoirId (present en modification).
 * Contient aussi les deux Intents implicites (calendrier, partage).
 */
public class DevoirFormActivity extends BaseActivity {

    public static final String EXTRA_MATIERE_ID = "matiereId";
    public static final String EXTRA_DEVOIR_ID = "devoirId";

    private static final String STATE_DATE = "dateLimite";
    private static final String TAG_DATE = "date_picker";
    private static final int DUREE_MIN = 1;
    private static final int DUREE_MAX = 100;

    private ActivityDevoirFormBinding binding;
    private DevoirViewModel viewModel;
    private long matiereId;
    private long devoirId;
    private boolean editMode;
    private boolean filled;
    /** Date limite choisie (minuit local) ; 0 = pas encore choisie. Sauvegardee pour la rotation. */
    private long dateMillis = 0;
    private String matiereNom = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDevoirFormBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        enableUp();

        matiereId = getIntent().getLongExtra(EXTRA_MATIERE_ID, -1);
        devoirId = getIntent().getLongExtra(EXTRA_DEVOIR_ID, -1);
        if (matiereId == -1) {
            finish();
            return;
        }
        editMode = devoirId != -1;
        setTitle(editMode ? R.string.title_devoir_edit : R.string.title_devoir_new);

        viewModel = new ViewModelProvider(this).get(DevoirViewModel.class);

        filled = savedInstanceState != null;
        if (savedInstanceState != null) {
            dateMillis = savedInstanceState.getLong(STATE_DATE, 0L);
        }
        afficherDate();

        // Nom de la matiere : utile pour le texte de partage et le titre de l'evenement.
        viewModel.getMatiere(matiereId).observe(this, matiere -> {
            if (matiere != null) {
                matiereNom = matiere.nom;
            }
        });

        if (editMode) {
            binding.btnDelete.setVisibility(View.VISIBLE);
            viewModel.getDevoir(devoirId).observe(this, this::remplir);
        }

        binding.etDate.setOnClickListener(v -> ouvrirSelecteurDate());
        binding.btnSave.setOnClickListener(v -> enregistrer());
        binding.btnCalendar.setOnClickListener(v -> ajouterAuCalendrier());
        binding.btnShare.setOnClickListener(v -> partager());
        binding.btnDelete.setOnClickListener(v -> confirmerSuppression());

        // Si le selecteur de date etait ouvert pendant la rotation, on rebranche son ecouteur.
        Fragment ouvert = getSupportFragmentManager().findFragmentByTag(TAG_DATE);
        if (ouvert instanceof MaterialDatePicker) {
            @SuppressWarnings("unchecked")
            MaterialDatePicker<Long> picker = (MaterialDatePicker<Long>) ouvert;
            ecouter(picker);
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putLong(STATE_DATE, dateMillis);
    }

    /** Remplit les champs avec le devoir existant, une seule fois (jamais apres une rotation). */
    private void remplir(Devoir devoir) {
        if (devoir == null || filled) {
            return;
        }
        filled = true;
        binding.etTitre.setText(devoir.titre);
        binding.etDescription.setText(devoir.description);
        binding.etDuree.setText(String.valueOf(devoir.dureeEstimee));
        binding.cbTermine.setChecked(devoir.termine);
        dateMillis = devoir.dateLimite;
        afficherDate();
    }

    private void afficherDate() {
        binding.etDate.setText(dateMillis == 0 ? "" : DateUtils.formatDate(dateMillis));
    }

    // ---------- Date limite ----------

    private void ouvrirSelecteurDate() {
        long selection = dateMillis == 0
                ? MaterialDatePicker.todayInUtcMilliseconds()
                : DateUtils.toUtcMidnight(dateMillis);
        MaterialDatePicker<Long> picker = MaterialDatePicker.Builder.datePicker()
                .setTitleText(R.string.date_picker_title)
                .setSelection(selection)
                .build();
        ecouter(picker);
        picker.show(getSupportFragmentManager(), TAG_DATE);
    }

    private void ecouter(MaterialDatePicker<Long> picker) {
        picker.addOnPositiveButtonClickListener(selection -> {
            dateMillis = DateUtils.fromUtcMidnight(selection);
            afficherDate();
            binding.tilDate.setError(null);
        });
    }

    // ---------- Validation ----------

    private String texte(TextInputEditText champ) {
        return String.valueOf(champ.getText()).trim();
    }

    /** Titre et date obligatoires. Affiche les erreurs et retourne faux si invalide. */
    private boolean validerTitreEtDate() {
        boolean ok = true;
        if (texte(binding.etTitre).isEmpty()) {
            binding.tilTitre.setError(getString(R.string.error_titre_requis));
            ok = false;
        } else {
            binding.tilTitre.setError(null);
        }
        if (dateMillis == 0) {
            binding.tilDate.setError(getString(R.string.error_date_requise));
            ok = false;
        } else {
            binding.tilDate.setError(null);
        }
        return ok;
    }

    /** Duree entre 1 et 100 heures. Une valeur vide ou hors intervalle est refusee. */
    private int lireDuree() {
        try {
            int duree = Integer.parseInt(texte(binding.etDuree));
            if (duree >= DUREE_MIN && duree <= DUREE_MAX) {
                binding.tilDuree.setError(null);
                return duree;
            }
        } catch (NumberFormatException e) {
            // champ vide ou illisible : traite comme invalide ci-dessous
        }
        binding.tilDuree.setError(getString(R.string.error_duree, DUREE_MIN, DUREE_MAX));
        return -1;
    }

    // ---------- Actions ----------

    private void enregistrer() {
        boolean champsOk = validerTitreEtDate();
        int duree = lireDuree(); // toujours appele pour afficher son erreur eventuelle
        if (!champsOk || duree == -1) {
            return;
        }
        Devoir devoir = new Devoir(
                matiereId,
                texte(binding.etTitre),
                texte(binding.etDescription),
                DateUtils.startOfDay(dateMillis),
                duree,
                binding.cbTermine.isChecked());
        if (editMode) {
            devoir.id = devoirId;
            viewModel.update(devoir);
        } else {
            viewModel.insert(devoir);
        }
        finish();
    }

    private void ajouterAuCalendrier() {
        if (!validerTitreEtDate()) {
            return;
        }
        String titre = getString(R.string.calendar_event_title, matiereNom, texte(binding.etTitre));
        IntentHelper.addToCalendar(this, titre, texte(binding.etDescription), dateMillis);
    }

    private void partager() {
        if (!validerTitreEtDate()) {
            return;
        }
        String message = getString(R.string.share_text,
                matiereNom, texte(binding.etTitre), DateUtils.formatDate(dateMillis));
        IntentHelper.share(this, message);
    }

    private void confirmerSuppression() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_delete_devoir_title)
                .setMessage(R.string.dialog_delete_devoir_msg)
                .setPositiveButton(R.string.btn_delete, (dialog, which) -> {
                    viewModel.delete(devoirId);
                    finish();
                })
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }
}
